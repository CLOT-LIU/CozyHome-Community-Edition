package net.luckystudio.cozyhome.init;

import net.luckystudio.cozyhome.CozyHomeMod;
import net.luckystudio.cozyhome.item.custom.CushionItem;
import net.luckystudio.cozyhome.item.custom.DyedBlockItem;
import net.luckystudio.cozyhome.item.custom.DyeableCushionItem;
import net.luckystudio.cozyhome.item.custom.PaintBrushItem;
import net.luckystudio.cozyhome.item.custom.RenderedBlockItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.List;

/** 物品注册（对应 Fabric ModItems + ModBlocks 的 BlockItem 注册）。 */
public final class CozyHomeItems {
    private CozyHomeItems() {}

    public static final DeferredRegister<Item> REGISTRY =
            DeferredRegister.create(ForgeRegistries.ITEMS, CozyHomeMod.MOD_ID);

    // ===== 坐垫 =====
    public static final RegistryObject<Item> CUSHION =
            REGISTRY.register("cushion", () -> new DyeableCushionItem(new Item.Properties()));
    public static final RegistryObject<Item> HAY_CUSHION =
            REGISTRY.register("hay_cushion", () -> new CushionItem(new Item.Properties()));
    public static final RegistryObject<Item> TRADER_CUSHION =
            REGISTRY.register("trader_cushion", () -> new CushionItem(new Item.Properties().rarity(Rarity.UNCOMMON)));

    // ===== 画笔 =====
    public static final RegistryObject<Item> PAINT_BRUSH =
            REGISTRY.register("paint_brush", () -> new PaintBrushItem(new Item.Properties()));

    /** 全部方块物品（客户端染色接线用）。 */
    public static final List<RegistryObject<Item>> CHAIR_ITEMS = new ArrayList<>();
    public static final List<RegistryObject<Item>> SOFA_ITEMS = new ArrayList<>();
    public static final List<RegistryObject<Item>> COUCH_ITEMS = new ArrayList<>();
    public static final List<RegistryObject<Item>> WALL_CLOCK_ITEMS = new ArrayList<>();
    public static final List<RegistryObject<Item>> BATHTUB_ITEMS = new ArrayList<>();
    public static final List<RegistryObject<Item>> LAMP_ITEMS = new ArrayList<>();

    static {
        // 椅子 ×15：BEWLR
        for (RegistryObject<Block> block : CozyHomeBlocks.CHAIRS) {
            CHAIR_ITEMS.add(renderedBlockItem(block, RenderedBlockItem::chair));
        }
        // 沙发 ×11：BEWLR + 可染色物品
        for (RegistryObject<Block> block : CozyHomeBlocks.SOFAS) {
            SOFA_ITEMS.add(renderedBlockItem(block, RenderedBlockItem::sofa));
        }
        // 长椅 ×11：可染色物品
        for (RegistryObject<Block> block : CozyHomeBlocks.COUCHES) {
            COUCH_ITEMS.add(dyedBlockItem(block));
        }
        // 挂钟 ×15：BEWLR
        for (RegistryObject<Block> block : CozyHomeBlocks.WALL_CLOCKS) {
            WALL_CLOCK_ITEMS.add(renderedBlockItem(block, RenderedBlockItem::wallClock));
        }
        // 浴缸 ×20：BEWLR
        for (RegistryObject<Block> block : CozyHomeBlocks.BATHTUBS) {
            BATHTUB_ITEMS.add(renderedBlockItem(block, RenderedBlockItem::bathtub));
        }
        // 灯 ×15：crimson/warped/ominous 为普通物品（不可染命名），其余为可染色物品
        for (RegistryObject<Block> block : CozyHomeBlocks.LAMPS) {
            String name = block.getId().getPath();
            boolean undyeableItem = name.startsWith("crimson") || name.startsWith("warped") || name.startsWith("ominous");
            LAMP_ITEMS.add(undyeableItem ? blockItem(block) : dyedBlockItem(block));
        }
        // 其余家族：普通方块物品
        CozyHomeBlocks.COUNTERS.forEach(CozyHomeItems::blockItem);
        CozyHomeBlocks.STORAGE_COUNTERS.forEach(CozyHomeItems::blockItem);
        CozyHomeBlocks.SINK_COUNTERS.forEach(CozyHomeItems::blockItem);
        CozyHomeBlocks.TABLES.forEach(CozyHomeItems::blockItem);
        CozyHomeBlocks.DESKS.forEach(CozyHomeItems::blockItem);
        CozyHomeBlocks.DRAWERS.forEach(CozyHomeItems::blockItem);
        CozyHomeBlocks.WALL_MIRRORS.forEach(CozyHomeItems::blockItem);
        CozyHomeBlocks.SINKS.forEach(CozyHomeItems::blockItem);
        CozyHomeBlocks.FOUNTAINS.forEach(CozyHomeItems::blockItem);
        CozyHomeBlocks.FOUNTAIN_SPOUTS.forEach(CozyHomeItems::blockItem);
        CozyHomeBlocks.CHIMNEYS.forEach(CozyHomeItems::blockItem);
        CozyHomeBlocks.LARGE_STUMPS.forEach(CozyHomeItems::blockItem);
        CozyHomeBlocks.GRANDFATHER_CLOCKS.forEach(CozyHomeItems::blockItem);
        blockItem(CozyHomeBlocks.TELESCOPE);
        blockItem(CozyHomeBlocks.SPRUCE_CHANDELIER);
        blockItem(CozyHomeBlocks.DYE_VAT);
        blockItem(CozyHomeBlocks.MANGROVE_LANTERN);
    }

    /** 给方块注册同名 BlockItem，方块与物品共用注册名。 */
    public static RegistryObject<Item> blockItem(RegistryObject<? extends Block> block) {
        return REGISTRY.register(block.getId().getPath(),
                () -> new BlockItem(block.get(), new Item.Properties()));
    }

    /** 给方块注册可染色 BlockItem（名称带颜色前缀）。 */
    public static RegistryObject<Item> dyedBlockItem(RegistryObject<? extends Block> block) {
        return REGISTRY.register(block.getId().getPath(),
                () -> new DyedBlockItem(block.get(), new Item.Properties()));
    }

    /** 给方块注册带自定义物品渲染器（BEWLR）的 BlockItem。 */
    public static RegistryObject<Item> renderedBlockItem(RegistryObject<? extends Block> block,
                                                         java.util.function.Function<Block, Item> factory) {
        return REGISTRY.register(block.getId().getPath(), () -> factory.apply(block.get()));
    }
}
