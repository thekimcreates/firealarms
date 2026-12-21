package dev.systemsensor;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;

public final class PullStationEntity extends BlockEntity {
    public PullStationEntity(BlockPos pos, BlockState state) {
        super(SystemSensor.NBG_12LX_ENTITY, pos, state);
    }
}
