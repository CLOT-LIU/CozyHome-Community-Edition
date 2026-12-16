package net.luckystudio.cozyhome.item.custom;

import net.luckystudio.cozyhome.util.ModColorHandler;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.block.Block;

/**
 * 可染色方块物品：名称前拼接颜色名（对应 Fabric DyedBlockItem）。
 * 1.21 起染色数据存于 {@link DataComponents#DYED_COLOR} 组件，
 * 物品默认带该组件即可被原版染料配方识别。
 */
public class DyedBlockItem extends BlockItem {

    public DyedBlockItem(Block block, Properties properties) {
        super(block, properties.component(DataComponents.DYED_COLOR,
                new DyedItemColor(ModColorHandler.DEFAULT_CUSHION_RGB, true)));
    }

    @Override
    public Component getName(ItemStack stack) {
        return ModColorHandler.getColorName(ModColorHandler.getStackColorArgb(stack)).copy()
                .append(CommonComponents.SPACE)
                .append(super.getName(stack));
    }
}
