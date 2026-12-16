package net.luckystudio.cozyhome.block.custom.seatable.sofas;
import net.minecraft.world.level.block.BaseEntityBlock;
import com.mojang.serialization.MapCodec;

import net.luckystudio.cozyhome.block.custom.AbstractSeatBlock;
import net.luckystudio.cozyhome.block.custom.seatable.CushionHitTest;
import net.luckystudio.cozyhome.block.custom.seatable.SeatWithCushionBlockEntity;
import net.luckystudio.cozyhome.block.util.ModProperties;
import net.luckystudio.cozyhome.block.util.interfaces.SeatBlock;
import net.luckystudio.cozyhome.config.CozyHomeConfig;
import net.luckystudio.cozyhome.init.CozyHomeItems;
import net.luckystudio.cozyhome.item.custom.CushionItem;
import net.luckystudio.cozyhome.util.ModColorHandler;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class SofaBlock extends AbstractSeatBlock {

    public static final IntegerProperty ROTATION = BlockStateProperties.ROTATION_16;

    private static final VoxelShape BASE_SHAPE = Block.box(0, 2, 0, 16, 8, 16);

    private final SofaType type;
    /** 1.21 起方块必须提供 codec；本方块不参与数据驱动序列化。 */
    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return MapCodec.unit(this);
    }

    public SofaBlock(SofaType type, Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(ROTATION, 0));
        this.type = type;
    }

    public SofaType getSofaType() {
        return this.type;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SofaBlockEntity(pos, state);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(ROTATION);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (level.getBlockEntity(pos) instanceof SeatWithCushionBlockEntity seat && !seat.isEmpty()) {
            return Shapes.or(BASE_SHAPE, CushionHitTest.getCushionShape(state));
        }
        return BASE_SHAPE;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return BASE_SHAPE;
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        Player player = ctx.getPlayer();
        int rotationOffset = player != null && player.isShiftKeyDown() ? 180 : 0;
        BlockState state = super.getStateForPlacement(ctx);
        return state == null ? null : state.setValue(ROTATION, rotationFromYaw(ctx.getRotation() + rotationOffset));
    }

    /** 对齐 Fabric 的 RotationPropertyHelper.fromYaw：Math.round(yaw * 16 / 360)，不做 180 偏移。 */
    private static int rotationFromYaw(float yaw) {
        return Mth.floor(yaw * 16.0F / 360.0F + 0.5F) & 15;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) return ItemInteractionResult.SUCCESS;
        if (level.getBlockEntity(pos) instanceof SeatWithCushionBlockEntity sofaBlockEntity) {
            // 染料染色（颜色存方块实体 NBT，对应 Fabric 的 DYED_COLOR 组件）。是否允许直染由通用配置决定。
            if (stack.getItem() instanceof DyeItem && CozyHomeConfig.allowDirectDye(player)) {
                boolean dyed = CushionHitTest.targetsCushion(sofaBlockEntity, hit)
                        ? ModColorHandler.dyeCushion(sofaBlockEntity, stack, player, level, pos)
                        : ModColorHandler.tryDye(sofaBlockEntity, stack, player, level, pos, state);
                return dyed ? ItemInteractionResult.SUCCESS : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            }
            // 刷子上色走 PaintBrushItem#onItemUseFirst（潜行会跳过 Block#use，不能写在这里）。
            ItemStack storedItem = sofaBlockEntity.getStack();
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
                sofaBlockEntity.setStack(toStore);
                if (toStore.is(CozyHomeItems.HAY_CUSHION.get())) {
                    level.playSound(player, pos, SoundEvents.GRASS_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
                } else {
                    level.playSound(player, pos, SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
                }
                sofaBlockEntity.setChanged();
                level.sendBlockUpdated(pos, state, state, Block.UPDATE_ALL);
                level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
                return ItemInteractionResult.SUCCESS;
            } else if (!sofaBlockEntity.isEmpty() && stack.is(Items.SHEARS)) {
                // 用剪刀取出坐垫
                ItemStack storedStack = sofaBlockEntity.getStack();
                ItemStack itemToGive = storedStack.copy();
                if (player.getInventory().add(itemToGive)) {
                    storedStack.shrink(1);
                    if (storedStack.isEmpty()) {
                        sofaBlockEntity.setStack(ItemStack.EMPTY);
                    }
                    level.playSound(player, pos, SoundEvents.SHEEP_SHEAR, SoundSource.BLOCKS, 1.0F, 1.0F);
                    sofaBlockEntity.setChanged();
                    level.sendBlockUpdated(pos, state, state, Block.UPDATE_ALL);
                    level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
                    return ItemInteractionResult.SUCCESS;
                }
            } else {
                return SeatBlock.sitDown(state, level, pos, player);
            }
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    // 破坏方块时掉落其中的坐垫（对应 Fabric ItemScatterer.onStateReplaced）
    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.is(newState.getBlock())) {
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof SeatWithCushionBlockEntity seat && !seat.getStack().isEmpty()) {
                Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), seat.getStack());
            }
            super.onRemove(state, level, pos, newState, moved);
        }
    }

    // 掉落伤害减半 + 弹跳（对应 Fabric onLandedUpon/onEntityLand）
    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, float fallDistance) {
        super.fallOn(level, state, pos, entity, fallDistance * 0.5F);
    }

    @Override
    public void updateEntityAfterFallOn(BlockGetter level, Entity entity) {
        if (entity.isSuppressingBounce()) {
            super.updateEntityAfterFallOn(level, entity);
        } else {
            this.bounceEntity(entity);
        }
    }

    private void bounceEntity(Entity entity) {
        Vec3 vec3 = entity.getDeltaMovement();
        if (vec3.y < 0.0) {
            double d = entity instanceof LivingEntity ? 1.0 : 0.8;
            entity.setDeltaMovement(vec3.x, -vec3.y * 0.66F * d, vec3.z);
        }
    }

    @Override
    public float getSeatRotation(BlockState state, Level level, BlockPos pos) {
        return ModProperties.setSeatRotationFromRotation(state);
    }

    @Override
    public void appendHoverText(ItemStack stack, net.minecraft.world.item.Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.cozyhome.dyeable").withStyle(ChatFormatting.GRAY));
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

    public enum SofaType implements StringRepresentable {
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

        SofaType(String id) {
            this.id = id;
        }

        @Override
        public String getSerializedName() {
            return this.id;
        }
    }
}
