package net.luckystudio.cozyhome.util;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Component;

public class ModScreenTexts {

    private static final ChatFormatting ENTRIES = ChatFormatting.BLUE;

    public static MutableComponent entry() {
        return Component.literal(" ").withStyle(ENTRIES);
    }
}
