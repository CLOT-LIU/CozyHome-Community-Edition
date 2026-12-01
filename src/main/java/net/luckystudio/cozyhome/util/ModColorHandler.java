package net.luckystudio.cozyhome.util;

import net.luckystudio.cozyhome.block.custom.seatable.SeatWithCushionBlockEntity;
import net.luckystudio.cozyhome.block.util.interfaces.DyeableBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

public class ModColorHandler {

    /** 未染色坐垫的默认颜色（与 Fabric 版 -393218 / 0xFFF9FFFE 对齐）。 */
    public static final int DEFAULT_CUSHION_RGB = 0xF9FFFE;

    /** 与 Fabric 一致的染色基色（ARGB，alpha 254，与 1.21.1 默认值 -17170434 完全一致）。 */
    public static final int DEFAULT_BLOCK_COLOR = -17170434;

    /**
     * 1.21.1 DyeColor#getEntityColor() 的 16 色 RGB 值。
     * 1.20.1 没有该方法，而 getTextColor() 是偏暗的文字色，直接使用会导致反复叠加后越来越黑，
     * 因此这里按 DyeColor 枚举序号抄录 1.21.1 的 entityColor，保证与 Fabric 观感一致。
     */
    private static final int[] DYE_ENTITY_COLORS = {
            0xF9FFFE, // WHITE
            0xF9801D, // ORANGE
            0xC74EBD, // MAGENTA
            0x3AB3DA, // LIGHT_BLUE
            0xFED83D, // YELLOW
            0x80C71F, // LIME
            0xF38BAA, // PINK
            0x474F52, // GRAY
            0x9D9D97, // LIGHT_GRAY
            0x169C9C, // CYAN
            0x8932B8, // PURPLE
            0x3C44AA, // BLUE
            0x835432, // BROWN
            0x5E7C16, // GREEN
            0xB02E26, // RED
            0x1D1D21  // BLACK
    };

    /** 对应 1.21.1 DyeColor#getEntityColor()：返回 0xRRGGBB 染料本色。 */
    public static int getEntityColor(DyeColor dyeColor) {
        return DYE_ENTITY_COLORS[dyeColor.ordinal() & 15];
    }

    /** ARGB（含全透明通道）→ 颜色名翻译键。 */
    public static final Map<Integer, String> COLOR_MAP = new HashMap<>();

    /** 把颜色写进物品的 item tag "display"."color"（RGB，1.20.1 无 DATA_COMPONENT）。 */
    public static void setStackColor(ItemStack stack, int argb) {
        stack.getOrCreateTagElement("display").putInt("color", argb & 0xFFFFFF);
    }

    static {
        COLOR_MAP.put(-393218, "cozyhome.color.white");
        COLOR_MAP.put(-6447721, "cozyhome.color.gray");
        COLOR_MAP.put(-14869215, "cozyhome.color.black");
        COLOR_MAP.put(-8170446, "cozyhome.color.brown");
        COLOR_MAP.put(-5231066, "cozyhome.color.red");
        COLOR_MAP.put(-425955, "cozyhome.color.orange");
        COLOR_MAP.put(-75715, "cozyhome.color.yellow");
        COLOR_MAP.put(-8337633, "cozyhome.color.lime");
        COLOR_MAP.put(-10585066, "cozyhome.color.green");
        COLOR_MAP.put(-15295332, "cozyhome.color.cyan");
        COLOR_MAP.put(-12930086, "cozyhome.color.light_blue");
        COLOR_MAP.put(-12827478, "cozyhome.color.blue");
        COLOR_MAP.put(-7785800, "cozyhome.color.purple");
        COLOR_MAP.put(-3715395, "cozyhome.color.magenta");
        COLOR_MAP.put(-816214, "cozyhome.color.pink");
    }

    public static Component getColorName(int argb) {
        return Component.translatable(COLOR_MAP.getOrDefault(argb, "cozyhome.custom_colored"));
    }

    /** 1.20.1 染色存储：item tag "display"."color"（RGB）。 */
    public static int getStackColor(ItemStack stack) {
        CompoundTag display = stack.getTagElement("display");
        return display != null && display.contains("color", Tag.TAG_ANY_NUMERIC)
                ? display.getInt("color")
                : DEFAULT_CUSHION_RGB;
    }

    public static int getStackColorArgb(ItemStack stack) {
        return 0xFF000000 | getStackColor(stack);
    }

