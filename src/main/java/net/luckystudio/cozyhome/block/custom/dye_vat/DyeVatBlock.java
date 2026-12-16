package net.luckystudio.cozyhome.block.custom.dye_vat;
import com.mojang.serialization.MapCodec;

import net.luckystudio.cozyhome.block.custom.water_holding_blocks.AbstractWaterHoldingBlockEntity;
import net.luckystudio.cozyhome.block.util.ModProperties;
import net.luckystudio.cozyhome.block.util.enums.ContainsBlock;
import net.luckystudio.cozyhome.block.util.interfaces.WaterHoldingBlock;
import net.luckystudio.cozyhome.init.CozyHomeBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * 染缸：5 级液面（0~5）的液体容器，水龙头在 {@code FACING} 那一侧。
 * 抽水逻辑复用 {@link AbstractWaterHoldingBlockEntity#tick}，与水槽/浴缸同一套。
 */
public class DyeVatBlock extends BaseEntityBlock implements WaterHoldingBlock {

    public static final BooleanProperty TRIGGERED = BlockStateProperties.TRIGGERED;
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final EnumProperty<ContainsBlock> CONTAINS = ModProperties.CONTAINS;
    public static final IntegerProperty LEVEL = ModProperties.FILLED_LEVEL_0_5;
    public static final int MAX_LEVEL = 5;
    /** 1.21 起方块必须提供 codec；本方块不参与数据驱动序列化。 */
    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(DyeVatBlock::new);
    }

    public DyeVatBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(TRIGGERED, false)
                .setValue(FACING, Direction.NORTH)
                .setValue(CONTAINS, ContainsBlock.NONE)
                .setValue(LEVEL, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(TRIGGERED, FACING, CONTAINS, LEVEL);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    /** 缸内是中空的，选择框统一用整格，保证缸口也能右键到。 */
    @Override
    public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return Shapes.block();
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return Shapes.block();
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return this.defaultBlockState().setValue(FACING, ctx.getHorizontalDirection());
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
    public float getLiquidLevelHeight(BlockState state) {
        int level = state.getValue(LEVEL);
        return Math.max(1, level) * 3.0F / 16.0F;
    }

    @Override
    public List<Direction> getDirectionsToPull(BlockState state) {
        return List.of(state.getValue(FACING));
    }

    @Override
    public boolean isFull(BlockState state) {
        return state.getValue(LEVEL) >= MAX_LEVEL;
    }

    @Override
    public void addLiquid(BlockState state, Level world, BlockPos pos, BlockPos liquidPos) {
        BlockState pullState = world.getBlockState(liquidPos);
        ContainsBlock contains;
        if (WaterHoldingBlock.isWater(pullState.getFluidState()) || pullState.getBlock() == Blocks.WATER_CAULDRON) {
            contains = ContainsBlock.WATER;
        } else if (WaterHoldingBlock.isLava(pullState.getFluidState()) || pullState.getBlock() == Blocks.LAVA_CAULDRON) {
            contains = ContainsBlock.LAVA;
        } else {
            return;
        }
        // 炼药锅被抽走一格后变回空锅
        if (pullState.getBlock() == Blocks.WATER_CAULDRON || pullState.getBlock() == Blocks.LAVA_CAULDRON) {
            world.setBlock(liquidPos, Blocks.CAULDRON.defaultBlockState(), Block.UPDATE_ALL);
        }
        int newLevel = Math.min(MAX_LEVEL, state.getValue(LEVEL) + 1);
        world.setBlock(pos, state.setValue(LEVEL, newLevel).setValue(CONTAINS, contains), Block.UPDATE_ALL);
    }

    @Override
    public void removeLiquid(BlockState state, Level world, BlockPos pos) {
        int level = state.getValue(LEVEL);
        if (level <= 0) return;
        int newLevel = level - 1;
        world.setBlock(pos, state.setValue(LEVEL, newLevel)
                .setValue(CONTAINS, newLevel == 0 ? ContainsBlock.NONE : state.getValue(CONTAINS)), Block.UPDATE_ALL);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        Item item = stack.getItem();
        ContainsBlock contents = state.getValue(CONTAINS);
        int level = state.getValue(LEVEL);

        // 潜行：切换抽水开关
        if (player.isShiftKeyDown() && hand == InteractionHand.MAIN_HAND
                && item != Items.WATER_BUCKET && item != Items.LAVA_BUCKET && item != Items.BUCKET) {
            return WaterHoldingBlock.toggleSwitch(state, world, pos, player);
        }

        // 倒液体：直接灌满
        if ((item == Items.WATER_BUCKET || item == Items.LAVA_BUCKET) && level < MAX_LEVEL) {
            ContainsBlock newContents = item == Items.WATER_BUCKET ? ContainsBlock.WATER : ContainsBlock.LAVA;
            player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.BUCKET)));
            player.awardStat(Stats.FILL_CAULDRON);
            player.awardStat(Stats.ITEM_USED.get(item));
            world.setBlock(pos, state.setValue(LEVEL, MAX_LEVEL).setValue(CONTAINS, newContents), Block.UPDATE_ALL);
            world.playSound(null, pos, newContents == ContainsBlock.WATER ? SoundEvents.BUCKET_EMPTY : SoundEvents.BUCKET_EMPTY_LAVA,
                    SoundSource.BLOCKS, 1.0F, 1.0F);
            return ItemInteractionResult.sidedSuccess(world.isClientSide);
        }

        // 舀液体
        if (item == Items.BUCKET && level == MAX_LEVEL && contents != ContainsBlock.NONE) {
            ItemStack filled = contents == ContainsBlock.WATER ? new ItemStack(Items.WATER_BUCKET) : new ItemStack(Items.LAVA_BUCKET);
            player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, filled));
            player.awardStat(Stats.USE_CAULDRON);
            player.awardStat(Stats.ITEM_USED.get(item));
            world.setBlock(pos, state.setValue(LEVEL, 0).setValue(CONTAINS, ContainsBlock.NONE), Block.UPDATE_ALL);
            world.playSound(null, pos, contents == ContainsBlock.WATER ? SoundEvents.BUCKET_FILL : SoundEvents.BUCKET_FILL_LAVA,
                    SoundSource.BLOCKS, 1.0F, 1.0F);
            return ItemInteractionResult.sidedSuccess(world.isClientSide);
        }

        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new DyeVatBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return createTickerHelper(type, CozyHomeBlockEntities.DYE_VAT_BLOCK_ENTITY.get(),
                (lvl, pos, st, be) -> AbstractWaterHoldingBlockEntity.tick(lvl, pos, st, be));
    }
}
