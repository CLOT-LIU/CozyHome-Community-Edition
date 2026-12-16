package net.luckystudio.cozyhome.datagen;

import net.luckystudio.cozyhome.CozyHomeMod;
import net.luckystudio.cozyhome.init.CozyHomeBlocks;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class CozyHomeBlockTagsProvider extends BlockTagsProvider {
    private static final TagKey<Block> CAN_TUCK_UNDER = TagKey.create(
            Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(CozyHomeMod.MOD_ID, "can_tuck_under"));

    public CozyHomeBlockTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider,
                                     @Nullable ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, CozyHomeMod.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        var tuckUnder = tag(CAN_TUCK_UNDER).add(Blocks.SCAFFOLDING);
        add(CAN_TUCK_UNDER, wood(CozyHomeBlocks.TABLES));
        tuckUnder.add(CozyHomeBlocks.byPath("undead_table").get(), CozyHomeBlocks.byPath("ominous_table").get());

        tag(BlockTags.MINEABLE_WITH_AXE);
        add(BlockTags.MINEABLE_WITH_AXE, CozyHomeBlocks.COUNTERS);
        add(BlockTags.MINEABLE_WITH_AXE, CozyHomeBlocks.STORAGE_COUNTERS);
        add(BlockTags.MINEABLE_WITH_AXE, CozyHomeBlocks.SINK_COUNTERS);
        add(BlockTags.MINEABLE_WITH_AXE, wood(CozyHomeBlocks.TABLES));
        add(BlockTags.MINEABLE_WITH_AXE, wood(CozyHomeBlocks.CHAIRS));
        add(BlockTags.MINEABLE_WITH_AXE, wood(CozyHomeBlocks.WALL_CLOCKS));
        add(BlockTags.MINEABLE_WITH_AXE, wood(CozyHomeBlocks.GRANDFATHER_CLOCKS));
        add(BlockTags.MINEABLE_WITH_AXE, CozyHomeBlocks.SOFAS);
        add(BlockTags.MINEABLE_WITH_AXE, CozyHomeBlocks.COUCHES);
        add(BlockTags.MINEABLE_WITH_AXE, CozyHomeBlocks.DESKS);
        add(BlockTags.MINEABLE_WITH_AXE, CozyHomeBlocks.WALL_MIRRORS);
        add(BlockTags.MINEABLE_WITH_AXE, CozyHomeBlocks.DRAWERS);
        add(BlockTags.MINEABLE_WITH_AXE, CozyHomeBlocks.LARGE_STUMPS);
        tag(BlockTags.MINEABLE_WITH_AXE).add(CozyHomeBlocks.MANGROVE_LANTERN.get());

        add(BlockTags.MINEABLE_WITH_PICKAXE, CozyHomeBlocks.COUNTERS);
        add(BlockTags.MINEABLE_WITH_PICKAXE, CozyHomeBlocks.STORAGE_COUNTERS);
        add(BlockTags.MINEABLE_WITH_PICKAXE, CozyHomeBlocks.SINK_COUNTERS);
        add(BlockTags.MINEABLE_WITH_PICKAXE, special(CozyHomeBlocks.TABLES));
        add(BlockTags.MINEABLE_WITH_PICKAXE, special(CozyHomeBlocks.WALL_CLOCKS));
        add(BlockTags.MINEABLE_WITH_PICKAXE, special(CozyHomeBlocks.GRANDFATHER_CLOCKS));
        add(BlockTags.MINEABLE_WITH_PICKAXE, CozyHomeBlocks.SINKS);
        add(BlockTags.MINEABLE_WITH_PICKAXE, CozyHomeBlocks.BATHTUBS);
        add(BlockTags.MINEABLE_WITH_PICKAXE, CozyHomeBlocks.CHIMNEYS);
        add(BlockTags.MINEABLE_WITH_PICKAXE, CozyHomeBlocks.FOUNTAINS);
        add(BlockTags.MINEABLE_WITH_PICKAXE, CozyHomeBlocks.FOUNTAIN_SPOUTS);

        var stoneTool = tag(BlockTags.NEEDS_STONE_TOOL);
        stoneTool.add(CozyHomeBlocks.byPath("iron_chair").get());
        add(BlockTags.NEEDS_STONE_TOOL, special(CozyHomeBlocks.TABLES));
        add(BlockTags.NEEDS_STONE_TOOL, special(CozyHomeBlocks.GRANDFATHER_CLOCKS));
        add(BlockTags.NEEDS_STONE_TOOL, ironAndGold("sink"));
        add(BlockTags.NEEDS_STONE_TOOL, ironAndGold("bathtub"));
        add(BlockTags.NEEDS_STONE_TOOL, ironAndGold("chimney"));
    }

    private void add(TagKey<Block> key, List<DeferredHolder<Block, Block>> blocks) {
        blocks.forEach(block -> tag(key).add(block.get()));
    }

    private static List<DeferredHolder<Block, Block>> wood(List<DeferredHolder<Block, Block>> blocks) {
        return blocks.subList(0, CozyHomeBlocks.WOOD_NAMES.length);
    }

    private static List<DeferredHolder<Block, Block>> special(List<DeferredHolder<Block, Block>> blocks) {
        return blocks.subList(CozyHomeBlocks.WOOD_NAMES.length, blocks.size());
    }

    private static List<DeferredHolder<Block, Block>> ironAndGold(String suffix) {
        return List.of(CozyHomeBlocks.byPath("iron_" + suffix), CozyHomeBlocks.byPath("gold_" + suffix));
    }
}