    /** 坐垫物品 NBT 里是否已写入 display.color（用于区分“未染色”与“染成默认色”）。 */
    public static boolean hasStackColor(ItemStack stack) {
        CompoundTag display = stack.getTagElement("display");
        return display != null && display.contains("color", Tag.TAG_ANY_NUMERIC);
    }

    /** 清空坐垫物品的 display.color（连同空的 display 标签一起移除），让坐垫回到未染色默认色。 */
    public static void clearStackColor(ItemStack stack) {
        CompoundTag display = stack.getTagElement("display");
        if (display == null) return;
        display.remove("color");
        if (display.isEmpty()) {
            stack.removeTagKey("display");
        }
    }

    /** 从方块实体读取染色（优先 DyeableBlockEntity 接口，兼容 NBT "Color" 整型）。返回 ARGB。 */
    public static int getBlockColor(@Nullable BlockEntity entity, int defaultColor) {
        if (entity instanceof DyeableBlockEntity dyeable && dyeable.getDyeColor() >= 0) {
            return 0xFF000000 | dyeable.getDyeColor();
        }
        if (entity == null) return defaultColor;
        CompoundTag tag = entity.saveWithFullMetadata();
        return tag.contains("Color", Tag.TAG_ANY_NUMERIC) ? 0xFF000000 | tag.getInt("Color") : defaultColor;
    }

    /** 对应 1.21 ColorHelper.Argb.averageArgb：逐通道取平均。 */
    public static int averageArgb(int a, int b) {
        return (((a >>> 24) + (b >>> 24)) / 2 << 24)
                | ((((a >> 16) & 0xFF) + ((b >> 16) & 0xFF)) / 2 << 16)
                | ((((a >> 8) & 0xFF) + ((b >> 8) & 0xFF)) / 2 << 8)
                | (((a & 0xFF) + (b & 0xFF)) / 2);
    }

    /** 上色每次移动 60%：剩余差值最多 255 → 102 → 40 → 16 → 6，第四次精确到位。 */
    private static final int DYE_MIX_NUMERATOR = 3;
    private static final int DYE_MIX_DENOMINATOR = 5;
    private static final int DYE_COLOR_THRESHOLD = 8;

    /** 染料直染与刷子上色共用：按 3/5 混合一次，足够接近时精确写为目标色。 */
    public static int mixDyeColor(int currentColor, int targetColor) {
        return mixColor(currentColor, targetColor,
                DYE_MIX_NUMERATOR, DYE_MIX_DENOMINATOR, DYE_COLOR_THRESHOLD);
    }

    /** 洗色每次移动 50%：剩余最多 255 → 127 → 63 → 31 → 15 → 7，前四次变浅、第五次清空。 */
    private static final int WASH_MIX_NUMERATOR = 1;
    private static final int WASH_MIX_DENOMINATOR = 2;
    private static final int WASH_COLOR_THRESHOLD = 8;

    private static int mixWashColor(int currentColor) {
        return mixColor(currentColor, DEFAULT_BLOCK_COLOR,
                WASH_MIX_NUMERATOR, WASH_MIX_DENOMINATOR, WASH_COLOR_THRESHOLD);
    }

    /** 按指定系数逐通道混合；变化量绝对值向上取整，保证未到位时每次都有变化。 */
    private static int mixColor(int currentColor, int targetColor,
                                int numerator, int denominator, int threshold) {
        int mixedColor = (mixChannel(currentColor >>> 24, targetColor >>> 24, numerator, denominator) << 24)
                | (mixChannel((currentColor >> 16) & 0xFF, (targetColor >> 16) & 0xFF, numerator, denominator) << 16)
                | (mixChannel((currentColor >> 8) & 0xFF, (targetColor >> 8) & 0xFF, numerator, denominator) << 8)
                | mixChannel(currentColor & 0xFF, targetColor & 0xFF, numerator, denominator);
        return withinThreshold(mixedColor, targetColor, threshold) ? targetColor : mixedColor;
    }

    private static int mixChannel(int current, int target, int numerator, int denominator) {
        int delta = (target - current) * numerator;
        int step = delta >= 0
                ? (delta + denominator - 1) / denominator
                : -((-delta + denominator - 1) / denominator);
        return current + step;
    }

