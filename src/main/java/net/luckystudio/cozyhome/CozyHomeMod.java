package net.luckystudio.cozyhome;

import com.mojang.logging.LogUtils;
import net.luckystudio.cozyhome.config.CozyHomeConfig;
import net.luckystudio.cozyhome.init.CozyHomeBlockEntities;
import net.luckystudio.cozyhome.init.CozyHomeBlocks;
import net.luckystudio.cozyhome.init.CozyHomeEntities;
import net.luckystudio.cozyhome.init.CozyHomeItems;
import net.luckystudio.cozyhome.init.CozyHomeMenus;
import net.luckystudio.cozyhome.init.CozyHomeSounds;
import net.luckystudio.cozyhome.init.CozyHomeTabs;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FireBlock;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

/**
 * Cozy Home —— Forge 1.20.1 入口。
 *
 * P0/P1 已完成：全部 DeferredRegister 与 Fabric 端 11 个功能模块均已迁移。
 * 当前收尾项见工作区根目录《移植收尾计划.md》。
 */
@Mod(CozyHomeMod.MOD_ID)
public class CozyHomeMod {

    public static final String MOD_ID = "cozyhome";
    public static final Logger LOGGER = LogUtils.getLogger();

    public CozyHomeMod(FMLJavaModLoadingContext context) {
        IEventBus modEventBus = context.getModEventBus();

        // 通用配置（config/cozyhome-common.toml）：染料直染开关
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, CozyHomeConfig.SPEC);

        // 注册顺序遵循 jar 反编译的 CozyHomeMod（net.mcreator.cozyhome.CozyHomeMod）：
        // SOUNDS / BLOCKS / BLOCK_ENTITIES / ITEMS / ENTITIES / TABS / MENUS
        CozyHomeSounds.REGISTRY.register(modEventBus);
        CozyHomeBlocks.REGISTRY.register(modEventBus);
        CozyHomeBlockEntities.REGISTRY.register(modEventBus);
        CozyHomeItems.REGISTRY.register(modEventBus);
        CozyHomeEntities.REGISTRY.register(modEventBus);
        CozyHomeTabs.REGISTRY.register(modEventBus);
        CozyHomeMenus.REGISTRY.register(modEventBus);

        modEventBus.addListener(this::commonSetup);
    }

    /** 可燃性注册（对应 Fabric FlammableBlockRegistry），须在 FireBlock 引导后 enqueueWork。
     *  仅前 9 种主世界木材变体（oak..bamboo）；椅子为 5/15，其余 5/20。 */
    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            FireBlock fire = (FireBlock) Blocks.FIRE;
            setFlammable(fire, CozyHomeBlocks.COUNTERS, 5, 20);
            setFlammable(fire, CozyHomeBlocks.STORAGE_COUNTERS, 5, 20);
            setFlammable(fire, CozyHomeBlocks.SINK_COUNTERS, 5, 20);
            setFlammable(fire, CozyHomeBlocks.TABLES, 5, 20);
            setFlammable(fire, CozyHomeBlocks.CHAIRS, 5, 15);
            setFlammable(fire, CozyHomeBlocks.WALL_CLOCKS, 5, 20);
            setFlammable(fire, CozyHomeBlocks.GRANDFATHER_CLOCKS, 5, 20);
            setFlammable(fire, CozyHomeBlocks.SOFAS, 5, 20);
            setFlammable(fire, CozyHomeBlocks.COUCHES, 5, 20);
            setFlammable(fire, CozyHomeBlocks.DESKS, 5, 20);
            setFlammable(fire, CozyHomeBlocks.DRAWERS, 5, 20);
            setFlammable(fire, CozyHomeBlocks.WALL_MIRRORS, 5, 20);
            setFlammable(fire, CozyHomeBlocks.LARGE_STUMPS, 5, 20);
        });
    }

    private static void setFlammable(FireBlock fire, java.util.List<net.minecraftforge.registries.RegistryObject<net.minecraft.world.level.block.Block>> family,
                                     int encouragement, int flammability) {
        for (int i = 0; i < CozyHomeBlocks.OVERWORLD_WOOD_COUNT; i++) {
            fire.setFlammable(family.get(i).get(), encouragement, flammability);
        }
    }
}
