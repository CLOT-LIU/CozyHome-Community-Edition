package net.luckystudio.cozyhome.item.custom;

import net.luckystudio.cozyhome.util.ModColorHandler;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeableLeatherItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

/**
 * 可染色方块物品：名称前拼接颜色名（对应 Fabric DyedBlockItem）。
 * 1.20.1 没有 Fabric 的 #minecraft:dyeable 标签，等价做法是实现 DyeableLeatherItem，
 * 其默认读写与本项目相同的 display.color NBT，使原版染料配方对这些物品生效。
 */
public class DyedBlockItem extends BlockItem implements DyeableLeatherItem {

    public DyedBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public Component getName(ItemStack stack) {
        CompoundTag display = stack.getTagElement("display");
        int argb = display != null && display.contains("color", Tag.TAG_ANY_NUMERIC)
                ? 0xFF000000 | display.getInt("color")
                : -393218;
        return ModColorHandler.getColorName(argb).copy()
                .append(CommonComponents.SPACE)
                .append(super.getName(stack));
    }
}
