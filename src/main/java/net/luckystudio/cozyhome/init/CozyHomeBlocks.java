package net.luckystudio.cozyhome.init;
import net.minecraft.core.registries.Registries;

import net.luckystudio.cozyhome.CozyHomeMod;
import net.luckystudio.cozyhome.block.custom.FallingLiquidBlock;
import net.luckystudio.cozyhome.block.custom.chandelier.ChandelierBlock;
import net.luckystudio.cozyhome.block.custom.chimneys.ChimneyBlock;
import net.luckystudio.cozyhome.block.custom.clocks.grandfather_clock.GrandfatherClockBlock;
import net.luckystudio.cozyhome.block.custom.clocks.wall_clock.WallClockBlock;
import net.luckystudio.cozyhome.block.custom.counters.CounterBlock;
import net.luckystudio.cozyhome.block.custom.counters.StorageCounterBlock;
import net.luckystudio.cozyhome.block.custom.drawers.DeskBlock;
import net.luckystudio.cozyhome.block.custom.drawers.DrawerBlock;
import net.luckystudio.cozyhome.block.custom.dye_vat.DyeVatBlock;
import net.luckystudio.cozyhome.block.custom.fountains.FountainBlock;
import net.luckystudio.cozyhome.block.custom.fountains.FountainSpoutBlock;
import net.luckystudio.cozyhome.block.custom.horizontal_connecting_blocks.LargeStumpBlock;
import net.luckystudio.cozyhome.block.custom.horizontal_connecting_blocks.ShelfTableBlock;
import net.luckystudio.cozyhome.block.custom.horizontal_connecting_blocks.TableBlock;
import net.luckystudio.cozyhome.block.custom.lantern.LanternBlock;
import net.luckystudio.cozyhome.block.custom.lamps.GenericLampBlock;
import net.luckystudio.cozyhome.block.custom.lamps.VariantLampBlock;
import net.luckystudio.cozyhome.block.custom.seatable.chairs.ChairBlock;
import net.luckystudio.cozyhome.block.custom.seatable.couches.CouchBlock;
import net.luckystudio.cozyhome.block.custom.seatable.sofas.SofaBlock;
import net.luckystudio.cozyhome.block.custom.telescope.TelescopeBlock;
import net.luckystudio.cozyhome.block.custom.wall_mirrors.WallMirrorBlock;
import net.luckystudio.cozyhome.block.custom.water_holding_blocks.bathtub.BathTubBlock;
import net.luckystudio.cozyhome.block.custom.water_holding_blocks.sink.SinkBlock;
import net.luckystudio.cozyhome.block.custom.water_holding_blocks.sink.SinkCounterBlock;
import net.luckystudio.cozyhome.block.util.ModBlockUtilities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 方块注册（对应 Fabric ModBlocks）。
 * 变体以循环 + 工厂方法铺满：11 木材、20 石料、4 特殊材质（iron/glass/undead/ominous）。
 */
public final class CozyHomeBlocks {
    private CozyHomeBlocks() {}

    public static final DeferredRegister<Block> REGISTRY =
            DeferredRegister.create(Registries.BLOCK, CozyHomeMod.MOD_ID);

    // ===== 变体表（索引对齐）=====
    /** 11 种木材（不含特殊材质）。 */
    public static final String[] WOOD_NAMES = {
            "oak", "spruce", "birch", "jungle", "acacia", "dark_oak",
            "mangrove", "cherry", "bamboo", "crimson", "warped"};
    private static final Block[] WOOD_PLANKS = {
            Blocks.OAK_PLANKS, Blocks.SPRUCE_PLANKS, Blocks.BIRCH_PLANKS, Blocks.JUNGLE_PLANKS,
            Blocks.ACACIA_PLANKS, Blocks.DARK_OAK_PLANKS, Blocks.MANGROVE_PLANKS, Blocks.CHERRY_PLANKS,
            Blocks.BAMBOO_PLANKS, Blocks.CRIMSON_PLANKS, Blocks.WARPED_PLANKS};
    private static final SoundType[] WOOD_SOUNDS = {
            SoundType.WOOD, SoundType.WOOD, SoundType.WOOD, SoundType.WOOD, SoundType.WOOD, SoundType.WOOD,
            SoundType.WOOD, SoundType.CHERRY_WOOD, SoundType.BAMBOO_WOOD,
            SoundType.NETHER_WOOD, SoundType.NETHER_WOOD};
    /** 可燃（可被岩浆点燃）标记：crimson/warped 为 false。燃料/火焰蔓延只覆盖前 9 个主世界木材。 */
    private static final boolean[] WOOD_BURNABLE = {true, true, true, true, true, true, true, true, true, false, false};
    /** 可作燃料/火焰蔓延的主世界木材数量（oak..bamboo）。 */
    public static final int OVERWORLD_WOOD_COUNT = 9;

