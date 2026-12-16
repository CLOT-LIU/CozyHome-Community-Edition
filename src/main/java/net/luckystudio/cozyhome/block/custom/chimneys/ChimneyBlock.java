package net.luckystudio.cozyhome.block.custom.chimneys;
import com.mojang.serialization.MapCodec;

import net.luckystudio.cozyhome.block.util.ModProperties;
import net.luckystudio.cozyhome.block.util.enums.VerticalWithExtraConnectionBlock;
import net.luckystudio.cozyhome.init.CozyHomeBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class ChimneyBlock extends BaseEntityBlock {

    public static final EnumProperty<VerticalWithExtraConnectionBlock> STACKABLE_BLOCK = ModProperties.VERTICAL_WITH_EXTRA_CONNECTION;
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    public static final VoxelShape SINGLE = Block.box(0, 0, 0, 16, 16, 16);
    public static final VoxelShape TOP = Shapes.or(
            Block.box(0, 4, 0, 16, 16, 16),
            Block.box(2, 0, 2, 14, 4, 14));
    public static final VoxelShape MIDDLE = Block.box(2, 0, 2, 14, 16, 14);
    public static final VoxelShape EXTRA = Block.box(0, 0, 0, 16, 16, 16);
    public static final VoxelShape BOTTOM = Shapes.or(
            Block.box(2, 4, 2, 14, 16, 14),
            Block.box(0, 0, 0, 16, 4, 16));
    /** 1.21 起方块必须提供 codec；本方块不参与数据驱动序列化。 */
    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(ChimneyBlock::new);
    }

    public ChimneyBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(STACKABLE_BLOCK, VerticalWithExtraConnectionBlock.HEAD)
                .setValue(LIT, false));
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ChimneyBlockEntity(pos, state);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(STACKABLE_BLOCK, LIT);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(STACKABLE_BLOCK)) {
            case SINGLE -> SINGLE;
            case HEAD -> TOP;
            case MIDDLE -> MIDDLE;
            case EXTENDED -> EXTRA;
            case TAIL -> BOTTOM;
        };
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return this.defaultBlockState()
                .setValue(STACKABLE_BLOCK, VerticalWithExtraConnectionBlock.SINGLE)
                .setValue(LIT, isLit(ctx.getLevel(), ctx.getClickedPos()));
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        BlockState relativeHeadBlock = level.getBlockState(pos.above());
        BlockState relativeTailBlock = level.getBlockState(pos.below());

        // 统计水平方向非空气的邻接面数量
        int horizontalSides = 0;
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            if (!level.getBlockState(pos.relative(dir)).isAir()) {
                horizontalSides++;
            }
        }

        VerticalWithExtraConnectionBlock connectionType = getLinearConnectionBlockType(state, relativeHeadBlock, relativeTailBlock, horizontalSides);
        return state.setValue(STACKABLE_BLOCK, connectionType).setValue(LIT, isLit(level, pos));
    }

    /** 检查下方 1 格：同类烟囱取其 LIT，熔炉/营火取其 LIT。 */
    private boolean isLit(LevelAccessor level, BlockPos pos) {
        BlockPos posBelow = pos.below();
        BlockState stateBelow = level.getBlockState(posBelow);
        Block blockBelow = stateBelow.getBlock();
        if (blockBelow == this) {
            return stateBelow.getValue(LIT);
        }
        if (blockBelow instanceof AbstractFurnaceBlock || blockBelow instanceof CampfireBlock) {
            return stateBelow.getValue(BlockStateProperties.LIT);
        }
        return false;
    }

    private VerticalWithExtraConnectionBlock getLinearConnectionBlockType(BlockState state, BlockState above, BlockState below, int sides) {
        boolean headConnected = above.is(state.getBlock());
        boolean tailConnected = below.is(state.getBlock());

        if (sides >= 3 && tailConnected) return VerticalWithExtraConnectionBlock.EXTENDED;
        if (headConnected && tailConnected) return VerticalWithExtraConnectionBlock.MIDDLE;
        if (headConnected) return VerticalWithExtraConnectionBlock.TAIL;
        if (tailConnected) return VerticalWithExtraConnectionBlock.HEAD;
        return VerticalWithExtraConnectionBlock.SINGLE;
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide && state.getValue(LIT) && state.getValue(STACKABLE_BLOCK) == VerticalWithExtraConnectionBlock.HEAD
                ? createTickerHelper(type, CozyHomeBlockEntities.CHIMNEY_BLOCK_ENTITY.get(), ChimneyBlockEntity::clientTick)
                : null;
    }
}
