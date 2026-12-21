package dev.systemsensor;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.*;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.ActionResult;
import net.minecraft.util.BlockMirror;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

public final class HornStrobeBlock extends BlockWithEntity {
    public static final MapCodec<HornStrobeBlock> CODEC = createCodec(HornStrobeBlock::new);
    public static final DirectionProperty FACING = Properties.HORIZONTAL_FACING;
    public static final BooleanProperty ACTIVE = BooleanProperty.of("active");
    public static final BooleanProperty LIT = Properties.LIT;

    // Flush mount, including the lens. One block is one metre.
    public static final double WIDTH = 0.1194, HEIGHT = 0.144, DEPTH = 0.0526;
    private static final double LEFT = (1 - WIDTH) / 2, BOTTOM = (1 - HEIGHT) / 2;
    private static final VoxelShape NORTH = VoxelShapes.cuboid(LEFT, BOTTOM, 1-DEPTH, 1-LEFT, 1-BOTTOM, 1);
    private static final VoxelShape SOUTH = VoxelShapes.cuboid(LEFT, BOTTOM, 0, 1-LEFT, 1-BOTTOM, DEPTH);
    private static final VoxelShape EAST = VoxelShapes.cuboid(0, BOTTOM, LEFT, DEPTH, 1-BOTTOM, 1-LEFT);
    private static final VoxelShape WEST = VoxelShapes.cuboid(1-DEPTH, BOTTOM, LEFT, 1, 1-BOTTOM, 1-LEFT);

    public HornStrobeBlock(Settings settings) {
        super(settings);
        setDefaultState(getDefaultState().with(FACING, Direction.NORTH).with(ACTIVE, false).with(LIT, false));
    }

    @Override
    protected MapCodec<HornStrobeBlock> getCodec() {
        return CODEC;
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(FACING, ACTIVE, LIT);
    }

    @Override
    public BlockState getPlacementState(ItemPlacementContext context) {
        Direction side = context.getSide();
        if (side.getAxis().isVertical()) return null;
        BlockState state = getDefaultState().with(FACING, side);
        return state.canPlaceAt(context.getWorld(), context.getBlockPos()) ? state : null;
    }

    @Override
    protected boolean canPlaceAt(BlockState state, WorldView world, BlockPos pos) {
        Direction front = state.get(FACING);
        BlockPos wall = pos.offset(front.getOpposite());
        return world.getBlockState(wall).isSideSolidFullSquare(world, wall, front);
    }

    @Override
    protected BlockState getStateForNeighborUpdate(BlockState state, Direction side, BlockState neighbor,
                                                   WorldAccess world, BlockPos pos, BlockPos neighborPos) {
        if (side == state.get(FACING).getOpposite() && !canPlaceAt(state, world, pos)) {
            return Blocks.AIR.getDefaultState();
        }
        return super.getStateForNeighborUpdate(state, side, neighbor, world, pos, neighborPos);
    }

    @Override
    protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return switch (state.get(FACING)) {
            case EAST -> EAST;
            case WEST -> WEST;
            case SOUTH -> SOUTH;
            default -> NORTH;
        };
    }

    @Override
    protected BlockState rotate(BlockState state, BlockRotation rotation) {
        return state.with(FACING, rotation.rotate(state.get(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, BlockMirror mirror) {
        return rotate(state, mirror.getRotation(state.get(FACING)));
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (!world.isClient && world.getBlockEntity(pos) instanceof HornStrobeEntity alarm) {
            alarm.setActive(!state.get(ACTIVE));
        }
        return ActionResult.success(world.isClient);
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new HornStrobeEntity(pos, state);
    }

    @Override
    protected BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.ENTITYBLOCK_ANIMATED;
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
        if (world.isClient || !state.get(ACTIVE)) return null;
        return validateTicker(type, SystemSensor.P2RLED_ENTITY, HornStrobeEntity::tick);
    }
}
