package net.luckystudio.cozyhome.block.custom.telescope;
import com.mojang.serialization.MapCodec;

import net.luckystudio.cozyhome.util.ModScreenTexts;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * 望远镜方块：Fabric 版移植（去除了 Fabric 1.21 新增的"坐下看月相"交互，
 * 对齐 jar 原始行为：右键直接显示月相文案）。
 */
public class TelescopeBlock extends BaseEntityBlock implements SimpleWaterloggedBlock {

    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    /** 望远镜碰撞箱：中心 6x16x6（单位 1/16），覆盖整块。 */
    public static final VoxelShape SHAPE = Block.box(5, 0, 5, 11, 16, 11);

    private static final List<String> GENERAL_FACTS = List.of(
            "message.cozyhome.telescope.moon_fact_0",
            "message.cozyhome.telescope.moon_fact_1",
            "message.cozyhome.telescope.moon_fact_2"
    );

    private static final List<String> FULL_MOON_FACTS = List.of(
            "message.cozyhome.telescope.full_moon_facts_0",
            "message.cozyhome.telescope.full_moon_facts_1",
            "message.cozyhome.telescope.full_moon_facts_2",
            "message.cozyhome.telescope.full_moon_facts_3",
            "message.cozyhome.telescope.full_moon_facts_4",
            "message.cozyhome.telescope.moon_fact_0"
    );
    private static final List<String> WANING_GIBBOUS_FACTS = List.of(
            "message.cozyhome.telescope.waning_gibbous_facts_0",
            "message.cozyhome.telescope.moon_fact_1"
    );
    private static final List<String> LAST_QUARTER_FACTS = List.of(
            "message.cozyhome.telescope.last_quarter_facts_0",
            "message.cozyhome.telescope.moon_fact_2"
    );
    private static final List<String> WANING_CRESCENT_FACTS = List.of(
            "message.cozyhome.telescope.waning_crescent_facts_0",
            "message.cozyhome.telescope.moon_fact_0"
    );
    private static final List<String> NEW_MOON_FACTS = List.of(
            "message.cozyhome.telescope.new_moon_facts_0",
            "message.cozyhome.telescope.new_moon_facts_1",
            "message.cozyhome.telescope.new_moon_facts_2",
            "message.cozyhome.telescope.moon_fact_1"
    );
    private static final List<String> WAXING_CRESCENT_FACTS = List.of(
            "message.cozyhome.telescope.waxing_crescent_facts_0",
            "message.cozyhome.telescope.moon_fact_2"
    );
    private static final List<String> FIRST_QUARTER_FACTS = List.of(
            "message.cozyhome.telescope.first_quarter_facts_0",
            "message.cozyhome.telescope.moon_fact_0"
    );
    private static final List<String> WAXING_GIBBOUS_FACTS = List.of(
            "message.cozyhome.telescope.waxing_gibbous_facts_0",
            "message.cozyhome.telescope.moon_fact_1"
    );

    private static String randomText(RandomSource random, List<String> facts) {
        return facts.get(random.nextInt(facts.size()));
    }
    /** 1.21 起方块必须提供 codec；本方块不参与数据驱动序列化。 */
    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(TelescopeBlock::new);
    }

    public TelescopeBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(WATERLOGGED, false)
                .setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, WATERLOGGED);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TelescopeBlockEntity(pos, state);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        FluidState fluidState = ctx.getLevel().getFluidState(ctx.getClickedPos());
        return this.defaultBlockState()
                .setValue(FACING, ctx.getHorizontalDirection())
                .setValue(WATERLOGGED, fluidState.getType() == Fluids.WATER);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor world, BlockPos pos, BlockPos neighborPos) {
        if (state.getValue(WATERLOGGED)) {
            world.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(world));
        }
        return super.updateShape(state, direction, neighborState, world, pos, neighborPos);
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    /**
     * 右键交互：无论潜行与否都显示月相文案（jar 版原始行为，Fabric 1.21 新增的"坐下"已移除）。
     * 服务端发送消息，避免客户端+服务端双发。
     */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (world.isClientSide) {
            return ItemInteractionResult.SUCCESS;
        }
        boolean isDay = world.isDay();
        if (isDay) {
            player.displayClientMessage(Component.translatable("message.cozyhome.telescope.cant_use"), true);
        } else {
            int phase = world.getMoonPhase();
            String moonPhaseSymbol = getMoonSymbol(phase);
            Component moonPhaseName = Component.translatable(getMoonPhaseName(phase));
            Component moonPhaseFact = Component.translatable(getMoonPhaseFact(world.getRandom(), phase));
            Component message = Component.literal(moonPhaseSymbol)
                    .append(moonPhaseName)
                    .append(": ")
                    .append(moonPhaseFact);
            player.displayClientMessage(message, true);
        }
        return ItemInteractionResult.SUCCESS;
    }

    private String getMoonSymbol(int phase) {
        return switch (phase) {
            case 0 -> "§9§l\uD83C\uDF15§r ";
            case 1 -> "§9§l\uD83C\uDF16§r ";
            case 2 -> "§9§l\uD83C\uDF17§r ";
            case 3 -> "§9§l\uD83C\uDF18§r ";
            case 4 -> "§9§l\uD83C\uDF11§r ";
            case 5 -> "§9§l\uD83C\uDF12§r ";
            case 6 -> "§9§l\uD83C\uDF13§r ";
            case 7 -> "§9§l\uD83C\uDF14§r ";
            default -> "";
        };
    }

    private String getMoonPhaseFact(RandomSource random, int phase) {
        return switch (phase) {
            case 0 -> randomText(random, FULL_MOON_FACTS);
            case 1 -> randomText(random, WANING_GIBBOUS_FACTS);
            case 2 -> randomText(random, LAST_QUARTER_FACTS);
            case 3 -> randomText(random, WANING_CRESCENT_FACTS);
            case 4 -> randomText(random, NEW_MOON_FACTS);
            case 5 -> randomText(random, WAXING_CRESCENT_FACTS);
            case 6 -> randomText(random, FIRST_QUARTER_FACTS);
            case 7 -> randomText(random, WAXING_GIBBOUS_FACTS);
            default -> randomText(random, GENERAL_FACTS);
        };
    }

    private String getMoonPhaseName(int phase) {
        return switch (phase) {
            case 0 -> "message.cozyhome.telescope.full_moon";
            case 1 -> "message.cozyhome.telescope.waning_gibbous";
            case 2 -> "message.cozyhome.telescope.last_quarter";
            case 3 -> "message.cozyhome.telescope.waning_crescent";
            case 4 -> "message.cozyhome.telescope.new_moon";
            case 5 -> "message.cozyhome.telescope.waxing_crescent";
            case 6 -> "message.cozyhome.telescope.first_quarter";
            case 7 -> "message.cozyhome.telescope.waxing_gibbous";
            default -> "message.cozyhome.telescope.full_moon";
        };
    }

    @Override
    public void appendHoverText(ItemStack stack, net.minecraft.world.item.Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.empty());
        tooltip.add(Component.translatable("tooltip.cozyhome.interact_with_hand_at_night").withStyle(ChatFormatting.GRAY));
        tooltip.add(ModScreenTexts.entry().append(Component.translatable("tooltip.cozyhome.lunar_tips")));
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }
}
