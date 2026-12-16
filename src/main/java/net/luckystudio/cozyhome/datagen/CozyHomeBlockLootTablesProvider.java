package net.luckystudio.cozyhome.datagen;

import net.luckystudio.cozyhome.block.custom.chandelier.ChandelierBlock;
import net.luckystudio.cozyhome.block.custom.clocks.grandfather_clock.GrandfatherClockBlock;
import net.luckystudio.cozyhome.block.custom.water_holding_blocks.bathtub.BathTubBlock;
import net.luckystudio.cozyhome.block.util.enums.DoubleLongPart;
import net.luckystudio.cozyhome.block.util.enums.TripleTallBlock;
import net.luckystudio.cozyhome.init.CozyHomeBlocks;
import net.minecraft.advancements.critereon.StatePropertiesPredicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.CopyComponentsFunction;
import net.minecraft.world.level.storage.loot.predicates.ExplosionCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.nbt.ContextNbtProvider;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Function;

public class CozyHomeBlockLootTablesProvider extends BlockLootSubProvider {
    private static final List<List<DeferredHolder<Block, Block>>> SIMPLE_FAMILIES = List.of(
            CozyHomeBlocks.COUNTERS, CozyHomeBlocks.STORAGE_COUNTERS, CozyHomeBlocks.SINK_COUNTERS,
            CozyHomeBlocks.TABLES, CozyHomeBlocks.CHAIRS, CozyHomeBlocks.WALL_CLOCKS,
            CozyHomeBlocks.DESKS, CozyHomeBlocks.DRAWERS, CozyHomeBlocks.WALL_MIRRORS,
            CozyHomeBlocks.SINKS, CozyHomeBlocks.FOUNTAINS, CozyHomeBlocks.FOUNTAIN_SPOUTS,
            CozyHomeBlocks.CHIMNEYS, CozyHomeBlocks.LARGE_STUMPS);

    private static final List<List<DeferredHolder<Block, Block>>> ALL_FAMILIES = List.of(
            CozyHomeBlocks.COUNTERS, CozyHomeBlocks.STORAGE_COUNTERS, CozyHomeBlocks.SINK_COUNTERS,
            CozyHomeBlocks.TABLES, CozyHomeBlocks.CHAIRS, CozyHomeBlocks.WALL_CLOCKS,
            CozyHomeBlocks.DESKS, CozyHomeBlocks.DRAWERS, CozyHomeBlocks.WALL_MIRRORS,
            CozyHomeBlocks.SINKS, CozyHomeBlocks.FOUNTAINS, CozyHomeBlocks.FOUNTAIN_SPOUTS,
            CozyHomeBlocks.CHIMNEYS, CozyHomeBlocks.COUCHES, CozyHomeBlocks.SOFAS,
            CozyHomeBlocks.LAMPS, CozyHomeBlocks.GRANDFATHER_CLOCKS, CozyHomeBlocks.BATHTUBS,
            CozyHomeBlocks.LARGE_STUMPS);

    public CozyHomeBlockLootTablesProvider(HolderLookup.Provider registries) {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
    }

    @Override
    protected void generate() {
        SIMPLE_FAMILIES.forEach(this::dropAll);
        dropSelf(CozyHomeBlocks.TELESCOPE.get());
        add(CozyHomeBlocks.SPRUCE_CHANDELIER.get(), this::createChandelierDrop);
        dropSelf(CozyHomeBlocks.DYE_VAT.get());
        dropSelf(CozyHomeBlocks.MANGROVE_LANTERN.get());
        dropSelf(CozyHomeBlocks.byPath("ominous_lamp").get());

        addAll(CozyHomeBlocks.COUCHES, this::createColorDrop);
        addAll(CozyHomeBlocks.SOFAS, this::createColorDrop);
        CozyHomeBlocks.LAMPS.subList(0, 14).forEach(block -> add(block.get(), this::createColorDrop));

        CozyHomeBlocks.GRANDFATHER_CLOCKS.forEach(block -> add(block.get(), this::createGrandfatherClockDrop));
        CozyHomeBlocks.BATHTUBS.forEach(block -> add(block.get(), this::createBathtubDrop));
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        List<Block> blocks = new ArrayList<>();
        ALL_FAMILIES.forEach(family -> family.forEach(block -> blocks.add(block.get())));
        blocks.add(CozyHomeBlocks.TELESCOPE.get());
        blocks.add(CozyHomeBlocks.SPRUCE_CHANDELIER.get());
        blocks.add(CozyHomeBlocks.DYE_VAT.get());
        blocks.add(CozyHomeBlocks.MANGROVE_LANTERN.get());
        return blocks;
    }

    private void dropAll(List<DeferredHolder<Block, Block>> blocks) {
        blocks.forEach(block -> dropSelf(block.get()));
    }

    private void addAll(List<DeferredHolder<Block, Block>> blocks, Function<Block, LootTable.Builder> builder) {
        blocks.forEach(block -> add(block.get(), builder.apply(block.get())));
    }

    private LootTable.Builder createColorDrop(Block block) {
        return LootTable.lootTable().withPool(LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1.0F))
                .when(ExplosionCondition.survivesExplosion())
                .add(LootItem.lootTableItem(block).apply(
                        CopyComponentsFunction.copyComponents(CopyComponentsFunction.Source.BLOCK_ENTITY)
                                .include(DataComponents.DYED_COLOR))));
    }

    private LootTable.Builder createGrandfatherClockDrop(Block block) {
        LootItemCondition.Builder condition = LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                .setProperties(StatePropertiesPredicate.Builder.properties()
                        .hasProperty(GrandfatherClockBlock.TRIPLE_TALL_BLOCK, TripleTallBlock.BOTTOM));
        return createPartDrop(block, condition);
    }

    /** 两格高吊灯只由下半掉落：破坏任一半时另一半会连带移除，不加条件会掉两份。 */
    private LootTable.Builder createChandelierDrop(Block block) {
        LootItemCondition.Builder condition = LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                .setProperties(StatePropertiesPredicate.Builder.properties()
                        .hasProperty(ChandelierBlock.HALF, Half.BOTTOM));
        return createPartDrop(block, condition);
    }

    private LootTable.Builder createBathtubDrop(Block block) {        LootItemCondition.Builder condition = LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                .setProperties(StatePropertiesPredicate.Builder.properties()
                        .hasProperty(BathTubBlock.PART, DoubleLongPart.FRONT));
        return createPartDrop(block, condition);
    }

    private LootTable.Builder createPartDrop(Block block, LootItemCondition.Builder condition) {
        return LootTable.lootTable().withPool(LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1.0F))
                .when(ExplosionCondition.survivesExplosion())
                .add(LootItem.lootTableItem(block).when(condition)));
    }
}