    /** 客户端放置时用同一份物品 NBT 预填 BE，让首次区块网格烘焙直接读到目标色。 */
    public static void prefillClientBlockEntity(Level level, BlockPos pos, BlockState state, ItemStack stack) {
        if (!level.isClientSide) return;
        CompoundTag tag = BlockItem.getBlockEntityData(stack);
        if (tag == null || !tag.contains("Color", Tag.TAG_INT)) return;
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (!(blockEntity instanceof DyeableBlockEntity)) return;
        blockEntity.load(tag);
        level.sendBlockUpdated(pos, state, state, Block.UPDATE_CLIENTS);
    }

    /**
     * 立即把方块实体数据推给附近客户端。
     * 1.20.1 的 BlockEntity#setChanged 只标记存档脏、sendBlockUpdated 只发方块状态，
     * 两者都不会立刻发送 ClientboundBlockEntityDataPacket，导致客户端 BE（以及 tint/BER 取色）
     * 要等到下一次区块重发才更新（表现为"旁边放个方块才刷新"）。这里显式广播一次。
     */
    public static void syncBlockEntity(Level level, BlockPos pos, BlockEntity blockEntity) {
        if (!(level instanceof ServerLevel serverLevel)) return;
        Packet<ClientGamePacketListener> packet = blockEntity.getUpdatePacket();
        if (packet == null) return;
        Vec3 center = Vec3.atCenterOf(pos);
        double range = 64.0 * 64.0;
        for (ServerPlayer player : serverLevel.players()) {
            if (player.distanceToSqr(center) <= range) {
                player.connection.send(packet);
            }
        }
    }

