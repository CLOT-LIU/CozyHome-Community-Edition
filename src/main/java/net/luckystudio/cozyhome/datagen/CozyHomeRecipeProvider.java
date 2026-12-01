package net.luckystudio.cozyhome.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.luckystudio.cozyhome.CozyHomeMod;
import net.luckystudio.cozyhome.init.CozyHomeBlocks;
import net.luckystudio.cozyhome.init.CozyHomeItems;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.data.recipes.SingleItemRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

public class CozyHomeRecipeProvider extends RecipeProvider {
    private static final List<Item> WOOD_PLANKS = List.of(
            Items.OAK_PLANKS, Items.SPRUCE_PLANKS, Items.BIRCH_PLANKS, Items.JUNGLE_PLANKS,
            Items.ACACIA_PLANKS, Items.DARK_OAK_PLANKS, Items.MANGROVE_PLANKS, Items.CHERRY_PLANKS,
            Items.BAMBOO_PLANKS, Items.CRIMSON_PLANKS, Items.WARPED_PLANKS);
    private static final List<Item> WOOD_SLABS = List.of(
            Items.OAK_SLAB, Items.SPRUCE_SLAB, Items.BIRCH_SLAB, Items.JUNGLE_SLAB,
            Items.ACACIA_SLAB, Items.DARK_OAK_SLAB, Items.MANGROVE_SLAB, Items.CHERRY_SLAB,
            Items.BAMBOO_SLAB, Items.CRIMSON_SLAB, Items.WARPED_SLAB);
    private static final List<Item> WOOD_LOGS = List.of(
            Items.OAK_LOG, Items.SPRUCE_LOG, Items.BIRCH_LOG, Items.JUNGLE_LOG,
            Items.ACACIA_LOG, Items.DARK_OAK_LOG, Items.MANGROVE_LOG, Items.CHERRY_LOG,
            Items.BAMBOO, Items.CRIMSON_STEM, Items.WARPED_STEM);
    private static final List<Item> COUNTER_TOPS = List.of(
            Items.BRICKS, Items.POLISHED_ANDESITE, Items.POLISHED_GRANITE, Items.POLISHED_GRANITE,
            Items.POLISHED_DIORITE, Items.DEEPSLATE_TILES, Items.PACKED_MUD, Items.CALCITE,
            Items.BAMBOO_BLOCK, Items.NETHER_WART_BLOCK, Items.WARPED_WART_BLOCK);
    private static final List<Item> LAMP_TOPS = List.of(
            Items.WHITE_WOOL, Items.WHITE_WOOL, Items.WHITE_WOOL, Items.WHITE_WOOL,
            Items.WHITE_WOOL, Items.WHITE_WOOL, Items.PAPER, Items.WHITE_WOOL,
            Items.BAMBOO_PLANKS, Items.CRIMSON_FUNGUS, Items.WARPED_FUNGUS);
    private static final List<Item> LAMP_MIDDLES = List.of(
            Items.LANTERN, Items.LANTERN, Items.LANTERN, Items.CANDLE,
            Items.LANTERN, Items.LANTERN, Items.CANDLE, Items.LANTERN,
            Items.CANDLE, Items.CRIMSON_NYLIUM, Items.WARPED_NYLIUM);
    private static final List<Item> STONE_INPUTS = List.of(
            Items.STONE_BRICKS, Items.MOSSY_STONE_BRICKS, Items.POLISHED_GRANITE, Items.POLISHED_DIORITE,
            Items.POLISHED_ANDESITE, Items.POLISHED_DEEPSLATE, Items.CALCITE, Items.TUFF,
            Items.BRICKS, Items.MUD, Items.SANDSTONE, Items.RED_SANDSTONE,
            Items.PRISMARINE, Items.NETHER_BRICKS, Items.RED_NETHER_BRICKS, Items.BLACKSTONE,
            Items.END_STONE, Items.PURPUR_BLOCK, Items.IRON_BARS, Items.GOLD_BLOCK);
    private static final TagKey<Item> DYES = TagKey.create(
            ForgeRegistries.ITEMS.getRegistryKey(), ResourceLocation.fromNamespaceAndPath("forge", "dyes"));

    public CozyHomeRecipeProvider(PackOutput output) {
        super(output);
    }

    @Override
    protected void buildRecipes(Consumer<FinishedRecipe> writer) {
        buildWoodRecipes(writer);
        buildSpecialRecipes(writer);
        buildStoneRecipes(writer);
        buildSingleRecipes(writer);
    }