    /** 4 种特殊材质：iron/glass/undead/ominous。undead/ominous 在 1.20.1 无 VAULT/TRIAL_SPAWNER 音效，用相近音效替代。 */
    public static final String[] SPECIAL_NAMES = {"iron", "glass", "undead", "ominous"};
    private static final SoundType[] SPECIAL_SOUNDS = {
            SoundType.METAL, SoundType.GLASS, SoundType.NETHERITE_BLOCK, SoundType.SCULK};

    /** 20 种石料（水槽/浴缸用基底方块；烟囱含 iron/gold，喷泉不含）。 */
    public static final String[] STONE_NAMES = {
            "stone_brick", "mossy_stone_brick", "granite", "diorite", "andesite", "deepslate", "calcite",
            "tuff", "brick", "mud", "sandstone", "red_sandstone", "prismarine", "nether_brick",
            "red_nether_brick", "blackstone", "endstone", "purpur", "iron", "gold"};
    private static final Block[] STONE_BASES = {
            Blocks.STONE_BRICKS, Blocks.MOSSY_STONE_BRICKS, Blocks.GRANITE, Blocks.DIORITE, Blocks.ANDESITE,
            Blocks.DEEPSLATE_BRICKS, Blocks.CALCITE, Blocks.TUFF, Blocks.BRICKS, Blocks.MUD_BRICKS,
            Blocks.SANDSTONE, Blocks.RED_SANDSTONE, Blocks.PRISMARINE, Blocks.NETHER_BRICKS,
            Blocks.RED_NETHER_BRICKS, Blocks.BLACKSTONE, Blocks.END_STONE, Blocks.PURPUR_BLOCK,
            Blocks.IRON_BLOCK, Blocks.GOLD_BLOCK};
    private static final float[] STONE_HARDNESS = {
            1.5f, 1.5f, 1.5f, 1.5f, 1.5f, 3f, 0.75f, 1.5f, 2f, 1.5f, 0.8f, 0.8f, 1.5f, 2f, 2f, 1.5f, 3f, 1.5f, 5f, 3f};
    private static final float[] STONE_RESISTANCE = {
            6f, 6f, 6f, 6f, 6f, 6f, 0.75f, 6f, 6f, 3f, 0.8f, 0.8f, 6f, 6f, 6f, 6f, 9f, 6f, 6f, 6f};
    private static final SoundType[] STONE_SOUNDS = {
            SoundType.STONE, SoundType.STONE, SoundType.STONE, SoundType.STONE, SoundType.STONE,
            SoundType.DEEPSLATE_BRICKS, SoundType.CALCITE, SoundType.TUFF, SoundType.STONE,
            SoundType.MUD_BRICKS, SoundType.STONE, SoundType.STONE, SoundType.STONE, SoundType.NETHER_BRICKS,
            SoundType.NETHER_BRICKS, SoundType.GILDED_BLACKSTONE, SoundType.STONE, SoundType.STONE,
            SoundType.METAL, SoundType.METAL};
    /** 喷泉/喷头不含 iron/gold，只取前 18 种石料。 */
    private static final int FOUNTAIN_STONE_COUNT = 18;

