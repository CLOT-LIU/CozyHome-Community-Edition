package net.luckystudio.cozyhome.block.custom.clocks.grandfather_clock;
import com.mojang.serialization.MapCodec;

import net.luckystudio.cozyhome.block.util.ModProperties;
import net.luckystudio.cozyhome.block.util.enums.TripleTallBlock;
import net.luckystudio.cozyhome.init.CozyHomeBlockEntities;
import net.luckystudio.cozyhome.util.ModScreenTexts;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.List;

// 移植自 Fabric 版 GrandfatherClockBlock（三层高结构）
public class GrandfatherClockBlock extends BaseEntityBlock implements SimpleWaterloggedBlock {

    public static final EnumProperty<TripleTallBlock> TRIPLE_TALL_BLOCK = ModProperties.TRIPLE_TALL_BLOCK;
    public static final BooleanProperty TRIGGERED = BlockStateProperties.TRIGGERED;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    public static final IntegerProperty ROTATION = BlockStateProperties.ROTATION_16;

    private static final VoxelShape BOTTOM_SHAPE = Shapes.join(
            Shapes.join(Block.box(1, 0, 1, 15, 2, 15), Block.box(2, 2, 2, 14, 16, 14), BooleanOp.OR),
            Block.box(1, 16, 1, 15, 28, 15), BooleanOp.OR);
    private static final VoxelShape MIDDLE_SHAPE = Shapes.join(
            Shapes.join(Block.box(1, 0, 1, 15, 2, 15), Block.box(2, 2, 2, 14, 14, 14), BooleanOp.OR),
            Block.box(1, 14, 1, 15, 16, 15), BooleanOp.OR);
    private static final VoxelShape TOP_SHAPE = Shapes.join(
            Shapes.join(Block.box(1, 0, 1, 15, 2, 15), Block.box(2, 2, 2, 14, 14, 14), BooleanOp.OR),
            Block.box(1, 14, 1, 15, 16, 15), BooleanOp.OR);

