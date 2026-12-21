package dev.systemsensor;

import net.minecraft.block.*;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.BlockMirror;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

public abstract class WallDeviceBlock extends BlockWithEntity {
    public static final DirectionProperty FACING = Properties.HORIZONTAL_FACING;
    public static final BooleanProperty ACTIVE = BooleanProperty.of("active");

    // Five sixteenths of a block for a 144 mm horn strobe. Shared by both renderers and hitboxes.
    public static final double BLOCKS_PER_MM = 5.0 / (16 * 144);
    private final VoxelShape north, south, east, west;

    protected WallDeviceBlock(Settings settings, double widthMm, double heightMm, double depthMm) {
        super(settings);
        setDefaultState(getDefaultState().with(FACING, Direction.NORTH).with(ACTIVE, false));
        double x = (1 - widthMm * BLOCKS_PER_MM) / 2;
        double y = (1 - heightMm * BLOCKS_PER_MM) / 2;
        double d = depthMm * BLOCKS_PER_MM;
        north = VoxelShapes.cuboid(x, y, 1-d, 1-x, 1-y, 1);
        south = VoxelShapes.cuboid(x, y, 0, 1-x, 1-y, d);
        east = VoxelShapes.cuboid(0, y, x, d, 1-y, 1-x);
        west = VoxelShapes.cuboid(1-d, y, x, 1, 1-y, 1-x);
    }

    @Override
    protected BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.ENTITYBLOCK_ANIMATED;
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(FACING, ACTIVE);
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
            case EAST -> east;
            case WEST -> west;
            case SOUTH -> south;
            default -> north;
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
}
