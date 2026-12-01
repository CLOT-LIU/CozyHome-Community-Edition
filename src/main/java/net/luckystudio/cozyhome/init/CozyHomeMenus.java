package net.luckystudio.cozyhome.init;

import net.luckystudio.cozyhome.CozyHomeMod;
import net.luckystudio.cozyhome.block.custom.counters.StorageCounterMenu;
import net.luckystudio.cozyhome.block.custom.drawers.DrawerMenu;
import net.luckystudio.cozyhome.block.custom.wall_mirrors.MirrorMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class CozyHomeMenus {
    private CozyHomeMenus() {}

    public static final DeferredRegister<MenuType<?>> REGISTRY =
            DeferredRegister.create(ForgeRegistries.MENU_TYPES, CozyHomeMod.MOD_ID);

    public static final RegistryObject<MenuType<DrawerMenu>> DRAWER_MENU = REGISTRY.register("drawer",
            () -> IForgeMenuType.create((windowId, inventory, data) -> new DrawerMenu(windowId, inventory)));

    public static final RegistryObject<MenuType<StorageCounterMenu>> STORAGE_COUNTER_MENU =
            REGISTRY.register("storage_counter",
                    () -> IForgeMenuType.create((windowId, inventory, data) -> new StorageCounterMenu(windowId, inventory)));

    public static final RegistryObject<MenuType<MirrorMenu>> MIRROR_MENU = REGISTRY.register("mirror",
            () -> IForgeMenuType.create((windowId, inventory, data) -> new MirrorMenu(windowId, inventory)));
}
