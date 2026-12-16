package net.luckystudio.cozyhome.item.custom;

import net.luckystudio.cozyhome.util.ModColorHandler;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.DyedItemColor;

import java.util.List;

/** 可染色坐垫：颜色存于 {@link DataComponents#DYED_COLOR} 组件（1.21 起取代物品 NBT）。 */
public class DyeableCushionItem extends CushionItem {

    public DyeableCushionItem(Properties properties) {
        super(properties.component(DataComponents.DYED_COLOR,
                new DyedItemColor(ModColorHandler.DEFAULT_CUSHION_RGB, true)));
    }

    @Override
    public Component getName(ItemStack stack) {
        Component colorName = ModColorHandler.getColorName(ModColorHandler.getStackColorArgb(stack));
        return Component.empty().append(colorName).append(" ").append(super.getName(stack));
    }

    @Override
    public void appendHoverText(ItemStack stack, net.minecraft.world.item.Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.cozyhome.dyeable").withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
