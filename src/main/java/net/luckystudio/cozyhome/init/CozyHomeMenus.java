package net.luckystudio.cozyhome.init;
import net.minecraft.core.registries.Registries;

import net.luckystudio.cozyhome.CozyHomeMod;
import net.luckystudio.cozyhome.block.custom.counters.StorageCounterMenu;
import net.luckystudio.cozyhome.block.custom.drawers.DrawerMenu;
import net.luckystudio.cozyhome.block.custom.wall_mirrors.MirrorMenu;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class CozyHomeMenus {
    private CozyHomeMenus() {}

    public static final DeferredRegister<MenuType<?>> REGISTRY =
            DeferredRegister.create(Registries.MENU, CozyHomeMod.MOD_ID);

    public static final DeferredHolder<MenuType<?>, MenuType<DrawerMenu>> DRAWER_MENU = REGISTRY.register("drawer",
            () -> IMenuTypeExtension.create((windowId, inventory, data) -> new DrawerMenu(windowId, inventory)));

    public static final DeferredHolder<MenuType<?>, MenuType<StorageCounterMenu>> STORAGE_COUNTER_MENU =
            REGISTRY.register("storage_counter",
                    () -> IMenuTypeExtension.create((windowId, inventory, data) -> new StorageCounterMenu(windowId, inventory)));

    public static final DeferredHolder<MenuType<?>, MenuType<MirrorMenu>> MIRROR_MENU = REGISTRY.register("mirror",
            () -> IMenuTypeExtension.create((windowId, inventory, data) -> new MirrorMenu(windowId, inventory)));
}