    // ===== 家族清单（注册顺序与 Fabric 一致）=====
    public static final List<DeferredHolder<Block, Block>> COUNTERS = new ArrayList<>();
    public static final List<DeferredHolder<Block, Block>> STORAGE_COUNTERS = new ArrayList<>();
    public static final List<DeferredHolder<Block, Block>> SINK_COUNTERS = new ArrayList<>();
    public static final List<DeferredHolder<Block, Block>> TABLES = new ArrayList<>();
    public static final List<DeferredHolder<Block, Block>> CHAIRS = new ArrayList<>();
    public static final List<DeferredHolder<Block, Block>> WALL_CLOCKS = new ArrayList<>();
    public static final List<DeferredHolder<Block, Block>> GRANDFATHER_CLOCKS = new ArrayList<>();
    public static final List<DeferredHolder<Block, Block>> LAMPS = new ArrayList<>();
    public static final List<DeferredHolder<Block, Block>> SOFAS = new ArrayList<>();
    public static final List<DeferredHolder<Block, Block>> COUCHES = new ArrayList<>();
    public static final List<DeferredHolder<Block, Block>> DESKS = new ArrayList<>();
    public static final List<DeferredHolder<Block, Block>> DRAWERS = new ArrayList<>();
    public static final List<DeferredHolder<Block, Block>> WALL_MIRRORS = new ArrayList<>();
    public static final List<DeferredHolder<Block, Block>> SINKS = new ArrayList<>();
    public static final List<DeferredHolder<Block, Block>> BATHTUBS = new ArrayList<>();
    public static final List<DeferredHolder<Block, Block>> FOUNTAINS = new ArrayList<>();
    public static final List<DeferredHolder<Block, Block>> FOUNTAIN_SPOUTS = new ArrayList<>();
    public static final List<DeferredHolder<Block, Block>> LARGE_STUMPS = new ArrayList<>();
    public static final List<DeferredHolder<Block, Block>> CHIMNEYS = new ArrayList<>();

