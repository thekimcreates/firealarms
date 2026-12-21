package dev.systemsensor;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** The head and installed B300-6 base form a single ceiling-mounted block. */
public final class DetectorBlock extends MountedDeviceBlock {
    public static final int DIAMETER = 156, DEPTH = 51;
    public final boolean smoke;
    private final MapCodec<DetectorBlock> codec;

    DetectorBlock(Settings settings, boolean smoke) {
        super(settings, DIAMETER, DIAMETER, DEPTH, true);
        this.smoke = smoke;
        codec = createCodec(s -> new DetectorBlock(s, smoke));
    }

    @Override
    protected MapCodec<DetectorBlock> getCodec() {
        return codec;
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new DetectorEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
        return world.isClient ? null : validateTicker(type, SystemSensor.DETECTOR_ENTITY, DetectorEntity::tick);
    }

    @Override
    protected void onStateReplaced(BlockState state, World world, BlockPos pos, BlockState next, boolean moved) {
        if (world instanceof ServerWorld server && !next.isOf(this)) {
            AlarmNetwork.get(server).signal(server, pos, false);
        }
        super.onStateReplaced(state, world, pos, next, moved);
    }
}
