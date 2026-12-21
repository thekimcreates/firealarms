package dev.systemsensor;

import dev.systemsensor.client.HornBurst;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import static dev.systemsensor.HornStrobeBlock.ACTIVE;
import static dev.systemsensor.HornStrobeBlock.LIT;

public final class HornStrobeEntity extends BlockEntity {
    private static final int PLAY_BURST = 1;
    private static final int SECOND = 20;
    private static final int FLASH_TICKS = 2;
    private long startedAt;
    private long networkRevision;

    public HornStrobeEntity(BlockPos pos, BlockState state) {
        super(SystemSensor.STROBE_ENTITY, pos, state);
    }

    void test(boolean active) {
        setSignal(active, world.getTime(), AlarmNetwork.get((ServerWorld) world).revision());
    }

    void synchronize(boolean active, long start, long revision) {
        // A reset also cancels local tests in chunks that missed the entire alarm.
        // Preserve individual tests when the network has not changed during unload.
        if (networkRevision == revision && (!active || (getCachedState().get(ACTIVE) && startedAt == start))) return;
        setSignal(active, start, revision);
    }

    private void setSignal(boolean active, long start, long revision) {
        startedAt = start;
        networkRevision = revision;
        int phase = Math.floorMod(world.getTime() - start, 4 * SECOND);
        boolean flash = active && phase % SECOND < FLASH_TICKS;
        var state = getCachedState().with(ACTIVE, active).with(LIT, flash);
        world.setBlockState(pos, state, Block.NOTIFY_LISTENERS);
        markDirty();
        if (active && phase == 0) playBurst();
    }

    private void playBurst() {
        var block = (HornStrobeBlock) getCachedState().getBlock();
        if (block.appliance.tone != Appliance.Tone.SILENT) {
            world.addSyncedBlockEvent(pos, block, PLAY_BURST, 0);
        }
    }

    // The server owns the phase. Unloading a chunk cannot leave a looping sound behind.
    static void tick(World world, BlockPos pos, BlockState state, HornStrobeEntity alarm) {
        long elapsed = world.getTime() - alarm.startedAt;
        int phase = Math.floorMod(elapsed, 4 * SECOND);
        boolean flash = phase % SECOND < FLASH_TICKS;
        if (state.get(LIT) != flash) {
            world.setBlockState(pos, state.with(LIT, flash), Block.NOTIFY_LISTENERS);
        }
        // Three half-second samples followed by 1.5 s of silence. The LED keeps flashing.
        if (elapsed > 0 && phase % SECOND == 0 && phase < 3 * SECOND) {
            alarm.playBurst();
        }
    }

    @Override
    public boolean onSyncedBlockEvent(int type, int data) {
        if (type != PLAY_BURST) return super.onSyncedBlockEvent(type, data);
        if (((HornStrobeBlock) getCachedState().getBlock()).appliance.tone == Appliance.Tone.SILENT) return false;
        if (!world.isClient && !getCachedState().get(ACTIVE)) return false;
        if (world.isClient) HornBurst.play(this);
        return true;
    }

    @Override
    protected void writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        super.writeNbt(nbt, registries);
        nbt.putLong("StartedAt", startedAt);
        nbt.putLong("NetworkRevision", networkRevision);
    }

    @Override
    protected void readNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        super.readNbt(nbt, registries);
        startedAt = nbt.getLong("StartedAt");
        networkRevision = nbt.getLong("NetworkRevision");
    }
}
