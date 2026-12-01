package net.luckystudio.cozyhome.block.custom.counters;

import net.luckystudio.cozyhome.block.custom.water_holding_blocks.sink.SinkCounterBlock;
import net.luckystudio.cozyhome.block.util.ModProperties;
import net.luckystudio.cozyhome.block.util.interfaces.ConnectingBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.StairsShape;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/** 普通柜台（无容器），对应 Fabric CounterBlock。 */
public class CounterBlock extends Block implements ConnectingBlock {

    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final EnumProperty<StairsShape> SHAPE = BlockStateProperties.STAIRS_SHAPE;

    public static final VoxelShape COUNTER_TOP = Block.box(0, 12, 0, 16, 16, 16);
    public static final VoxelShape NORTH_EAST_INNER = Block.box(0, 0, 0, 14, 12, 16);
    public static final VoxelShape NORTH_WEST_INNER = Block.box(2, 0, 0, 16, 12, 16);
    public static final VoxelShape SOUTH_EAST_INNER = Block.box(2, 0, 0, 16, 12, 16);
    public static final VoxelShape SOUTH_WEST_INNER = Block.box(0, 0, 0, 14, 12, 16);
    public static final VoxelShape NORTH_EAST_OUTER = Block.box(2, 0, 0, 16, 12, 14);
    public static final VoxelShape NORTH_WEST_OUTER = Block.box(0, 0, 0, 14, 12, 14);
    public static final VoxelShape SOUTH_EAST_OUTER = Block.box(2, 0, 2, 16, 12, 16);
    public static final VoxelShape SOUTH_WEST_OUTER = Block.box(0, 0, 2, 14, 12, 16);

    public static final VoxelShape NORTH_STRAIGHT = Shapes.or(COUNTER_TOP, Block.box(0, 0, 0, 16, 12, 14));
    public static final VoxelShape NORTH_INNER_LEFT = Shapes.or(COUNTER_TOP, NORTH_EAST_INNER);
    public static final VoxelShape NORTH_INNER_RIGHT = Shapes.or(COUNTER_TOP, NORTH_WEST_INNER);
    public static final VoxelShape NORTH_OUTER_LEFT = Shapes.or(COUNTER_TOP, NORTH_WEST_OUTER);
    public static final VoxelShape NORTH_OUTER_RIGHT = Shapes.or(COUNTER_TOP, NORTH_EAST_OUTER);
    public static final VoxelShape EAST_STRAIGHT = Shapes.or(COUNTER_TOP, Block.box(2, 0, 0, 16, 12, 16));
    public static final VoxelShape EAST_INNER_LEFT = Shapes.or(COUNTER_TOP, NORTH_WEST_INNER);
    public static final VoxelShape EAST_INNER_RIGHT = Shapes.or(COUNTER_TOP, SOUTH_EAST_INNER);
    public static final VoxelShape EAST_OUTER_LEFT = Shapes.or(COUNTER_TOP, NORTH_EAST_OUTER);
    public static final VoxelShape EAST_OUTER_RIGHT = Shapes.or(COUNTER_TOP, SOUTH_EAST_OUTER);
    public static final VoxelShape SOUTH_STRAIGHT = Shapes.or(COUNTER_TOP, Block.box(0, 0, 2, 16, 12, 16));
    public static final VoxelShape SOUTH_INNER_LEFT = Shapes.or(COUNTER_TOP, SOUTH_EAST_INNER);
    public static final VoxelShape SOUTH_INNER_RIGHT = Shapes.or(COUNTER_TOP, SOUTH_WEST_INNER);
    public static final VoxelShape SOUTH_OUTER_LEFT = Shapes.or(COUNTER_TOP, SOUTH_EAST_OUTER);
    public static final VoxelShape SOUTH_OUTER_RIGHT = Shapes.or(COUNTER_TOP, SOUTH_WEST_OUTER);
    public static final VoxelShape WEST_STRAIGHT = Shapes.or(COUNTER_TOP, Block.box(0, 0, 0, 14, 12, 16));
    public static final VoxelShape WEST_INNER_LEFT = Shapes.or(COUNTER_TOP, SOUTH_WEST_INNER);
    public static final VoxelShape WEST_INNER_RIGHT = Shapes.or(COUNTER_TOP, NORTH_EAST_INNER);
    public static final VoxelShape WEST_OUTER_LEFT = Shapes.or(COUNTER_TOP, SOUTH_WEST_OUTER);
    public static final VoxelShape WEST_OUTER_RIGHT = Shapes.or(COUNTER_TOP, NORTH_WEST_OUTER);

    public CounterBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(SHAPE, StairsShape.STRAIGHT));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, SHAPE);
    }

    private VoxelShape getCounterShape(BlockState state) {
        Direction direction = state.getValue(FACING);
        return switch (direction) {
            case NORTH -> switch (state.getValue(SHAPE)) {
                case STRAIGHT -> NORTH_STRAIGHT;
                case INNER_LEFT -> NORTH_INNER_LEFT;
                case INNER_RIGHT -> NORTH_INNER_RIGHT;
                case OUTER_LEFT -> NORTH_OUTER_LEFT;
                case OUTER_RIGHT -> NORTH_OUTER_RIGHT;
            };
            case EAST -> switch (state.getValue(SHAPE)) {
                case STRAIGHT -> EAST_STRAIGHT;
                case INNER_LEFT -> EAST_INNER_LEFT;
                case INNER_RIGHT -> EAST_INNER_RIGHT;
                case OUTER_LEFT -> EAST_OUTER_LEFT;
                case OUTER_RIGHT -> EAST_OUTER_RIGHT;
            };
            case SOUTH -> switch (state.getValue(SHAPE)) {
                case STRAIGHT -> SOUTH_STRAIGHT;
                case INNER_LEFT -> SOUTH_INNER_LEFT;
                case INNER_RIGHT -> SOUTH_INNER_RIGHT;
                case OUTER_LEFT -> SOUTH_OUTER_LEFT;
                case OUTER_RIGHT -> SOUTH_OUTER_RIGHT;
            };
            case WEST -> switch (state.getValue(SHAPE)) {
                case STRAIGHT -> WEST_STRAIGHT;
                case INNER_LEFT -> WEST_INNER_LEFT;
                case INNER_RIGHT -> WEST_INNER_RIGHT;
                case OUTER_LEFT -> WEST_OUTER_LEFT;
                case OUTER_RIGHT -> WEST_OUTER_RIGHT;
            };
            default -> NORTH_STRAIGHT;
        };
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return this.getCounterShape(state);
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return this.getCounterShape(state);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        BlockPos pos = ctx.getClickedPos();
        BlockState state = this.defaultBlockState()
                .setValue(FACING, ctx.getHorizontalDirection());
        return state.setValue(SHAPE, ModProperties.setStairShapeNoFlip(state, ctx.getLevel(), pos));
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        return direction.getAxis().isHorizontal()
                ? state.setValue(SHAPE, ModProperties.setStairShapeNoFlip(state, level, pos))
                : super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    public boolean isMatchingBlock(BlockState targetState) {
        return targetState.getBlock() instanceof CounterBlock
                || targetState.getBlock() instanceof StorageCounterBlock
                || targetState.getBlock() instanceof SinkCounterBlock;
    }
}
