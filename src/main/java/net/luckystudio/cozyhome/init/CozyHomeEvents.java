package net.luckystudio.cozyhome.init;

import net.luckystudio.cozyhome.CozyHomeMod;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.event.furnace.FurnaceFuelBurnTimeEvent;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;
import net.neoforged.neoforge.event.village.WandererTradesEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** 交易与燃料钩子（对应 Fabric 的 TradeOfferHelper / FuelRegistry）。 */
@EventBusSubscriber(modid = CozyHomeMod.MOD_ID, bus = EventBusSubscriber.Bus.GAME)
public final class CozyHomeEvents {

    private CozyHomeEvents() {}

    /** 制图师 5 级：26 绿宝石换望远镜。 */
    @SubscribeEvent
    public static void addVillagerTrades(VillagerTradesEvent event) {
        if (event.getType() == VillagerProfession.CARTOGRAPHER) {
            event.getTrades().get(5).add((entity, random) -> new MerchantOffer(
                    new ItemCost(Items.EMERALD, 26),
                    new ItemStack(CozyHomeBlocks.TELESCOPE.get(), 1),
                    2, 5, 0.5f));
        }
    }

    /** 流浪商人：6 绿宝石换商人坐垫。 */
    @SubscribeEvent
    public static void addWandererTrades(WandererTradesEvent event) {
        event.getGenericTrades().add((entity, random) -> new MerchantOffer(
                new ItemCost(Items.EMERALD, 6),
                new ItemStack(CozyHomeItems.TRADER_CUSHION.get(), 1),
                8, 5, 0.5f));
    }

    private static Map<Item, Integer> fuels;

    /** 燃料表（对应 Fabric ModFuels）：仅前 9 种主世界木材变体（oak..bamboo）。 */
    private static Map<Item, Integer> fuels() {
        if (fuels == null) {
            fuels = new HashMap<>();
            addFuels(fuels, CozyHomeBlocks.TABLES, 300);
            addFuels(fuels, CozyHomeBlocks.CHAIRS, 150);
            addFuels(fuels, CozyHomeBlocks.WALL_CLOCKS, 60);
            addFuels(fuels, CozyHomeBlocks.GRANDFATHER_CLOCKS, 900);
            addFuels(fuels, CozyHomeBlocks.SOFAS, 600);
            addFuels(fuels, CozyHomeBlocks.DESKS, 300);
            addFuels(fuels, CozyHomeBlocks.DRAWERS, 300);
            addFuels(fuels, CozyHomeBlocks.WALL_MIRRORS, 100);
            addFuels(fuels, CozyHomeBlocks.LARGE_STUMPS, 100);
        }
        return fuels;
    }

    private static void addFuels(Map<Item, Integer> map, List<DeferredHolder<Block, Block>> family, int burnTime) {
        for (int i = 0; i < CozyHomeBlocks.OVERWORLD_WOOD_COUNT; i++) {
            map.put(family.get(i).get().asItem(), burnTime);
        }
    }

    /** 燃料燃烧时间（ticks）。 */
    @SubscribeEvent
    public static void addFuels(FurnaceFuelBurnTimeEvent event) {
        Integer burnTime = fuels().get(event.getItemStack().getItem());
        if (burnTime != null) {
            event.setBurnTime(burnTime);
        }
    }
}
