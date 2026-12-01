package net.luckystudio.cozyhome.block.util.enums;

import net.minecraft.util.StringRepresentable;

public enum TripleTallBlock implements StringRepresentable {
    TOP("top"),
    MIDDLE("middle"),
    BOTTOM("bottom");

    private final String name;

    TripleTallBlock(final String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }
}
