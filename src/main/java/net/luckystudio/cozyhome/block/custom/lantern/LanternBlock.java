package net.luckystudio.cozyhome.block.custom.lantern;
import net.minecraft.world.item.ItemStack;

import net.luckystudio.cozyhome.block.util.ModProperties;
import net.luckystudio.cozyhome.init.CozyHomeSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 可悬挂的灯笼：站立放置或挂在天花板下，右键切换点亮。
 * 四套旋转模型由 {@code omni_rotation}（0~3）选择，点亮状态只影响光照与自发光。
 */
public class LanternBlock extends Block {

    public static final IntegerProperty OMNI_ROTATION = ModProperties.OMNI_ROTATION;
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    public static final BooleanProperty HANGING = BlockStateProperties.HANGING;

    private static final VoxelShape STANDING_SHAPE = Block.box(0, 0, 0, 16, 12, 16);
    private static final VoxelShape HANGING_SHAPE = Block.box(0, 0, 0, 16, 16, 16);

    public LanternBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(OMNI_ROTATION, 0)
                .setValue(LIT, false)
                .setValue(HANGING, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(OMNI_ROTATION, LIT, HANGING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        // 对着方块底面放置 = 悬挂
        boolean hanging = ctx.getClickedFace() == Direction.DOWN;
        return this.defaultBlockState()
                .setValue(HANGING, hanging)
                .setValue(OMNI_ROTATION, omniRotation(ctx.getHorizontalDirection().getOpposite()));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(HANGING) ? HANGING_SHAPE : STANDING_SHAPE;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(HANGING) ? HANGING_SHAPE : STANDING_SHAPE;
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        if (state.getValue(HANGING)) {
            BlockPos above = pos.above();
            return level.getBlockState(above).isFaceSturdy(level, above, Direction.DOWN);
        }
        BlockPos below = pos.below();
        return level.getBlockState(below).isFaceSturdy(level, below, Direction.UP);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
                                  LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        boolean supportAbove = state.getValue(HANGING);
        if ((supportAbove && direction == Direction.UP) || (!supportAbove && direction == Direction.DOWN)) {
            return this.canSurvive(state, level, pos) ? state : Blocks.AIR.defaultBlockState();
        }
        return state;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) return ItemInteractionResult.SUCCESS;
        BlockState newState = state.cycle(LIT);
        level.setBlock(pos, newState, Block.UPDATE_ALL);
        level.playSound(null, pos, CozyHomeSounds.LAMP_TOGGLE.get(), SoundSource.BLOCKS, 0.3F,
                newState.getValue(LIT) ? 1.0F : 0.8F);
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        int delta = switch (rotation) {
            case CLOCKWISE_90 -> 1;
            case CLOCKWISE_180 -> 2;
            case COUNTERCLOCKWISE_90 -> 3;
            default -> 0;
        };
        return state.setValue(OMNI_ROTATION, (state.getValue(OMNI_ROTATION) + delta) & 3);
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        if (mirror == Mirror.NONE) return state;
        return state.setValue(OMNI_ROTATION, (state.getValue(OMNI_ROTATION) + 2) & 3);
    }

    /** 把水平朝向映射成 4 个模型角度。 */
    private static int omniRotation(Direction direction) {
        return switch (direction) {
            case SOUTH -> 0;
            case WEST -> 1;
            case NORTH -> 2;
            default -> 3;
        };
    }
}
