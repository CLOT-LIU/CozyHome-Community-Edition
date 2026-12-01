package net.luckystudio.cozyhome.block.custom.counters;

import net.luckystudio.cozyhome.init.CozyHomeMenus;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class StorageCounterMenu extends AbstractContainerMenu {

    private final Container container;

    public StorageCounterMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(24));
    }

    public StorageCounterMenu(int containerId, Inventory playerInventory, Container container) {
        super(CozyHomeMenus.STORAGE_COUNTER_MENU.get(), containerId);
        checkContainerSize(container, 24);
        this.container = container;
        container.startOpen(playerInventory.player);

        int leftPadding = 8;

        // 容器：3 行 × 8 列，第 4 格之后向右错开一格
        for (int m = 0; m < 3; ++m) {
            for (int l = 0; l < 8; ++l) {
                int x = l <= 3 ? leftPadding + l * 18 : (leftPadding + 18) + l * 18;
                int y = 17 + m * 18;
                this.addSlot(new Slot(container, l + m * 8, x, y));
            }
        }
        // 玩家背包
        for (int m = 0; m < 3; ++m) {
            for (int l = 0; l < 9; ++l) {
                this.addSlot(new Slot(playerInventory, l + m * 9 + 9, 8 + l * 18, 84 + m * 18));
            }
        }
        // 快捷栏
        for (int m = 0; m < 9; ++m) {
            this.addSlot(new Slot(playerInventory, m, 8 + m * 18, 142));
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return this.container.stillValid(player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack newStack = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack original = slot.getItem();
            newStack = original.copy();
            if (index < this.container.getContainerSize()) {
                if (!this.moveItemStackTo(original, this.container.getContainerSize(), this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItemStackTo(original, 0, this.container.getContainerSize(), false)) {
                return ItemStack.EMPTY;
            }

            if (original.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }
        return newStack;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        this.container.stopOpen(player);
    }

    public Container getContainer() {
        return this.container;
    }
}
