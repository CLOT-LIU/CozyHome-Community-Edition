package net.luckystudio.cozyhome.init;

import net.luckystudio.cozyhome.CozyHomeMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.List;

/** 创造模式标签页。 */
public final class CozyHomeTabs {
    private CozyHomeTabs() {}

    public static final DeferredRegister<CreativeModeTab> REGISTRY =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, CozyHomeMod.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> COZYHOME = REGISTRY.register("cozyhome",
            () -> CreativeModeTab.builder()
                    .icon(() -> new ItemStack(CozyHomeBlocks.CHAIRS.get(0).get()))
                    .title(Component.translatable("itemgroup.cozyhome.cozyhome"))
                    .displayItems((parameters, output) -> {
                        acceptAll(output, CozyHomeBlocks.COUNTERS);
                        acceptAll(output, CozyHomeBlocks.STORAGE_COUNTERS);
                        acceptAll(output, CozyHomeBlocks.SINK_COUNTERS);
                        acceptAll(output, CozyHomeBlocks.TABLES);
                        acceptAll(output, CozyHomeBlocks.CHAIRS);
                        acceptAll(output, CozyHomeBlocks.WALL_CLOCKS);
                        acceptAll(output, CozyHomeBlocks.GRANDFATHER_CLOCKS);
                        acceptAll(output, CozyHomeBlocks.LAMPS);
                        acceptAll(output, CozyHomeBlocks.SOFAS);
                        acceptAll(output, CozyHomeBlocks.COUCHES);
                        acceptAll(output, CozyHomeBlocks.DESKS);
                        acceptAll(output, CozyHomeBlocks.DRAWERS);
                        acceptAll(output, CozyHomeBlocks.WALL_MIRRORS);
                        acceptAll(output, CozyHomeBlocks.SINKS);
                        acceptAll(output, CozyHomeBlocks.BATHTUBS);
                        acceptAll(output, CozyHomeBlocks.FOUNTAINS);
                        acceptAll(output, CozyHomeBlocks.FOUNTAIN_SPOUTS);
                        acceptAll(output, CozyHomeBlocks.LARGE_STUMPS);
                        acceptAll(output, CozyHomeBlocks.CHIMNEYS);
                        output.accept(CozyHomeBlocks.TELESCOPE.get());
                        output.accept(CozyHomeBlocks.SPRUCE_CHANDELIER.get());
                        output.accept(CozyHomeBlocks.DYE_VAT.get());
                        output.accept(CozyHomeBlocks.MANGROVE_LANTERN.get());
                        output.accept(CozyHomeItems.PAINT_BRUSH.get());
                        output.accept(CozyHomeItems.CUSHION.get());
                        output.accept(CozyHomeItems.HAY_CUSHION.get());
                        output.accept(CozyHomeItems.TRADER_CUSHION.get());
                    })
                    .build());

    private static void acceptAll(CreativeModeTab.Output output, List<DeferredHolder<Block, Block>> family) {
        for (DeferredHolder<Block, Block> block : family) {
            output.accept(block.get());
        }
    }
}
