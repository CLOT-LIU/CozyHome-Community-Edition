package net.luckystudio.cozyhome.block.custom.chandelier;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * 两格高的吊灯：上半（{@link Half#TOP}）挂在方块下方，下半（{@link Half#BOTTOM}）是灯体。
 * 模型横向铺开 3 格，因此方块本身必须 noOcclusion，选择框固定为整格。
 */
public class ChandelierBlock extends Block {

    public static final EnumProperty<Half> HALF = BlockStateProperties.HALF;
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    /** 静默移除：不掉落 + 不触发邻居形状更新。 */
    private static final int SILENT_REMOVE =
            Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS | Block.UPDATE_KNOWN_SHAPE;

    public ChandelierBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(HALF, Half.TOP)
                .setValue(LIT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HALF, LIT);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    /** 模型超出单格范围，选择框用整格保证槽心也能右键到。 */
    @Override
    public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return Shapes.block();
    }

    /** 装饰方块，不阻挡玩家移动。 */
    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    public int getLightEmission(BlockState state, BlockGetter world, BlockPos pos) {
        return state.getValue(LIT) ? 15 : 0;
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        Level level = ctx.getLevel();
        BlockPos pos = ctx.getClickedPos();
        BlockPos lowerPos = pos.below();
        BlockPos ceiling = pos.above();
        if (!level.getBlockState(lowerPos).canBeReplaced(ctx)) return null;
        if (!level.getBlockState(ceiling).isFaceSturdy(level, ceiling, Direction.DOWN)) return null;
        return this.defaultBlockState().setValue(HALF, Half.TOP);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        level.setBlock(pos.below(), state.setValue(HALF, Half.BOTTOM), Block.UPDATE_ALL);
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        if (state.getValue(HALF) == Half.TOP) {
            BlockPos ceiling = pos.above();
            return level.getBlockState(ceiling).isFaceSturdy(level, ceiling, Direction.DOWN);
        }
        return true;
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
                                  LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        Direction otherPart = state.getValue(HALF) == Half.TOP ? Direction.DOWN : Direction.UP;
        if (direction == otherPart) {
            return neighborState.is(this) && neighborState.getValue(HALF) != state.getValue(HALF)
                    ? state
                    : Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide) {
            boolean lit = !state.getValue(LIT);
            level.setBlock(pos, state.setValue(LIT, lit), Block.UPDATE_ALL);
            BlockPos otherPos = pos.relative(state.getValue(HALF) == Half.TOP ? Direction.DOWN : Direction.UP);
            BlockState otherState = level.getBlockState(otherPos);
            if (otherState.is(this)) {
                level.setBlock(otherPos, otherState.setValue(LIT, lit), Block.UPDATE_ALL);
            }
            level.playSound(null, pos, lit ? SoundEvents.LANTERN_PLACE : SoundEvents.LANTERN_BREAK,
                    SoundSource.BLOCKS, 0.8F, 1.0F);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    /** 创造模式挖掘一律不掉落：双半方块会连带破坏另一半，容易产生误掉。 */
    @Override
    public java.util.List<ItemStack> getDrops(BlockState state, net.minecraft.world.level.storage.loot.LootParams.Builder params) {
        net.minecraft.world.entity.Entity entity =
                params.getOptionalParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.THIS_ENTITY);
        if (entity instanceof Player player && player.isCreative()) {
            return java.util.List.of();
        }
        return super.getDrops(state, params);
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        // 创造模式：无论挖的是哪一半，都先静默移除另一半，否则它会经 updateShape 掉落物品
        if (!level.isClientSide && (player == null || player.isCreative())) {
            BlockPos otherPos = pos.relative(state.getValue(HALF) == Half.TOP ? Direction.DOWN : Direction.UP);
            BlockState otherState = level.getBlockState(otherPos);
            // 两次移除都带 UPDATE_KNOWN_SHAPE：跳过邻居形状更新，
            // 从而不触发任何 updateShape → destroyBlock(true) 掉落路径（该路径 entity 为 null，getDrops 拦不住）
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), SILENT_REMOVE);
            if (otherState.is(this) && otherState.getValue(HALF) != state.getValue(HALF)) {
                level.setBlock(otherPos, Blocks.AIR.defaultBlockState(), SILENT_REMOVE);
                level.levelEvent(player, 2001, otherPos, Block.getId(otherState));
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }
}
