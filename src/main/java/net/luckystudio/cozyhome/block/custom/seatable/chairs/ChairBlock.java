package net.luckystudio.cozyhome.block.custom.seatable.chairs;
import net.minecraft.world.level.block.BaseEntityBlock;
import com.mojang.serialization.MapCodec;

import net.luckystudio.cozyhome.block.custom.AbstractSeatBlock;
import net.luckystudio.cozyhome.block.util.ModProperties;
import net.luckystudio.cozyhome.block.util.interfaces.SeatBlock;
import net.luckystudio.cozyhome.block.util.interfaces.TuckableBlock;
import net.luckystudio.cozyhome.config.CozyHomeConfig;
import net.luckystudio.cozyhome.init.CozyHomeItems;
import net.luckystudio.cozyhome.item.custom.CushionItem;
import net.luckystudio.cozyhome.util.ModColorHandler;
import net.luckystudio.cozyhome.util.ModScreenTexts;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ChairBlock extends AbstractSeatBlock implements TuckableBlock {

    public static final BooleanProperty TUCKED = ModProperties.TUCKED;
    public static final IntegerProperty ROTATION = BlockStateProperties.ROTATION_16;

    private static final VoxelShape BASE_SHAPE = Block.box(2, 0, 2, 14, 10, 14);
    public static final VoxelShape TUCKED_SOUTH = Shapes.or(
            Block.box(2, 0, -8, 14, 10, 4),
            Block.box(2, 10, 2, 14, 24, 4));
    public static final VoxelShape TUCKED_WEST = Shapes.or(
            Block.box(12, 0, 2, 24, 10, 14),
            Block.box(12, 10, 2, 14, 24, 14));
    public static final VoxelShape TUCKED_NORTH = Shapes.or(
            Block.box(2, 0, 12, 14, 10, 24),
            Block.box(2, 10, 12, 14, 24, 14));
    public static final VoxelShape TUCKED_EAST = Shapes.or(
            Block.box(-8, 0, 2, 4, 10, 14),
            Block.box(2, 10, 2, 4, 24, 14));

    private final ChairType type;
    /** 1.21 起方块必须提供 codec；本方块不参与数据驱动序列化。 */
    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return MapCodec.unit(this);
    }

    public ChairBlock(ChairType chairType, Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState()
                .setValue(TUCKED, false)
                .setValue(ROTATION, 0));
        this.type = chairType;
    }

    public ChairType getChairType() {
        return this.type;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(TUCKED, ROTATION);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ChairBlockEntity(pos, state);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (state.getValue(TUCKED)) {
            return switch (state.getValue(ROTATION)) {
                case 0 -> TUCKED_SOUTH;
                case 4 -> TUCKED_WEST;
                case 8 -> TUCKED_NORTH;
                case 12 -> TUCKED_EAST;
                default -> BASE_SHAPE;
            };
        }
        return BASE_SHAPE;
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        Player player = ctx.getPlayer();
        int rotationOffset = player != null && player.isShiftKeyDown() ? 180 : 0;
        BlockState state = super.getStateForPlacement(ctx);
        return state == null ? null : state
                .setValue(TUCKED, false)
                .setValue(ROTATION, rotationFromYaw(ctx.getRotation() + rotationOffset));
    }

    /** 对齐 Fabric 的 RotationPropertyHelper.fromYaw：Math.round(yaw * 16 / 360)，不做 180 偏移。 */
    private static int rotationFromYaw(float yaw) {
        return Mth.floor(yaw * 16.0F / 360.0F + 0.5F) & 15;
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (state.getValue(WATERLOGGED)) {
            level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) return ItemInteractionResult.SUCCESS;
        if (level.getBlockEntity(pos) instanceof ChairBlockEntity chairBlockEntity) {
            ItemStack storedItem = chairBlockEntity.getStack();
            // 椅子渲染只读坐垫物品的 display.color，因此染料写坐垫 NBT（没有坐垫时只提示）。
            // 染料直染是否可用由通用配置决定（创造默认允许、生存默认禁用）。
            if (stack.getItem() instanceof DyeItem && CozyHomeConfig.allowDirectDye(player)) {
                return ModColorHandler.dyeCushion(chairBlockEntity, stack, player, level, pos)
                        ? ItemInteractionResult.SUCCESS : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            }
            // 刷子上色走 PaintBrushItem#onItemUseFirst（潜行会跳过 Block#use，不能写在这里）。
            if (stack.getItem() instanceof CushionItem && !stack.isEmpty() && storedItem.isEmpty()) {
                // 放入坐垫
                player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
                ItemStack toStore;
                if (player.getAbilities().instabuild) {
                    toStore = stack.copy();
                    toStore.setCount(1);
                } else {
                    toStore = stack.split(1);
                }
                chairBlockEntity.setStack(toStore);
                if (toStore.is(CozyHomeItems.HAY_CUSHION.get())) {
                    level.playSound(player, pos, SoundEvents.GRASS_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
                } else {
                    level.playSound(player, pos, SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
                }
                chairBlockEntity.setChanged();
                level.sendBlockUpdated(pos, state, state, Block.UPDATE_ALL);
                level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
                return ItemInteractionResult.SUCCESS;
            } else if (!chairBlockEntity.isEmpty() && stack.is(Items.SHEARS)) {
                // 用剪刀取出坐垫
                ItemStack storedStack = chairBlockEntity.getStack();
                ItemStack itemToGive = storedStack.copy();
                if (player.getInventory().add(itemToGive)) {
                    storedStack.shrink(1);
                    if (storedStack.isEmpty()) {
                        chairBlockEntity.setStack(ItemStack.EMPTY);
                    }
                    level.playSound(player, pos, SoundEvents.SHEEP_SHEAR, SoundSource.BLOCKS, 1.0F, 1.0F);
                    chairBlockEntity.setChanged();
                    level.sendBlockUpdated(pos, state, state, Block.UPDATE_ALL);
                    level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
                    return ItemInteractionResult.SUCCESS;
                }
            } else if (player.isShiftKeyDown()) {
                TuckableBlock.toggleTuck(state, level, pos, player);
                return ItemInteractionResult.SUCCESS;
            } else if (state.getValue(TUCKED)) {
                TuckableBlock.toggleTuck(state, level, pos, player);
                return ItemInteractionResult.SUCCESS;
            } else {
                return SeatBlock.sitDown(state, level, pos, player);
            }
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    public void appendHoverText(ItemStack stack, net.minecraft.world.item.Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(CommonComponents.EMPTY);
        tooltip.add(Component.translatable("tooltip.cozyhome.interact_with_hand_while_sneaking").withStyle(ChatFormatting.GRAY));
        tooltip.add(ModScreenTexts.entry().append(Component.translatable("tooltip.cozyhome.can_tuck_into_certain_blocks")));
        tooltip.add(Component.translatable("tooltip.cozyhome.interact_with_cushion").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.cozyhome.interact_with_dye").withStyle(ChatFormatting.GRAY));
        tooltip.add(ModScreenTexts.entry().append(Component.translatable("tooltip.cozyhome.sets_block_color")));
    }

    // 破坏方块时掉落其中的坐垫
    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.is(newState.getBlock())) {
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof ChairBlockEntity chair && !chair.getStack().isEmpty()) {
                Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), chair.getStack());
            }
            super.onRemove(state, level, pos, newState, moved);
        }
    }

    @Override
    public float getSeatHeight(BlockState state) {
        return 0.65f;
    }

    @Override
    public float getSeatRotation(BlockState state, Level level, BlockPos pos) {
        return ModProperties.setSeatRotationFromRotation(state);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        int rot = state.getValue(ROTATION);
        int newRot = switch (rotation) {
            case CLOCKWISE_90 -> (rot + 4) & 15;
            case CLOCKWISE_180 -> (rot + 8) & 15;
            case COUNTERCLOCKWISE_90 -> (rot + 12) & 15;
            default -> rot;
        };
        return state.setValue(ROTATION, newRot);
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        int rot = state.getValue(ROTATION);
        int newRot = switch (mirror) {
            case LEFT_RIGHT -> (8 - rot + 16) & 15;
            case FRONT_BACK -> (16 - rot) & 15;
            default -> rot;
        };
        return state.setValue(ROTATION, newRot);
    }

    public enum ChairType implements StringRepresentable {
        OAK("oak"),
        SPRUCE("spruce"),
        BIRCH("birch"),
        JUNGLE("jungle"),
        ACACIA("acacia"),
        DARK_OAK("dark_oak"),
        MANGROVE("mangrove"),
        CHERRY("cherry"),
        BAMBOO("bamboo"),
        CRIMSON("crimson"),
        WARPED("warped"),
        PRINCESS("princess"),
        IRON("iron"),
        GLASS("glass"),
        UNDEAD("undead"),
        OMINOUS("ominous");

        private final String id;

        ChairType(String id) {
            this.id = id;
        }

        @Override
        public String getSerializedName() {
            return this.id;
        }
    }
}
