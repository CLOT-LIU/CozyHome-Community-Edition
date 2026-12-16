package net.luckystudio.cozyhome.item.custom;

import net.luckystudio.cozyhome.block.custom.seatable.CushionHitTest;
import net.luckystudio.cozyhome.block.custom.seatable.SeatWithCushionBlockEntity;
import net.luckystudio.cozyhome.block.custom.seatable.chairs.ChairBlockEntity;
import net.luckystudio.cozyhome.block.util.interfaces.DyeableBlockEntity;
import net.luckystudio.cozyhome.util.ModColorHandler;
import net.luckystudio.cozyhome.util.ModScreenTexts;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.BrushItem;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BrushableBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BrushableBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * 画笔（方案 B：染料容器式工具，无“蘸色”步骤，刷子本身不存颜色）：
 * <ol>
 *   <li>不潜行 + 右键可染色方块，副手持染料 → 直接设为染料色（不混合），消耗 1 个染料（创造不消耗）。</li>
 *   <li>不潜行 + 右键可染色方块，副手无染料 → 洗色：每次向默认基色做一次逐通道平均（逐级变浅）。</li>
 *   <li>潜行 + 右键 → 完全放行给方块原行为（坐下 / 开关灯）。</li>
 * </ol>
 */
public class PaintBrushItem extends BrushItem {

    public PaintBrushItem(Properties properties) {
        super(properties);
    }

    /**
     * 潜行 = 原行为。1.20.1 默认潜行会跳过 Block#use()
     * （MultiPlayerGameMode L340 / ServerPlayerGameMode L348），这里允许刷子本身绕过潜行拦截。
     * Forge 要求主副手都允许绕过，因此副手染料的场景还需在 onItemUseFirst 中显式转发。
     */
    @Override
    public boolean doesSneakBypassUse(ItemStack stack, LevelReader level, BlockPos pos, Player player) {
        return true;
    }

