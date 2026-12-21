package dev.systemsensor;

import dev.systemsensor.client.HornBurst;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import static dev.systemsensor.HornStrobeBlock.ACTIVE;
import static dev.systemsensor.HornStrobeBlock.LIT;

public final class HornStrobeEntity extends BlockEntity {
    private static final int PLAY_BURST = 1;
    private static final int SECOND = 20;
    private static final int FLASH_TICKS = 2;
    private long startedAt;

    public HornStrobeEntity(BlockPos pos, BlockState state) {
        super(SystemSensor.P2RLED_ENTITY, pos, state);
    }

    public void setActive(boolean active) {
        startedAt = world.getTime();
        world.setBlockState(pos, getCachedState().with(ACTIVE, active).with(LIT, active), Block.NOTIFY_LISTENERS);
        markDirty();
        if (active) world.addSyncedBlockEvent(pos, getCachedState().getBlock(), PLAY_BURST, 0);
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
            world.addSyncedBlockEvent(pos, state.getBlock(), PLAY_BURST, 0);
        }
    }

    @Override
    public boolean onSyncedBlockEvent(int type, int data) {
        if (type != PLAY_BURST) return super.onSyncedBlockEvent(type, data);
        if (world.isClient) HornBurst.play(this);
        return true;
    }

    @Override
    protected void writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        super.writeNbt(nbt, registries);
        nbt.putLong("StartedAt", startedAt);
    }

    @Override
    protected void readNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        super.readNbt(nbt, registries);
        startedAt = nbt.getLong("StartedAt");
    }
}
