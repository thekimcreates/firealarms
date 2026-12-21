package dev.systemsensor;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public final class PullStationBlock extends MountedDeviceBlock {
    private static final MapCodec<PullStationBlock> CODEC = createCodec(PullStationBlock::new);

    public PullStationBlock(Settings settings) {
        super(settings, 104.67, 139.7, 35.31, false);
    }

    @Override
    protected MapCodec<PullStationBlock> getCodec() {
        return CODEC;
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new PullStationEntity(pos, state);
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (world instanceof ServerWorld server) {
            boolean pulled = AlarmNetwork.get(server).toggle(server, pos);
            world.playSound(null, pos, SoundEvents.BLOCK_LEVER_CLICK, SoundCategory.BLOCKS, 0.4f, pulled ? 0.7f : 1.1f);
        }
        return ActionResult.success(world.isClient);
    }

    @Override
    protected void onStateReplaced(BlockState state, World world, BlockPos pos, BlockState next, boolean moved) {
        if (world instanceof ServerWorld server && !next.isOf(this)) {
            AlarmNetwork.get(server).remove(server, pos);
        }
        super.onStateReplaced(state, world, pos, next, moved);
    }
}