    /**
     * 上色 / 洗色必须写在 onItemUseFirst，不能写在 Block#use()。
     * onItemUseFirst 早于潜行判定执行（客户端 L328、服务端 L342），是最稳定的落点；
     * 潜行时对可染色目标显式调用 Block#use，避免副手物品重新触发潜行跳过。
     */
    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null) {
            return InteractionResult.PASS;
        }
        Level level = context.getLevel();
        BlockEntity blockEntity = level.getBlockEntity(context.getClickedPos());
        if (!isPaintTarget(blockEntity)) {
            return InteractionResult.PASS;
        }
        BlockHitResult hitResult = new BlockHitResult(context.getClickLocation(), context.getClickedFace(),
                context.getClickedPos(), context.isInside());
        if (player.isShiftKeyDown()) {
            // 1.21 起 Block#use 拆成 useItemOn/useWithoutItem（均为 protected），
            // 这里放行即可由原版流程执行方块自身交互。
            return InteractionResult.PASS;
        }
        InteractionHand otherHand = context.getHand() == InteractionHand.MAIN_HAND
                ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        ItemStack otherHandStack = player.getItemInHand(otherHand);
        if (level.isClientSide) {
            // 客户端只做交互预测：保证本地不会同时触发坐下/开关灯。
            // 没有实际效果时放行，交给方块原行为。
            return otherHandStack.getItem() instanceof DyeItem || canWash(blockEntity)
                    ? InteractionResult.SUCCESS : InteractionResult.PASS;
        }
        if (otherHandStack.getItem() instanceof DyeItem dye) {
            int argb = 0xFF000000 | ModColorHandler.getEntityColor(dye.getDyeColor());
            if (paint(blockEntity, argb, player, level, context.getClickedPos(), hitResult)
                    && !player.getAbilities().instabuild) {
                otherHandStack.shrink(1);
            }
            return InteractionResult.SUCCESS;
        }
        return wash(blockEntity, player, level, context.getClickedPos(), hitResult)
                ? InteractionResult.SUCCESS : InteractionResult.PASS;
    }

    /** 命中靠枕时写坐垫物品 NBT；其它区域仍写家具本体颜色。 */
    private static boolean paint(BlockEntity blockEntity, int argb, Player player, Level level, BlockPos pos,
                                 BlockHitResult hit) {
        if (blockEntity instanceof ChairBlockEntity chair) {
            return ModColorHandler.paintCushion(chair, argb, player, level, pos);
        }
        if (blockEntity instanceof SeatWithCushionBlockEntity seat && CushionHitTest.targetsCushion(seat, hit)) {
            return ModColorHandler.paintCushion(seat, argb, player, level, pos);
        }
        if (blockEntity instanceof DyeableBlockEntity) {
            return ModColorHandler.paintBlock(blockEntity, argb, player, level, pos);
        }
        return false;
    }

    /** 上色与洗色复用同一个靠枕命中判定。 */
    private static boolean wash(BlockEntity blockEntity, Player player, Level level, BlockPos pos,
                                BlockHitResult hit) {
        if (blockEntity instanceof ChairBlockEntity chair) {
            return ModColorHandler.washCushion(chair, player, level, pos);
        }
        if (blockEntity instanceof SeatWithCushionBlockEntity seat && CushionHitTest.targetsCushion(seat, hit)) {
            return ModColorHandler.washCushion(seat, player, level, pos);
        }
        if (blockEntity instanceof DyeableBlockEntity) {
            return ModColorHandler.washBlock(blockEntity, player, level, pos);
        }
        return false;
    }

    private static boolean isPaintTarget(BlockEntity blockEntity) {
        return blockEntity instanceof ChairBlockEntity || blockEntity instanceof DyeableBlockEntity;
    }

    /** 空白刷子右键会产生洗色、原色或缺少坐垫提示，客户端统一预测为成功交互。 */
    private static boolean canWash(BlockEntity blockEntity) {
        return isPaintTarget(blockEntity);
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remainingUseDuration) {
        if (remainingUseDuration >= 0 && entity instanceof Player player) {
            HitResult hitResult = this.getHitResult(player);
            if (hitResult instanceof BlockHitResult blockHitResult && hitResult.getType() == HitResult.Type.BLOCK) {
                int i = this.getUseDuration(stack, entity) - remainingUseDuration + 1;
                boolean flag = i % 10 == 5;
                if (flag) {
                    BlockPos blockPos = blockHitResult.getBlockPos();
                    BlockState blockState = level.getBlockState(blockPos);
                    HumanoidArm arm = entity.getUsedItemHand() == net.minecraft.world.InteractionHand.MAIN_HAND
                            ? player.getMainArm() : player.getMainArm().getOpposite();
                    if (blockState.getRenderShape() != RenderShape.INVISIBLE) {
                        this.addDustParticles(level, blockHitResult, blockState, entity.getViewVector(0.0F), arm);
                    }

                    SoundEvent soundEvent;
                    if (blockState.getBlock() instanceof BrushableBlock brushableBlock) {
                        soundEvent = brushableBlock.getBrushSound();
                    } else {
                        soundEvent = SoundEvents.BRUSH_GENERIC;
                    }

                    level.playSound(player, blockPos, soundEvent, SoundSource.BLOCKS);
                    if (!level.isClientSide() && level.getBlockEntity(blockPos) instanceof BrushableBlockEntity brushableBlockEntity) {
                        boolean brushed = brushableBlockEntity.brush(level.getGameTime(), player, blockHitResult.getDirection());
                        if (brushed) {
                            EquipmentSlot slot = stack.equals(player.getItemBySlot(EquipmentSlot.OFFHAND))
                                    ? EquipmentSlot.OFFHAND : EquipmentSlot.MAINHAND;
                            stack.hurtAndBreak(1, entity, slot);
                        }
                    }
                }
                return;
            }
            entity.stopUsingItem();
        } else {
            entity.stopUsingItem();
        }
    }

    private HitResult getHitResult(Player user) {
        return ProjectileUtil.getHitResultOnViewVector(user,
                entity -> !entity.isSpectator() && entity.isPickable(), user.blockInteractionRange());
    }

    private void addDustParticles(Level level, BlockHitResult hitResult, BlockState state, Vec3 userRotation, HumanoidArm arm) {
        int i = arm == HumanoidArm.RIGHT ? 1 : -1;
        int j = level.getRandom().nextInt(7, 12);
        BlockParticleOption particle = new BlockParticleOption(ParticleTypes.BLOCK, state);
        Direction direction = hitResult.getDirection();
        DustParticlesOffset offset = DustParticlesOffset.fromSide(userRotation, direction);
        Vec3 pos = hitResult.getLocation();

        for (int k = 0; k < j; k++) {
            level.addParticle(
                    particle,
                    pos.x - (double) (direction == Direction.WEST ? 1.0E-6F : 0.0F),
                    pos.y,
                    pos.z - (double) (direction == Direction.NORTH ? 1.0E-6F : 0.0F),
                    offset.xd() * (double) i * 3.0 * level.getRandom().nextDouble(),
                    0.0,
                    offset.zd() * (double) i * 3.0 * level.getRandom().nextDouble()
            );
        }
    }

    record DustParticlesOffset(double xd, double yd, double zd) {

        public static DustParticlesOffset fromSide(Vec3 userRotation, Direction side) {
            return switch (side) {
                case DOWN, UP -> new DustParticlesOffset(userRotation.z, 0.0, -userRotation.x);
                case NORTH -> new DustParticlesOffset(1.0, 0.0, -0.1);
                case SOUTH -> new DustParticlesOffset(-1.0, 0.0, 0.1);
                case WEST -> new DustParticlesOffset(-0.1, 0.0, -1.0);
                case EAST -> new DustParticlesOffset(0.1, 0.0, 1.0);
            };
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, net.minecraft.world.item.Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(CommonComponents.EMPTY);
        tooltip.add(Component.translatable("tooltip.cozyhome.on_interacted_with_dyeable_block").withStyle(ChatFormatting.GRAY));
        tooltip.add(ModScreenTexts.entry().append(Component.translatable("tooltip.cozyhome.brush_paints_directly")));
        tooltip.add(ModScreenTexts.entry().append(Component.translatable("tooltip.cozyhome.brush_wash_hint")));
        tooltip.add(ModScreenTexts.entry().append(Component.translatable("tooltip.cozyhome.brush_sneak_hint")));
        tooltip.add(Component.translatable("tooltip.cozyhome.brush_hint").withStyle(ChatFormatting.GRAY));
    }
}
