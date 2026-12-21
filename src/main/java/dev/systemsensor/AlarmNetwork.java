package dev.systemsensor;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerBlockEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtOps;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.GlobalPos;
import net.minecraft.world.PersistentState;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** One circuit per save, shared by all dimensions. Only loaded devices are held in memory. */
final class AlarmNetwork extends PersistentState {
    private static final Type<AlarmNetwork> TYPE = new Type<>(AlarmNetwork::new, AlarmNetwork::read, null);
    private final Set<GlobalPos> pulled = new HashSet<>();
    private final Set<BlockEntity> devices = new HashSet<>();
    private final Set<BlockEntity> pending = new HashSet<>();
    private long startedAt;
    private long revision;

    static AlarmNetwork get(ServerWorld world) {
        return world.getServer().getOverworld().getPersistentStateManager().getOrCreate(TYPE, "systemsensor_network");
    }

    static void register() {
        ServerBlockEntityEvents.BLOCK_ENTITY_LOAD.register((entity, world) -> {
            if (entity instanceof HornStrobeEntity || entity instanceof PullStationEntity) {
                var network = get(world);
                network.devices.add(entity);
                // Don't mutate a chunk inside its block entity deserializer.
                network.pending.add(entity);
            }
        });
        ServerBlockEntityEvents.BLOCK_ENTITY_UNLOAD.register((entity, world) -> {
            if (entity instanceof HornStrobeEntity || entity instanceof PullStationEntity) {
                var network = get(world);
                network.pending.remove(entity);
                network.devices.remove(entity);
            }
        });
        ServerTickEvents.END_SERVER_TICK.register(server -> get(server.getOverworld()).applyPending());
    }

    private void applyPending() {
        if (pending.isEmpty()) return;
        var batch = List.copyOf(pending);
        pending.clear();
        batch.forEach(this::update);
    }

    boolean active() {
        return !pulled.isEmpty();
    }

    long revision() {
        return revision;
    }

    boolean toggle(ServerWorld world, BlockPos pos) {
        GlobalPos key = GlobalPos.create(world.getRegistryKey(), pos.toImmutable());
        boolean activating = !pulled.contains(key);
        if (activating) {
            if (!active()) {
                startedAt = world.getTime();
                revision++;
            }
            pulled.add(key);
        } else {
            pulled.clear();
            revision++;
        }
        broadcast();
        return activating;
    }

    void remove(ServerWorld world, BlockPos pos) {
        if (!pulled.remove(GlobalPos.create(world.getRegistryKey(), pos))) return;
        if (active()) {
            markDirty();
        } else {
            revision++;
            broadcast();
        }
    }

    private void broadcast() {
        markDirty();
        List.copyOf(devices).forEach(this::update);
    }

    private void update(BlockEntity entity) {
        if (entity.isRemoved() || !(entity.getWorld() instanceof ServerWorld world)) return;
        BlockPos pos = entity.getPos();
        // A chunk can lose its ticket, then regain it before the unload callback.
        // In that window the same entity survives without a second LOAD event.
        // Retry missed broadcasts without forcing the chunk. UNLOAD cancels the retry.
        if (!world.isChunkLoaded(pos)) {
            pending.add(entity);
            return;
        }
        if (world.getBlockEntity(pos) != entity) return;
        if (entity instanceof HornStrobeEntity horn) {
            horn.synchronize(active(), startedAt, revision);
        } else if (entity instanceof PullStationEntity) {
            boolean down = pulled.contains(GlobalPos.create(world.getRegistryKey(), pos));
            var state = world.getBlockState(pos);
            if (state.isOf(SystemSensor.NBG_12LX) && state.get(MountedDeviceBlock.ACTIVE) != down) {
                world.setBlockState(pos, state.with(MountedDeviceBlock.ACTIVE, down), Block.NOTIFY_LISTENERS);
            }
        }
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        nbt.putLong("StartedAt", startedAt);
        nbt.putLong("Revision", revision);
        nbt.put("Pulled", GlobalPos.CODEC.listOf().encodeStart(NbtOps.INSTANCE, List.copyOf(pulled)).getOrThrow());
        return nbt;
    }

    static AlarmNetwork read(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        var network = new AlarmNetwork();
        network.startedAt = nbt.getLong("StartedAt");
        network.revision = nbt.getLong("Revision");
        GlobalPos.CODEC.listOf().parse(NbtOps.INSTANCE, nbt.get("Pulled")).result().ifPresent(network.pulled::addAll);
        return network;
    }
}