    private void buildWoodRecipes(Consumer<FinishedRecipe> writer) {
        for (int i = 0; i < WOOD_PLANKS.size(); i++) {
            Item planks = WOOD_PLANKS.get(i);
            Item slab = WOOD_SLABS.get(i);
            Item top = COUNTER_TOPS.get(i);

            save(writer, ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, CozyHomeBlocks.COUNTERS.get(i).get(), 3)
                    .pattern("@@@").pattern("# #").pattern("###")
                    .define('#', planks).define('@', top), CozyHomeBlocks.COUNTERS.get(i).getId().getPath(), top, planks);
            save(writer, counterRecipe(CozyHomeBlocks.STORAGE_COUNTERS.get(i).get(), planks, top, Items.CHEST),
                    CozyHomeBlocks.STORAGE_COUNTERS.get(i).getId().getPath(), top, planks);
            save(writer, counterRecipe(CozyHomeBlocks.SINK_COUNTERS.get(i).get(), planks, top, Items.CAULDRON),
                    CozyHomeBlocks.SINK_COUNTERS.get(i).getId().getPath(), top, planks);

            save(writer, ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, CozyHomeBlocks.TABLES.get(i).get(), 4)
                    .pattern("###").pattern("@ @").pattern("@ @")
                    .define('#', slab).define('@', planks), CozyHomeBlocks.TABLES.get(i).getId().getPath(), planks, slab);
            save(writer, ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, CozyHomeBlocks.CHAIRS.get(i).get(), 4)
                    .pattern("#  ").pattern("@@@").pattern("# #")
                    .define('#', planks).define('@', slab), CozyHomeBlocks.CHAIRS.get(i).getId().getPath(), planks, slab);
            save(writer, ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, CozyHomeBlocks.WALL_CLOCKS.get(i).get(), 3)
                    .pattern(" # ").pattern("#C#").pattern(" # ")
                    .define('#', slab).define('C', Items.CLOCK), CozyHomeBlocks.WALL_CLOCKS.get(i).getId().getPath(), slab);
            save(writer, ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, CozyHomeBlocks.GRANDFATHER_CLOCKS.get(i).get(), 3)
                    .pattern(" @ ").pattern(" # ").pattern(" # ")
                    .define('#', planks).define('@', CozyHomeBlocks.WALL_CLOCKS.get(i).get()),
                    CozyHomeBlocks.GRANDFATHER_CLOCKS.get(i).getId().getPath(), CozyHomeBlocks.WALL_CLOCKS.get(i).get());

            save(writer, lampRecipe(CozyHomeBlocks.LAMPS.get(i).get(), LAMP_TOPS.get(i), LAMP_MIDDLES.get(i),
                            i < 9 ? planks : Items.FLOWER_POT),
                    CozyHomeBlocks.LAMPS.get(i).getId().getPath(), LAMP_TOPS.get(i));
            save(writer, ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, CozyHomeBlocks.SOFAS.get(i).get())
                    .pattern("@@").pattern("@@").pattern("##")
                    .define('#', slab).define('@', Items.WHITE_WOOL), CozyHomeBlocks.SOFAS.get(i).getId().getPath(), slab);
            save(writer, ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, CozyHomeBlocks.COUCHES.get(i).get())
                    .pattern("@@").pattern("##")
                    .define('#', slab).define('@', Items.WHITE_WOOL), CozyHomeBlocks.COUCHES.get(i).getId().getPath(), slab);
            save(writer, ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, CozyHomeBlocks.DESKS.get(i).get(), 3)
                    .pattern("@@@").pattern("#@#").pattern("# #")
                    .define('#', planks).define('@', slab), CozyHomeBlocks.DESKS.get(i).getId().getPath(), slab, planks);
            save(writer, ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, CozyHomeBlocks.DRAWERS.get(i).get(), 3)
                    .pattern("@@@").pattern("#C#").pattern("# #")
                    .define('#', planks).define('@', slab).define('C', Items.CHEST),
                    CozyHomeBlocks.DRAWERS.get(i).getId().getPath(), slab, planks);
            save(writer, ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, CozyHomeBlocks.WALL_MIRRORS.get(i).get(), 3)
                    .pattern("###").pattern("#@#").pattern("###")
                    .define('#', planks).define('@', Items.AMETHYST_SHARD),
                    CozyHomeBlocks.WALL_MIRRORS.get(i).getId().getPath(), planks);
            save(writer, ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, CozyHomeBlocks.LARGE_STUMPS.get(i).get(), 6)
                    .pattern("###").pattern(" # ").pattern(" # ")
                    .define('#', WOOD_LOGS.get(i)), CozyHomeBlocks.LARGE_STUMPS.get(i).getId().getPath(), WOOD_LOGS.get(i));
        }
    }

    private void buildSpecialRecipes(Consumer<FinishedRecipe> writer) {
        save(writer, ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, CozyHomeBlocks.byPath("iron_table").get(), 4)
                .pattern("###").pattern("@ @").pattern("@ @")
                .define('#', Items.IRON_NUGGET).define('@', Items.IRON_INGOT), "iron_table", Items.IRON_INGOT, Items.IRON_NUGGET);
        save(writer, ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, CozyHomeBlocks.byPath("glass_table").get(), 4)
                .pattern("###").pattern("@ @").pattern("@ @")
                .define('#', Items.GLASS_PANE).define('@', Items.GLASS), "glass_table", Items.GLASS, Items.GLASS_PANE);
        save(writer, lampRecipe(CozyHomeBlocks.byPath("iron_lamp").get(), Items.IRON_BLOCK, Items.LANTERN, Items.IRON_INGOT),
                "iron_lamp", Items.IRON_BLOCK);
        save(writer, lampRecipe(CozyHomeBlocks.byPath("glass_lamp").get(), Items.GLASS, Items.LANTERN, Items.GLASS_BOTTLE),
                "glass_lamp", Items.GLASS);

        // ---- 玻璃家具 ----
        save(writer, ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, CozyHomeBlocks.byPath("glass_chair").get(), 4)
                .pattern("#  ").pattern("@@@").pattern("# #")
                .define('#', Items.GLASS_PANE).define('@', Items.GLASS), "glass_chair", Items.GLASS);
        save(writer, ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, CozyHomeBlocks.byPath("glass_wall_clock").get(), 3)
                .pattern(" # ").pattern("#C#").pattern(" # ")
                .define('#', Items.GLASS_PANE).define('C', Items.CLOCK), "glass_wall_clock", Items.CLOCK);
        save(writer, ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, CozyHomeBlocks.byPath("glass_grandfather_clock").get(), 3)
                .pattern(" @ ").pattern(" # ").pattern(" # ")
                .define('#', Items.GLASS).define('@', CozyHomeBlocks.byPath("glass_wall_clock").get()),
                "glass_grandfather_clock", CozyHomeBlocks.byPath("glass_wall_clock").get());

        // ---- 铁家具 ----
        save(writer, ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, CozyHomeBlocks.byPath("iron_chair").get(), 4)
                .pattern("#  ").pattern("@@@").pattern("# #")
                .define('#', Items.IRON_NUGGET).define('@', Items.IRON_INGOT), "iron_chair", Items.IRON_INGOT);
        save(writer, ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, CozyHomeBlocks.byPath("iron_wall_clock").get(), 3)
                .pattern(" # ").pattern("#C#").pattern(" # ")
                .define('#', Items.IRON_NUGGET).define('C', Items.CLOCK), "iron_wall_clock", Items.CLOCK);
        save(writer, ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, CozyHomeBlocks.byPath("iron_grandfather_clock").get(), 3)
                .pattern(" @ ").pattern(" # ").pattern(" # ")
                .define('#', Items.IRON_INGOT).define('@', CozyHomeBlocks.byPath("iron_wall_clock").get()),
                "iron_grandfather_clock", CozyHomeBlocks.byPath("iron_wall_clock").get());

        // ---- 不祥家具（黑石 + 灵魂系材料）----
        save(writer, ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, CozyHomeBlocks.byPath("ominous_chair").get(), 4)
                .pattern("#  ").pattern("@@@").pattern("# #")
                .define('#', Items.POLISHED_BLACKSTONE).define('@', Items.SOUL_SOIL), "ominous_chair", Items.SOUL_SOIL);
        save(writer, ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, CozyHomeBlocks.byPath("ominous_table").get(), 4)
                .pattern("###").pattern("@ @").pattern("@ @")
                .define('#', Items.POLISHED_BLACKSTONE_SLAB).define('@', Items.POLISHED_BLACKSTONE), "ominous_table", Items.POLISHED_BLACKSTONE);
        save(writer, lampRecipe(CozyHomeBlocks.byPath("ominous_lamp").get(), Items.SOUL_LANTERN, Items.SOUL_TORCH, Items.POLISHED_BLACKSTONE),
                "ominous_lamp", Items.SOUL_LANTERN);
        save(writer, ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, CozyHomeBlocks.byPath("ominous_wall_clock").get(), 3)
                .pattern(" # ").pattern("#C#").pattern(" # ")
                .define('#', Items.POLISHED_BLACKSTONE).define('C', Items.CLOCK), "ominous_wall_clock", Items.CLOCK);
        save(writer, ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, CozyHomeBlocks.byPath("ominous_grandfather_clock").get(), 3)
                .pattern(" @ ").pattern(" # ").pattern(" # ")
                .define('#', Items.POLISHED_BLACKSTONE).define('@', CozyHomeBlocks.byPath("ominous_wall_clock").get()),
                "ominous_grandfather_clock", CozyHomeBlocks.byPath("ominous_wall_clock").get());

        // ---- 亡灵家具（骨系）----
        save(writer, ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, CozyHomeBlocks.byPath("undead_chair").get(), 4)
                .pattern("#  ").pattern("@@@").pattern("# #")
                .define('#', Items.BONE_BLOCK).define('@', Items.BONE), "undead_chair", Items.BONE);
        save(writer, ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, CozyHomeBlocks.byPath("undead_table").get(), 4)
                .pattern("###").pattern("@ @").pattern("@ @")
                .define('#', Items.BONE).define('@', Items.BONE_BLOCK), "undead_table", Items.BONE_BLOCK);
        save(writer, lampRecipe(CozyHomeBlocks.byPath("undead_lamp").get(), Items.WHITE_WOOL, Items.SOUL_LANTERN, Items.BONE_BLOCK),
                "undead_lamp", Items.BONE_BLOCK);
        save(writer, ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, CozyHomeBlocks.byPath("undead_wall_clock").get(), 3)
                .pattern(" # ").pattern("#C#").pattern(" # ")
                .define('#', Items.BONE).define('C', Items.CLOCK), "undead_wall_clock", Items.CLOCK);
        save(writer, ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, CozyHomeBlocks.byPath("undead_grandfather_clock").get(), 3)
                .pattern(" @ ").pattern(" # ").pattern(" # ")
                .define('#', Items.BONE_BLOCK).define('@', CozyHomeBlocks.byPath("undead_wall_clock").get()),
                "undead_grandfather_clock", CozyHomeBlocks.byPath("undead_wall_clock").get());

        // ---- 染缸 ----
        save(writer, ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, CozyHomeBlocks.DYE_VAT.get())
                .pattern("#@#").pattern("# #").pattern("###")
                .define('#', Items.IRON_INGOT).define('@', DYES), "dye_vat", Items.IRON_INGOT);

        // ---- 云杉吊灯 ----
        save(writer, ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, CozyHomeBlocks.SPRUCE_CHANDELIER.get())
                .pattern(" # ").pattern("#@#").pattern(" # ")
                .define('#', Items.SPRUCE_SLAB).define('@', Items.LANTERN),
                "spruce_chandelier", Items.SPRUCE_SLAB);

        // ---- 红树灯笼 ----
        save(writer, ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, CozyHomeBlocks.MANGROVE_LANTERN.get())
                .pattern(" # ").pattern("#@#").pattern(" # ")
                .define('#', Items.MANGROVE_PLANKS).define('@', Items.LANTERN),
                "mangrove_lantern", Items.LANTERN);
    }

    private void buildStoneRecipes(Consumer<FinishedRecipe> writer) {
        for (int i = 0; i < STONE_INPUTS.size(); i++) {
            Item input = STONE_INPUTS.get(i);
            Item nugget = i == 19 ? Items.GOLD_NUGGET : Items.IRON_NUGGET;
            save(writer, ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, CozyHomeBlocks.SINKS.get(i).get())
                    .pattern("@").pattern("#").define('#', input).define('@', nugget),
                    CozyHomeBlocks.SINKS.get(i).getId().getPath(), input);
            save(writer, ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, CozyHomeBlocks.BATHTUBS.get(i).get())
                    .pattern("@ ").pattern("##").define('#', input).define('@', nugget),
                    CozyHomeBlocks.BATHTUBS.get(i).getId().getPath(), input);
            save(writer, ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, CozyHomeBlocks.CHIMNEYS.get(i).get(), 3)
                    .pattern("# #").pattern("# #").pattern("# #").define('#', i == 18 ? Items.IRON_BLOCK : input),
                    CozyHomeBlocks.CHIMNEYS.get(i).getId().getPath(), i == 18 ? Items.IRON_BLOCK : input);
            if (i < 18) {
                String fountain = CozyHomeBlocks.FOUNTAINS.get(i).getId().getPath();
                String spout = CozyHomeBlocks.FOUNTAIN_SPOUTS.get(i).getId().getPath();
                save(writer, ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, CozyHomeBlocks.FOUNTAINS.get(i).get(), 6)
                        .pattern("###").pattern(" # ").pattern(" # ").define('#', input), fountain + "_shaped", input);
                save(writer, ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, CozyHomeBlocks.FOUNTAIN_SPOUTS.get(i).get(), 4)
                        .pattern("## ").pattern(" # ").define('#', input), spout + "_shaped", input);
                save(writer, SingleItemRecipeBuilder.stonecutting(Ingredient.of(input), RecipeCategory.BUILDING_BLOCKS,
                        CozyHomeBlocks.FOUNTAINS.get(i).get()), fountain + "_stonecutting", input);
                save(writer, SingleItemRecipeBuilder.stonecutting(Ingredient.of(input), RecipeCategory.BUILDING_BLOCKS,
                        CozyHomeBlocks.FOUNTAIN_SPOUTS.get(i).get(), 6), spout + "_stonecutting", input);
            }
        }
    }

    private void buildSingleRecipes(Consumer<FinishedRecipe> writer) {
        save(writer, ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, CozyHomeBlocks.TELESCOPE.get())
                .pattern(" # ").pattern(" @ ").pattern("@ @")
                .define('#', Items.SPYGLASS).define('@', Items.COPPER_INGOT), "telescope", Items.SPYGLASS);
        save(writer, ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, CozyHomeItems.CUSHION.get())
                .pattern(" # ").pattern("#@#").pattern(" # ")
                .define('#', Items.STRING).define('@', Items.WHITE_WOOL), "cushion", Items.SPYGLASS);
        save(writer, ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, CozyHomeItems.HAY_CUSHION.get())
                .pattern(" # ").pattern("#@#").pattern(" # ")
                .define('#', Items.STRING).define('@', Items.HAY_BLOCK), "hay_cushion", Items.SPYGLASS);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.TOOLS, CozyHomeItems.PAINT_BRUSH.get())
                .requires(Items.BRUSH).requires(DYES)
                .unlockedBy("has_brush", has(Items.BRUSH))
                .unlockedBy("has_dyes", has(DYES))
                .save(writer, ResourceLocation.fromNamespaceAndPath(CozyHomeMod.MOD_ID, "paint_brush"));
    }

    private static ShapedRecipeBuilder counterRecipe(ItemLike result, Item planks, Item top, Item center) {
        return ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, result, 3)
                .pattern("@@@").pattern("#C#").pattern("###")
                .define('#', planks).define('@', top).define('C', center);
    }

    private static ShapedRecipeBuilder lampRecipe(ItemLike result, Item top, Item middle, Item bottom) {
        return ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, result)
                .pattern("#").pattern("@").pattern("C")
                .define('#', top).define('@', middle).define('C', bottom);
    }

    private static void save(Consumer<FinishedRecipe> writer, RecipeBuilder builder, String id, ItemLike... unlocks) {
        for (ItemLike unlock : unlocks) {
            builder.unlockedBy(getHasName(unlock), has(unlock));
        }
        builder.save(writer, ResourceLocation.fromNamespaceAndPath(CozyHomeMod.MOD_ID, id));
    }

    @Override
    protected CompletableFuture<?> saveAdvancement(CachedOutput output, FinishedRecipe finishedRecipe, JsonObject advancementJson) {
        JsonArray requirements = advancementJson.getAsJsonArray("requirements");
        JsonArray choices = requirements.get(0).getAsJsonArray();
        JsonArray reordered = new JsonArray();
        reordered.add("has_the_recipe");
        for (JsonElement choice : choices) {
            if (!choice.getAsString().equals("has_the_recipe")) {
                reordered.add(choice);
            }
        }
        requirements.set(0, reordered);
        return super.saveAdvancement(output, finishedRecipe, advancementJson);
    }
}
