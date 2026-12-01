package net.luckystudio.cozyhome.block.custom.wall_mirrors;

import net.luckystudio.cozyhome.init.CozyHomeMenus;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

/** 镜子界面：0 槽位，仅用于展示玩家形象（对应 jar 版 MirrorGUIMenu）。 */
public class MirrorMenu extends AbstractContainerMenu {

    public MirrorMenu(int windowId, Inventory inventory) {
        super(CozyHomeMenus.MIRROR_MENU.get(), windowId);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }
}