    // ===== 单例 =====
    public static final DeferredHolder<Block, Block> TELESCOPE = REGISTRY.register("telescope",
            () -> new TelescopeBlock(BlockBehaviour.Properties.of()
                    .instabreak()
                    .mapColor(MapColor.COLOR_ORANGE)
                    .sound(SoundType.COPPER)));
    public static final DeferredHolder<Block, Block> FALLING_LIQUID = REGISTRY.register("falling_liquid",
            () -> new FallingLiquidBlock(BlockBehaviour.Properties.of()
                    .replaceable()
                    .lightLevel(ModBlockUtilities.createLightLevelFromContainsBlockState(15))));
    /** 两格高吊灯：上半挂在天花板下，模型横向铺开 3 格。 */
    public static final DeferredHolder<Block, Block> SPRUCE_CHANDELIER = REGISTRY.register("spruce_chandelier",
            () -> new ChandelierBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .strength(2.0F)
                    .sound(SoundType.WOOD)
                    .noOcclusion()
                    .noCollission()));
    /** 染缸：5 级液面的液体容器。 */
    public static final DeferredHolder<Block, Block> DYE_VAT = REGISTRY.register("dye_vat",
            () -> new DyeVatBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(2.0F)
                    .sound(SoundType.METAL)
                    .noOcclusion()));
    /** 红树灯笼：可挂在天花板下，右键点亮。 */
    public static final DeferredHolder<Block, Block> MANGROVE_LANTERN = REGISTRY.register("mangrove_lantern",
            () -> new LanternBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .strength(2.0F)
                    .sound(SoundType.LANTERN)
                    .noOcclusion()
                    .lightLevel(state -> state.getValue(BlockStateProperties.LIT) ? 15 : 0)
                    .emissiveRendering((state, level, pos) -> state.getValue(BlockStateProperties.LIT))));

    // ===== 类型枚举表（索引与 WOOD_NAMES 对齐；特殊 4 材质随后）=====
    private static final ChairBlock.ChairType[] CHAIR_TYPES = {
            ChairBlock.ChairType.OAK, ChairBlock.ChairType.SPRUCE, ChairBlock.ChairType.BIRCH,
            ChairBlock.ChairType.JUNGLE, ChairBlock.ChairType.ACACIA, ChairBlock.ChairType.DARK_OAK,
            ChairBlock.ChairType.MANGROVE, ChairBlock.ChairType.CHERRY, ChairBlock.ChairType.BAMBOO,
            ChairBlock.ChairType.CRIMSON, ChairBlock.ChairType.WARPED,
            ChairBlock.ChairType.IRON, ChairBlock.ChairType.GLASS,
            ChairBlock.ChairType.UNDEAD, ChairBlock.ChairType.OMINOUS};
    private static final WallClockBlock.ClockType[] CLOCK_TYPES = {
            WallClockBlock.ClockType.OAK, WallClockBlock.ClockType.SPRUCE, WallClockBlock.ClockType.BIRCH,
            WallClockBlock.ClockType.JUNGLE, WallClockBlock.ClockType.ACACIA, WallClockBlock.ClockType.DARK_OAK,
            WallClockBlock.ClockType.MANGROVE, WallClockBlock.ClockType.CHERRY, WallClockBlock.ClockType.BAMBOO,
            WallClockBlock.ClockType.CRIMSON, WallClockBlock.ClockType.WARPED,
            WallClockBlock.ClockType.IRON, WallClockBlock.ClockType.GLASS,
            WallClockBlock.ClockType.UNDEAD, WallClockBlock.ClockType.OMINOUS};
    private static final GrandfatherClockBlock.GrandfatherClockType[] GRANDFATHER_TYPES = {
            GrandfatherClockBlock.GrandfatherClockType.OAK, GrandfatherClockBlock.GrandfatherClockType.SPRUCE,
            GrandfatherClockBlock.GrandfatherClockType.BIRCH, GrandfatherClockBlock.GrandfatherClockType.JUNGLE,
            GrandfatherClockBlock.GrandfatherClockType.ACACIA, GrandfatherClockBlock.GrandfatherClockType.DARK_OAK,
            GrandfatherClockBlock.GrandfatherClockType.MANGROVE, GrandfatherClockBlock.GrandfatherClockType.CHERRY,
            GrandfatherClockBlock.GrandfatherClockType.BAMBOO, GrandfatherClockBlock.GrandfatherClockType.CRIMSON,
            GrandfatherClockBlock.GrandfatherClockType.WARPED, GrandfatherClockBlock.GrandfatherClockType.IRON,
            GrandfatherClockBlock.GrandfatherClockType.GLASS, GrandfatherClockBlock.GrandfatherClockType.UNDEAD,
            GrandfatherClockBlock.GrandfatherClockType.OMINOUS};
    private static final SofaBlock.SofaType[] SOFA_TYPES = {
            SofaBlock.SofaType.OAK, SofaBlock.SofaType.SPRUCE, SofaBlock.SofaType.BIRCH,
            SofaBlock.SofaType.JUNGLE, SofaBlock.SofaType.ACACIA, SofaBlock.SofaType.DARK_OAK,
            SofaBlock.SofaType.MANGROVE, SofaBlock.SofaType.CHERRY, SofaBlock.SofaType.BAMBOO,
            SofaBlock.SofaType.CRIMSON, SofaBlock.SofaType.WARPED};

    static {
        // 木材变体
        for (int i = 0; i < WOOD_NAMES.length; i++) {
            final int idx = i;
            final String wood = WOOD_NAMES[i];
            COUNTERS.add(REGISTRY.register(wood + "_counter",
                    () -> createCounterBlock(WOOD_PLANKS[idx], WOOD_BURNABLE[idx])));
            STORAGE_COUNTERS.add(REGISTRY.register(wood + "_storage_counter",
                    () -> createStorageCounterBlock(WOOD_PLANKS[idx], WOOD_BURNABLE[idx])));
            SINK_COUNTERS.add(REGISTRY.register(wood + "_sink_counter",
                    () -> createSinkCounterBlock(WOOD_PLANKS[idx])));
            TABLES.add(REGISTRY.register(wood + "_table",
                    () -> createTable(WOOD_PLANKS[idx])));
            CHAIRS.add(REGISTRY.register(wood + "_chair",
                    () -> createChair(CHAIR_TYPES[idx], 2, 3, WOOD_SOUNDS[idx], false, WOOD_BURNABLE[idx])));
            WALL_CLOCKS.add(REGISTRY.register(wood + "_wall_clock",
                    () -> createWallClock(CLOCK_TYPES[idx], WOOD_PLANKS[idx])));
            GRANDFATHER_CLOCKS.add(REGISTRY.register(wood + "_grandfather_clock",
                    () -> createGrandfatherClock(GRANDFATHER_TYPES[idx], WOOD_SOUNDS[idx])));
            LAMPS.add(REGISTRY.register(wood + "_lamp", () -> createWoodLamp(wood)));
            SOFAS.add(REGISTRY.register(wood + "_sofa",
                    () -> createSofa(SOFA_TYPES[idx], WOOD_PLANKS[idx])));
            COUCHES.add(REGISTRY.register(wood + "_couch",
                    () -> createCouch(WOOD_PLANKS[idx])));
            DESKS.add(REGISTRY.register(wood + "_desk",
                    () -> createDesk(WOOD_PLANKS[idx])));
            DRAWERS.add(REGISTRY.register(wood + "_drawer",
                    () -> createDrawer(WOOD_PLANKS[idx])));
            WALL_MIRRORS.add(REGISTRY.register(wood + "_wall_mirror",
                    () -> new WallMirrorBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS))));
            LARGE_STUMPS.add(REGISTRY.register(wood + "_large_stump",
                    () -> createLargeStump(WOOD_SOUNDS[idx])));
        }

        // 特殊材质变体（iron/glass/undead/ominous）：椅子/挂钟/落地钟/灯/桌子
        for (int i = 0; i < SPECIAL_NAMES.length; i++) {
            final int typeIdx = WOOD_NAMES.length + i;
            final String special = SPECIAL_NAMES[i];
            final SoundType sound = SPECIAL_SOUNDS[i];
            CHAIRS.add(REGISTRY.register(special + "_chair",
                    () -> createChair(CHAIR_TYPES[typeIdx], 5, 6, sound, true, false)));
            GRANDFATHER_CLOCKS.add(REGISTRY.register(special + "_grandfather_clock",
                    () -> createGrandfatherClock(GRANDFATHER_TYPES[typeIdx], sound)));
            LAMPS.add(REGISTRY.register(special + "_lamp", () -> createSpecialLamp(special)));
        }
        // 特殊挂钟：iron/glass 走基底复制；undead/ominous 为 5/6 + 工具挖掘（无 dynamicShape）
        WALL_CLOCKS.add(REGISTRY.register("iron_wall_clock",
                () -> createWallClock(WallClockBlock.ClockType.IRON, Blocks.IRON_BLOCK)));
        WALL_CLOCKS.add(REGISTRY.register("glass_wall_clock",
                () -> createWallClock(WallClockBlock.ClockType.GLASS, Blocks.GLASS)));
        WALL_CLOCKS.add(REGISTRY.register("undead_wall_clock",
                () -> new WallClockBlock(WallClockBlock.ClockType.UNDEAD, BlockBehaviour.Properties.of()
                        .sound(SoundType.NETHERITE_BLOCK).strength(5, 6).requiresCorrectToolForDrops())));
        WALL_CLOCKS.add(REGISTRY.register("ominous_wall_clock",
                () -> new WallClockBlock(WallClockBlock.ClockType.OMINOUS, BlockBehaviour.Properties.of()
                        .sound(SoundType.SCULK).strength(5, 6).requiresCorrectToolForDrops())));
        // 特殊桌子：iron/glass 为层架桌（复制铁块属性）；undead/ominous 为 5/5 硬桌
        TABLES.add(REGISTRY.register("iron_table",
                () -> createShelfTable(Blocks.IRON_BLOCK)));
        TABLES.add(REGISTRY.register("glass_table",
                () -> createShelfTable(Blocks.IRON_BLOCK)));
        TABLES.add(REGISTRY.register("undead_table",
                () -> new TableBlock(BlockBehaviour.Properties.of()
                        .strength(5, 5).sound(SoundType.NETHERITE_BLOCK).dynamicShape())));
        TABLES.add(REGISTRY.register("ominous_table",
                () -> new TableBlock(BlockBehaviour.Properties.of()
                        .strength(5, 5).sound(SoundType.SCULK).dynamicShape())));

        // 石料变体：水槽/浴缸/烟囱（20）；喷泉/喷头（18）
        for (int i = 0; i < STONE_NAMES.length; i++) {
            final int idx = i;
            final String stone = STONE_NAMES[i];
            SINKS.add(REGISTRY.register(stone + "_sink",
                    () -> createSink(STONE_BASES[idx])));
            BATHTUBS.add(REGISTRY.register(stone + "_bathtub",
                    () -> createBathTub(STONE_BASES[idx])));
            CHIMNEYS.add(REGISTRY.register(stone + "_chimney",
                    () -> createChimney(STONE_HARDNESS[idx], STONE_RESISTANCE[idx], STONE_SOUNDS[idx])));
            if (idx < FOUNTAIN_STONE_COUNT) {
                FOUNTAINS.add(REGISTRY.register(stone + "_fountain",
                        () -> createFountain(STONE_HARDNESS[idx], STONE_RESISTANCE[idx], STONE_SOUNDS[idx])));
                FOUNTAIN_SPOUTS.add(REGISTRY.register(stone + "_fountain_spout",
                        () -> createFountainSpout(STONE_HARDNESS[idx], STONE_RESISTANCE[idx], STONE_SOUNDS[idx])));
            }
        }
    }

    /**
     * 按注册名查方块：datagen / 注册器不得依赖家族列表下标，
     * 否则在列表里插入一个变体就会让配方、战利品表、标签静默错位。
     */
    public static DeferredHolder<Block, Block> byPath(String path) {
        List<List<DeferredHolder<Block, Block>>> families = List.of(
                COUNTERS, STORAGE_COUNTERS, SINK_COUNTERS, TABLES, CHAIRS, WALL_CLOCKS,
                GRANDFATHER_CLOCKS, LAMPS, SOFAS, COUCHES, DESKS, DRAWERS, WALL_MIRRORS,
                SINKS, BATHTUBS, FOUNTAINS, FOUNTAIN_SPOUTS, LARGE_STUMPS, CHIMNEYS);
        for (List<DeferredHolder<Block, Block>> family : families) {
            for (DeferredHolder<Block, Block> block : family) {
                if (block.getId().getPath().equals(path)) return block;
            }
        }
        if (TELESCOPE.getId().getPath().equals(path)) return TELESCOPE;
        if (FALLING_LIQUID.getId().getPath().equals(path)) return FALLING_LIQUID;
        if (SPRUCE_CHANDELIER.getId().getPath().equals(path)) return SPRUCE_CHANDELIER;
        if (DYE_VAT.getId().getPath().equals(path)) return DYE_VAT;
        if (MANGROVE_LANTERN.getId().getPath().equals(path)) return MANGROVE_LANTERN;
        throw new IllegalArgumentException("Unknown cozyhome block id: " + path);
    }

    /** 家族清单合并视图（BlockEntities / 客户端接线用）。 */
    public static List<DeferredHolder<Block, Block>> counters() {
        List<DeferredHolder<Block, Block>> all = new ArrayList<>(COUNTERS);
        all.addAll(STORAGE_COUNTERS);
        all.addAll(SINK_COUNTERS);
        return all;
    }

    public static List<DeferredHolder<Block, Block>> unmodifiable(List<DeferredHolder<Block, Block>> list) {
        return Collections.unmodifiableList(list);
    }

    // ===== 工厂方法 =====

    /** 对应 Fabric createCounterBlock：copy(base) (+burnable)。 */
    public static Block createCounterBlock(Block base, boolean burnable) {
        BlockBehaviour.Properties properties = BlockBehaviour.Properties.ofFullCopy(base);
        if (burnable) properties.ignitedByLava();
        return new CounterBlock(properties);
    }

    public static Block createStorageCounterBlock(Block base, boolean burnable) {
        BlockBehaviour.Properties properties = BlockBehaviour.Properties.ofFullCopy(base);
        if (burnable) properties.ignitedByLava();
        return new StorageCounterBlock(properties);
    }

    public static Block createSinkCounterBlock(Block base) {
        return new SinkCounterBlock(BlockBehaviour.Properties.ofFullCopy(base)
                .lightLevel(ModBlockUtilities.createLightLevelFromContainsBlockState(15)));
    }

    public static Block createChair(ChairBlock.ChairType chairType, float hardness, float resistance,
                                    SoundType sound, boolean requiresTool, boolean burnable) {
        BlockBehaviour.Properties properties = BlockBehaviour.Properties.of()
                .strength(hardness, resistance)
                .sound(sound)
                .dynamicShape();
        if (requiresTool) properties.requiresCorrectToolForDrops();
        if (burnable) properties.ignitedByLava();
        return new ChairBlock(chairType, properties);
    }

    public static Block createTable(Block base) {
        return new TableBlock(BlockBehaviour.Properties.ofFullCopy(base).dynamicShape());
    }

    public static Block createShelfTable(Block base) {
        return new ShelfTableBlock(BlockBehaviour.Properties.ofFullCopy(base).dynamicShape());
    }

    public static Block createWallClock(WallClockBlock.ClockType clockType, Block base) {
        return new WallClockBlock(clockType, BlockBehaviour.Properties.ofFullCopy(base)
                .instabreak()
                .dynamicShape());
    }

    public static Block createGrandfatherClock(GrandfatherClockBlock.GrandfatherClockType clockType, SoundType sound) {
        return new GrandfatherClockBlock(clockType, BlockBehaviour.Properties.of()
                .strength(2, 3)
                .ignitedByLava()
                .sound(sound)
                .dynamicShape());
    }

    public static Block createSofa(SofaBlock.SofaType sofaType, Block base) {
        return new SofaBlock(sofaType, BlockBehaviour.Properties.ofFullCopy(base).dynamicShape());
    }

    public static Block createCouch(Block base) {
        return new CouchBlock(BlockBehaviour.Properties.ofFullCopy(base).dynamicShape());
    }

    public static Block createDesk(Block base) {
        return new DeskBlock(BlockBehaviour.Properties.ofFullCopy(base));
    }

    public static Block createDrawer(Block base) {
        return new DrawerBlock(BlockBehaviour.Properties.ofFullCopy(base));
    }

    public static Block createSink(Block base) {
        return new SinkBlock(BlockBehaviour.Properties.ofFullCopy(base)
                .noOcclusion()
                .lightLevel(ModBlockUtilities.createLightLevelFromContainsBlockState(15))
                .requiresCorrectToolForDrops());
    }

    public static Block createBathTub(Block base) {
        return new BathTubBlock(BlockBehaviour.Properties.ofFullCopy(base)
                .noOcclusion()
                .lightLevel(ModBlockUtilities.createLightLevelFromContainsBlockState(15))
                .requiresCorrectToolForDrops());
    }

    public static Block createFountain(float hardness, float resistance, SoundType sound) {
        return new FountainBlock(BlockBehaviour.Properties.of()
                .randomTicks()
                .lightLevel(ModBlockUtilities.createLightLevelFromContainsBlockState(15))
                .requiresCorrectToolForDrops()
                .strength(hardness, resistance)
                .sound(sound)
                .dynamicShape());
    }

    public static Block createFountainSpout(float hardness, float resistance, SoundType sound) {
        return new FountainSpoutBlock(BlockBehaviour.Properties.of()
                .lightLevel(ModBlockUtilities.createLightLevelFromContainsBlockState(15))
                .strength(hardness, resistance)
                .sound(sound)
                .dynamicShape());
    }

    public static Block createChimney(float hardness, float resistance, SoundType sound) {
        return new ChimneyBlock(BlockBehaviour.Properties.of()
                .requiresCorrectToolForDrops()
                .strength(hardness, resistance)
                .sound(sound)
                .dynamicShape());
    }

    public static Block createLargeStump(SoundType sound) {
        return new LargeStumpBlock(BlockBehaviour.Properties.of()
                .requiresCorrectToolForDrops()
                .strength(2, 2)
                .sound(sound)
                .noOcclusion()
                .dynamicShape());
    }

    // ===== 灯 =====

    /** 灯的通用属性（对应 Fabric createGenericLamp / Settings.copy(OAK_LAMP)）。 */
    public static BlockBehaviour.Properties lampProperties() {
        return BlockBehaviour.Properties.of()
                .lightLevel(state -> state.getValue(BlockStateProperties.LIT) ? 10 : 0)
                .emissiveRendering((state, level, pos) -> state.getValue(BlockStateProperties.LIT))
                .instabreak()
                .dynamicShape()
                .sound(SoundType.LANTERN);
    }

    public static Block createGenericLamp() {
        return new GenericLampBlock(lampProperties());
    }

    // 灯形状公用件
    private static final VoxelShape LAMP_POST = Block.box(6, 0, 6, 10, 16, 10);
    private static final VoxelShape LAMP_CAP = Block.box(4, 0, 4, 12, 2, 12);
    private static final VoxelShape LAMP_CAP_THICK = Block.box(4, 0, 4, 12, 4, 12);
    private static final VoxelShape LAMP_NECK = Block.box(6, 0, 6, 10, 4, 10);
    private static final VoxelShape LAMP_STEM = Block.box(6, 2, 6, 10, 16, 10);

    /** 木质灯（oak/birch/cherry/acacia 为通用造型，其余各有专属形状/粒子）。 */
    private static Block createWoodLamp(String wood) {
        return switch (wood) {
            case "spruce", "dark_oak" -> new VariantLampBlock(lampProperties(),
                    Shapes.or(Block.box(2, 4, 2, 14, 14, 14), LAMP_CAP),
                    Shapes.or(Block.box(2, 4, 2, 14, 14, 14), LAMP_NECK),
                    LAMP_POST,
                    Shapes.or(LAMP_CAP, LAMP_STEM),
                    VariantLampBlock.LampParticle.NONE, 0, false, null, null);
            case "jungle" -> new VariantLampBlock(lampProperties(),
                    Shapes.or(Block.box(3, 4, 3, 13, 13, 13), LAMP_NECK),
                    Shapes.or(Block.box(3, 4, 3, 13, 13, 13), LAMP_NECK),
                    LAMP_POST,
                    Shapes.or(LAMP_NECK, LAMP_STEM),
                    VariantLampBlock.LampParticle.FLAME, 0.55f, true, null, null);
            case "mangrove" -> {
                VoxelShape all = Block.box(2, 0, 2, 14, 16, 14);
                yield new VariantLampBlock(lampProperties(), all, all, all, all,
                        VariantLampBlock.LampParticle.FLAME, 0.75f, false, null, null);
            }
            case "bamboo" -> new VariantLampBlock(lampProperties(),
                    Shapes.or(Block.box(4, 2, 4, 12, 10, 12), LAMP_NECK),
                    Shapes.or(Block.box(4, 2, 4, 12, 10, 12), LAMP_NECK),
                    LAMP_POST,
                    Shapes.or(LAMP_NECK, LAMP_STEM),
                    VariantLampBlock.LampParticle.FLAME, 0.4f, true, null, null);
            case "crimson" -> new VariantLampBlock(lampProperties(),
                    Shapes.or(Block.box(2, 8, 2, 14, 14, 14), Block.box(5, 6, 5, 11, 8, 11), Block.box(4, 0, 4, 12, 6, 12)),
                    Shapes.or(Block.box(2, 8, 2, 14, 14, 14), Block.box(5, 0, 5, 11, 8, 11)),
                    Block.box(5, 0, 5, 11, 16, 11),
                    Shapes.or(Block.box(4, 0, 4, 12, 6, 12), Block.box(5, 2, 5, 11, 16, 11)),
                    VariantLampBlock.LampParticle.SPORE, 0, false, ParticleTypes.CRIMSON_SPORE, null);
            case "warped" -> new VariantLampBlock(lampProperties(),
                    Shapes.or(Block.box(2, 10, 2, 14, 14, 14), Block.box(5, 6, 5, 11, 10, 11), Block.box(4, 0, 4, 12, 6, 12)),
                    Shapes.or(Block.box(2, 10, 2, 14, 14, 14), Block.box(5, 0, 5, 11, 10, 11)),
                    Block.box(5, 0, 5, 11, 16, 11),
                    Shapes.or(Block.box(4, 0, 4, 12, 6, 12), Block.box(5, 2, 5, 11, 16, 11)),
                    VariantLampBlock.LampParticle.SPORE, 0, false, ParticleTypes.WARPED_SPORE, null);
            default -> createGenericLamp();
        };
    }

    /** 特殊材质灯（iron/glass/undead/ominous）。iron 默认色 -1005508；undead/ominous 默认色 -5231066。 */
    private static Block createSpecialLamp(String special) {
        return switch (special) {
            case "iron" -> new VariantLampBlock(lampProperties(),
                    Shapes.or(Block.box(5, 0, 5, 11, 14, 11), Block.box(3, 2, 3, 13, 12, 13)),
                    Shapes.or(Block.box(5, 0, 5, 11, 14, 11), Block.box(3, 2, 3, 13, 12, 13)),
                    LAMP_POST,
                    Shapes.or(LAMP_POST, LAMP_CAP_THICK),
                    VariantLampBlock.LampParticle.NONE, 0, false, null, -1005508);
            case "glass" -> new VariantLampBlock(lampProperties(),
                    Shapes.or(Block.box(2, 2, 2, 14, 14, 14), LAMP_CAP),
                    Shapes.or(Block.box(2, 2, 2, 14, 14, 14), LAMP_CAP),
                    LAMP_POST,
                    Shapes.or(LAMP_POST, LAMP_CAP_THICK),
                    VariantLampBlock.LampParticle.FLAME, 0.425f, true, null, null);
            case "undead" -> new VariantLampBlock(lampProperties(),
                    Shapes.or(Block.box(4, 4, 4, 12, 12, 12), LAMP_NECK),
                    Shapes.or(Block.box(4, 4, 4, 12, 12, 12), LAMP_NECK),
                    LAMP_POST,
                    Shapes.or(LAMP_NECK, LAMP_STEM),
                    VariantLampBlock.LampParticle.FLAME, 0.55f, true, null, -5231066);
            case "ominous" -> new VariantLampBlock(lampProperties(),
                    Shapes.or(Block.box(3, 2, 3, 13, 8, 13), Block.box(5, 0, 5, 11, 2, 11)),
                    Shapes.or(Block.box(3, 2, 3, 13, 8, 13), LAMP_NECK),
                    LAMP_POST,
                    Shapes.or(Block.box(5, 0, 5, 11, 2, 11), LAMP_STEM),
                    VariantLampBlock.LampParticle.FLAME, 0.55f, true, null, -5231066);
            default -> createGenericLamp();
        };
    }
}