    private final GrandfatherClockType type;
    /** 1.21 起方块必须提供 codec；本方块不参与数据驱动序列化。 */
    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return MapCodec.unit(this);
    }

    public GrandfatherClockBlock(GrandfatherClockType clockType, Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(WATERLOGGED, false)
                .setValue(TRIPLE_TALL_BLOCK, TripleTallBlock.BOTTOM)
                .setValue(TRIGGERED, false)
                .setValue(ROTATION, 0));
        this.type = clockType;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(TRIPLE_TALL_BLOCK, TRIGGERED, ROTATION, WATERLOGGED);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(TRIPLE_TALL_BLOCK)) {
            case TOP -> TOP_SHAPE;
            case MIDDLE -> MIDDLE_SHAPE;
            case BOTTOM -> BOTTOM_SHAPE;
        };
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new GrandfatherClockBlockEntity(pos, state);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level world, BlockState state, BlockEntityType<T> type) {
        return state.getValue(TRIPLE_TALL_BLOCK) == TripleTallBlock.TOP
                ? createTickerHelper(type, CozyHomeBlockEntities.GRANDFATHER_CLOCK_BLOCK_ENTITY.get(), GrandfatherClockBlockEntity::tick)
                : null;
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor world, BlockPos pos, BlockPos neighborPos) {
        if (state.getValue(WATERLOGGED)) {
            world.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(world));
        }
        TripleTallBlock currentPart = state.getValue(TRIPLE_TALL_BLOCK);
        if (direction.getAxis() != Direction.Axis.Y) {
            return super.updateShape(state, direction, neighborState, world, pos, neighborPos);
        }
        switch (currentPart) {
            case TOP -> {
                if (direction == Direction.DOWN) {
                    BlockState belowState = world.getBlockState(pos.below());
                    if (!belowState.is(this) || belowState.getValue(TRIPLE_TALL_BLOCK) != TripleTallBlock.MIDDLE) {
                        return Blocks.AIR.defaultBlockState();
                    }
                }
            }
            case MIDDLE -> {
                if (direction == Direction.UP) {
                    BlockState aboveState = world.getBlockState(pos.above());
                    if (!aboveState.is(this) || aboveState.getValue(TRIPLE_TALL_BLOCK) != TripleTallBlock.TOP) {
                        return Blocks.AIR.defaultBlockState();
                    }
                } else if (direction == Direction.DOWN) {
                    BlockState belowState = world.getBlockState(pos.below());
                    if (!belowState.is(this) || belowState.getValue(TRIPLE_TALL_BLOCK) != TripleTallBlock.BOTTOM) {
                        return Blocks.AIR.defaultBlockState();
                    }
                }
            }
            case BOTTOM -> {
                if (direction == Direction.UP) {
                    BlockState aboveState = world.getBlockState(pos.above());
                    if (!aboveState.is(this) || aboveState.getValue(TRIPLE_TALL_BLOCK) != TripleTallBlock.MIDDLE) {
                        world.destroyBlock(pos, true);
                        return Blocks.AIR.defaultBlockState();
                    }
                }
            }
        }
        return super.updateShape(state, direction, neighborState, world, pos, neighborPos);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        BlockPos blockPos = ctx.getClickedPos();
        Level world = ctx.getLevel();
        FluidState fluidState = ctx.getLevel().getFluidState(ctx.getClickedPos());
        boolean water = fluidState.getType() == Fluids.WATER;
        return blockPos.getY() < world.getMaxBuildHeight() - 2
                && world.getBlockState(blockPos.above()).canBeReplaced(ctx)
                && world.getBlockState(blockPos.above(2)).canBeReplaced(ctx)
                ? this.defaultBlockState()
                    .setValue(WATERLOGGED, water)
                    .setValue(ROTATION, Mth.floor((ctx.getRotation() * 16.0F / 360.0F) + 0.5D) & 15)
                    .setValue(TRIPLE_TALL_BLOCK, TripleTallBlock.BOTTOM)
                : null;
    }

    @Override
    public void setPlacedBy(Level world, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack itemStack) {
        BlockPos middlePos = pos.above();
        BlockPos topPos = pos.above(2);
        world.setBlock(middlePos, withWaterloggedState(world, middlePos, this.defaultBlockState()
                .setValue(TRIPLE_TALL_BLOCK, TripleTallBlock.MIDDLE)
                .setValue(ROTATION, state.getValue(ROTATION))), Block.UPDATE_ALL);
        world.setBlock(topPos, withWaterloggedState(world, topPos, this.defaultBlockState()
                .setValue(TRIPLE_TALL_BLOCK, TripleTallBlock.TOP)
                .setValue(ROTATION, state.getValue(ROTATION))), Block.UPDATE_ALL);
    }

    public static BlockState withWaterloggedState(Level world, BlockPos pos, BlockState state) {
        return state.hasProperty(BlockStateProperties.WATERLOGGED)
                ? state.setValue(BlockStateProperties.WATERLOGGED, world.isWaterAt(pos))
                : state;
    }

    @Override
    public BlockState playerWillDestroy(Level world, BlockPos pos, BlockState state, Player player) {
        if (!world.isClientSide) {
            if (player.isCreative()) {
                onBreakInCreative(world, pos, state, player);
            }
        }
        return super.playerWillDestroy(world, pos, state, player);
    }

    protected static void onBreakInCreative(Level world, BlockPos pos, BlockState state, Player player) {
        TripleTallBlock part = state.getValue(TRIPLE_TALL_BLOCK);
        BlockPos posBelow = pos.below();
        BlockState stateBelow = world.getBlockState(posBelow);
        BlockPos posFarBelow = pos.below(2);
        BlockState stateFarBelow = world.getBlockState(posFarBelow);
        if (part == TripleTallBlock.TOP) {
            if (stateBelow.is(state.getBlock()) && stateBelow.getValue(TRIPLE_TALL_BLOCK) == TripleTallBlock.BOTTOM) {
                BlockState replace = stateBelow.getFluidState().is(Fluids.WATER) ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState();
                world.setBlock(posBelow, replace, Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
                world.levelEvent(player, 2001, posBelow, Block.getId(stateBelow));
            }
            if (stateFarBelow.is(state.getBlock()) && stateFarBelow.getValue(TRIPLE_TALL_BLOCK) == TripleTallBlock.BOTTOM) {
                BlockState replace = stateFarBelow.getFluidState().is(Fluids.WATER) ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState();
                world.setBlock(posFarBelow, replace, Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
                world.levelEvent(player, 2001, posFarBelow, Block.getId(stateFarBelow));
            }
        } else if (part == TripleTallBlock.MIDDLE) {
            if (stateBelow.is(state.getBlock()) && stateBelow.getValue(TRIPLE_TALL_BLOCK) == TripleTallBlock.BOTTOM) {
                BlockState replace = stateBelow.getFluidState().is(Fluids.WATER) ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState();
                world.setBlock(posBelow, replace, Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
                world.levelEvent(player, 2001, posBelow, Block.getId(stateBelow));
            }
        }
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!world.isClientSide) {
            long time = world.getDayTime() % 24000;
            String formattedTime = formatInGameTime(time);
            String symbol = (time >= 0 && time < 12300) || (time > 23850) ? "§6☀§f " : "§9☽§f ";
            player.displayClientMessage(Component.literal(symbol + formattedTime), true);
        }
        return ItemInteractionResult.sidedSuccess(world.isClientSide);
    }

    private String formatInGameTime(long time) {
        int hours = (int) (time / 1000 + 6) % 24;
        int minutes = (int) (time % 1000 * 60 / 1000);
        String period = hours >= 12 ? "PM" : "AM";
        hours = hours % 12;
        if (hours == 0) hours = 12;
        return String.format("%02d:%02d %s", hours, minutes, period);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(ROTATION, rotation.rotate(state.getValue(ROTATION), 16));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.setValue(ROTATION, mirror.mirror(state.getValue(ROTATION), 16));
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    public void appendHoverText(ItemStack stack, net.minecraft.world.item.Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.empty());
        tooltip.add(Component.translatable("tooltip.cozyhome.interact_with_hand").withStyle(ChatFormatting.GRAY));
        tooltip.add(ModScreenTexts.entry().append(Component.translatable("tooltip.cozyhome.tells_time")));
    }

    public GrandfatherClockType getGrandfatherClockType() {
        return this.type;
    }

    public enum GrandfatherClockType {
        OAK, SPRUCE, BIRCH, JUNGLE, ACACIA, DARK_OAK, MANGROVE, CHERRY, BAMBOO,
        CRIMSON, WARPED, PRINCESS, IRON, GLASS, UNDEAD, OMINOUS
    }
}
