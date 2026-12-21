package dev.systemsensor;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.*;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public final class HornStrobeBlock extends WallDeviceBlock {
    public static final MapCodec<HornStrobeBlock> CODEC = createCodec(HornStrobeBlock::new);
    public static final BooleanProperty LIT = Properties.LIT;

    public HornStrobeBlock(Settings settings) {
        super(settings, 119.4, 144, 52.6);
        setDefaultState(getDefaultState().with(LIT, false));
    }

    @Override
    protected MapCodec<HornStrobeBlock> getCodec() {
        return CODEC;
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        super.appendProperties(builder);
        builder.add(LIT);
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (world instanceof ServerWorld server && !AlarmNetwork.get(server).active()
                && world.getBlockEntity(pos) instanceof HornStrobeEntity alarm) {
            alarm.test(!state.get(ACTIVE));
        }
        return ActionResult.success(world.isClient);
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new HornStrobeEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
        if (world.isClient || !state.get(ACTIVE)) return null;
        return validateTicker(type, SystemSensor.P2RLED_ENTITY, HornStrobeEntity::tick);
    }
}