    /**
     * 对应 Fabric 沙发/长椅/灯的染料交互：按 3/5 混合并在收敛时定色，同色时发提示。
     * 返回 true 表示本次交互已消费。需在服务端调用。
     */
    public static boolean tryDye(BlockEntity blockEntity,
                                 ItemStack stack,
                                 net.minecraft.world.entity.player.Player player,
                                 Level level,
                                 BlockPos pos,
                                 BlockState state) {
        if (!(stack.getItem() instanceof net.minecraft.world.item.DyeItem dye)) return false;
        final int itemColor = 0xFF000000 | getEntityColor(dye.getDyeColor());
        final int blockColor = getBlockColor(blockEntity, DEFAULT_BLOCK_COLOR);
        if ((blockColor & 0xFFFFFF) == (itemColor & 0xFFFFFF)) {
            player.displayClientMessage(Component.translatable("message.cozyhome.same_color"), true);
            return true;
        }
        final int newColor = mixDyeColor(blockColor, itemColor);
        if (blockEntity instanceof DyeableBlockEntity dyeable) {
            dyeable.setDyeColor(newColor & 0xFFFFFF);
        }
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        blockEntity.setChanged();
        // 方块状态更新：让客户端的模型 tint / BER 重建（Couch/Lamp 走 BlockColor tint）。
        level.sendBlockUpdated(pos, state, state, net.minecraft.world.level.block.Block.UPDATE_ALL);
        // 方块实体数据立即下发：保证客户端当帧就能读到新颜色。
        syncBlockEntity(level, pos, blockEntity);
        level.playSound(null, pos, SoundEvents.DYE_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
        if ((newColor & 0xFFFFFF) == (itemColor & 0xFFFFFF)) {
            player.displayClientMessage(Component.translatable("message.cozyhome.target_color_reached"), true);
        }
        return true;
    }

    /**
     * 椅子专用染料入口：椅子渲染只读坐垫物品的 display.color（ChairBlockEntityRenderer），
     * BE 的 "Color" 对椅子不可见，因此把混合色写进坐垫物品 NBT。
     * 没有坐垫时不写 BE、不消耗染料，只提示需要先放坐垫（避免制造不可见的第二个颜色来源）。
     */
    public static boolean dyeCushion(SeatWithCushionBlockEntity blockEntity,
                                     ItemStack stack,
                                     net.minecraft.world.entity.player.Player player,
                                     Level level,
                                     BlockPos pos) {
        if (!(stack.getItem() instanceof net.minecraft.world.item.DyeItem dye)) return false;
        ItemStack cushion = blockEntity.getStack();
        if (cushion.isEmpty()) {
            player.displayClientMessage(Component.translatable("message.cozyhome.needs_cushion"), true);
            return true;
        }
        final int itemColor = 0xFF000000 | getEntityColor(dye.getDyeColor());
        final int current = getStackColorArgb(cushion);
        if ((current & 0xFFFFFF) == (itemColor & 0xFFFFFF)) {
            player.displayClientMessage(Component.translatable("message.cozyhome.same_color"), true);
            return true;
        }
        final int newColor = mixDyeColor(current, itemColor);
        setStackColor(cushion, newColor);
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        markDirtyAndSync(level, pos, blockEntity);
        level.playSound(null, pos, SoundEvents.DYE_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
        if ((newColor & 0xFFFFFF) == (itemColor & 0xFFFFFF)) {
            player.displayClientMessage(Component.translatable("message.cozyhome.target_color_reached"), true);
        }
        return true;
    }

    /**
     * 刷子刷椅子：与染料直染共用逐次平均及收敛定色逻辑。
     * 返回 true 仅表示颜色已写入（此时才由调用方扣染料）；无坐垫/同色只提示、返回 false。
     */
    public static boolean paintCushion(SeatWithCushionBlockEntity blockEntity,
                                       int argb,
                                       net.minecraft.world.entity.player.Player player,
                                       Level level,
                                       BlockPos pos) {
        ItemStack cushion = blockEntity.getStack();
        if (cushion.isEmpty()) {
            player.displayClientMessage(Component.translatable("message.cozyhome.needs_cushion"), true);
            return false;
        }
        final int current = getStackColorArgb(cushion);
        if ((current & 0xFFFFFF) == (argb & 0xFFFFFF)) {
            player.displayClientMessage(Component.translatable("message.cozyhome.same_color"), true);
            return false;
        }
        final int newColor = mixDyeColor(current, argb);
        setStackColor(cushion, newColor);
        markDirtyAndSync(level, pos, blockEntity);
        level.playSound(null, pos, SoundEvents.DYE_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
        spawnPaintParticles(level, pos, argb);
        if ((newColor & 0xFFFFFF) == (argb & 0xFFFFFF)) {
            player.displayClientMessage(Component.translatable("message.cozyhome.target_color_reached"), true);
        }
        return true;
    }

    /**
     * 刷子刷沙发/长椅/灯：与染料直染共用逐次平均及收敛定色逻辑。
     * 返回 true 仅表示颜色已写入（此时才由调用方扣染料）；同色只提示、返回 false。
     */
    public static boolean paintBlock(BlockEntity blockEntity,
                                     int argb,
                                     net.minecraft.world.entity.player.Player player,
                                     Level level,
                                     BlockPos pos) {
        final int current = getBlockColor(blockEntity, DEFAULT_BLOCK_COLOR);
        if ((current & 0xFFFFFF) == (argb & 0xFFFFFF)) {
            player.displayClientMessage(Component.translatable("message.cozyhome.same_color"), true);
            return false;
        }
        final int newColor = mixDyeColor(current, argb);
        if (blockEntity instanceof DyeableBlockEntity dyeable) {
            dyeable.setDyeColor(newColor & 0xFFFFFF);
        }
        markDirtyAndSync(level, pos, blockEntity);
        level.playSound(null, pos, SoundEvents.DYE_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
        spawnPaintParticles(level, pos, argb);
        if ((newColor & 0xFFFFFF) == (argb & 0xFFFFFF)) {
            player.displayClientMessage(Component.translatable("message.cozyhome.target_color_reached"), true);
        }
        return true;
    }

    /** 两个 ARGB 的 RGB 三通道差值是否都 <= 指定阈值（忽略 alpha）。 */
    private static boolean withinThreshold(int a, int b, int threshold) {
        return Math.abs(((a >> 16) & 0xFF) - ((b >> 16) & 0xFF)) <= threshold
                && Math.abs(((a >> 8) & 0xFF) - ((b >> 8) & 0xFF)) <= threshold
                && Math.abs((a & 0xFF) - (b & 0xFF)) <= threshold;
    }

    /** 洗色仍使用独立的 WASH_COLOR_THRESHOLD，不受上色阈值影响。 */
    public static boolean nearlyEqual(int a, int b) {
        return withinThreshold(a, b, WASH_COLOR_THRESHOLD);
    }

    /**
     * 刷子洗色（沙发/长椅/灯）：每点一次向默认基色按 1/2 混合（逐级变浅）。
     * 与基色每通道差值 <= 8 时直接清空染色字段（NO_COLOR → save 不再写 "Color"），
     * 并提示一次“已恢复原色”，之后不再变化。
     * 返回 true 表示本次交互有实际效果；未染色仅提示，不做无意义写入。
     */
    public static boolean washBlock(BlockEntity blockEntity,
                                    net.minecraft.world.entity.player.Player player,
                                    Level level,
                                    BlockPos pos) {
        if (!(blockEntity instanceof DyeableBlockEntity dyeable)) {
            return false;
        }
        if (dyeable.getDyeColor() < 0) {
            player.displayClientMessage(Component.translatable("message.cozyhome.same_color"), true);
            return false;
        }
        final int current = 0xFF000000 | dyeable.getDyeColor();
        final int next = mixWashColor(current);
        if (nearlyEqual(current, DEFAULT_BLOCK_COLOR) || nearlyEqual(next, DEFAULT_BLOCK_COLOR)) {
            dyeable.setDyeColor(DyeableBlockEntity.NO_COLOR);
            markDirtyAndSync(level, pos, blockEntity);
            playWashEffects(level, pos);
            player.displayClientMessage(Component.translatable("message.cozyhome.color_restored"), true);
            return true;
        }
        dyeable.setDyeColor(next & 0xFFFFFF);
        markDirtyAndSync(level, pos, blockEntity);
        playWashEffects(level, pos);
        return true;
    }

    /**
     * 刷子洗色（椅子）：洗的是坐垫物品的 display.color，同样按 1/2 逐次向默认基色混合。
     * 收敛时清空 display.color（坐垫回到未染色默认色）。无坐垫只提示、无消耗。
     */
    public static boolean washCushion(SeatWithCushionBlockEntity blockEntity,
                                      net.minecraft.world.entity.player.Player player,
                                      Level level,
                                      BlockPos pos) {
        ItemStack cushion = blockEntity.getStack();
        if (cushion.isEmpty()) {
            player.displayClientMessage(Component.translatable("message.cozyhome.needs_cushion"), true);
            return true;
        }
        if (!hasStackColor(cushion)) {
            player.displayClientMessage(Component.translatable("message.cozyhome.same_color"), true);
            return false;
        }
        final int current = getStackColorArgb(cushion);
        final int next = mixWashColor(current);
        if (nearlyEqual(current, DEFAULT_BLOCK_COLOR) || nearlyEqual(next, DEFAULT_BLOCK_COLOR)) {
            clearStackColor(cushion);
            markDirtyAndSync(level, pos, blockEntity);
            playWashEffects(level, pos);
            player.displayClientMessage(Component.translatable("message.cozyhome.color_restored"), true);
            return true;
        }
        setStackColor(cushion, next);
        markDirtyAndSync(level, pos, blockEntity);
        playWashEffects(level, pos);
        return true;
    }

    /**
     * 上色成功的粒子：1.20.1 的 ParticleTypes.ENTITY_EFFECT 是 SimpleParticleType、不携带颜色，
     * 因此用同样带颜色的 DUST（红石粉）粒子替代表现染料色。只在服务端成功分支调用。
     */
    public static void spawnPaintParticles(Level level, BlockPos pos, int argb) {
        if (!(level instanceof ServerLevel serverLevel)) return;
        Vec3 center = Vec3.atCenterOf(pos);
        DustParticleOptions particle = new DustParticleOptions(
                Vec3.fromRGB24(argb & 0xFFFFFF).toVector3f(), 1.0F);
        serverLevel.sendParticles(particle, center.x, center.y, center.z, 8, 0.35, 0.35, 0.35, 0.0);
    }

    /** 洗色效果：清洁向的音效（水桶倒空）+ 少量白云粒子，不使用染料音效。 */
    private static void playWashEffects(Level level, BlockPos pos) {
        level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0F, 1.2F);
        if (!(level instanceof ServerLevel serverLevel)) return;
        Vec3 center = Vec3.atCenterOf(pos);
        serverLevel.sendParticles(ParticleTypes.CLOUD, center.x, center.y + 0.2, center.z,
                8, 0.3, 0.3, 0.3, 0.02);
    }

    /** 染色后的统一刷新链路：存档脏标记 + 方块状态更新 + BE 数据包广播。 */
    private static void markDirtyAndSync(Level level, BlockPos pos, BlockEntity blockEntity) {
        blockEntity.setChanged();
        level.sendBlockUpdated(pos, blockEntity.getBlockState(), blockEntity.getBlockState(),
                net.minecraft.world.level.block.Block.UPDATE_ALL);
        syncBlockEntity(level, pos, blockEntity);
    }
}
