package net.luckystudio.cozyhome.block.util.enums;

import net.minecraft.util.StringRepresentable;

public enum AllSidesConnectingBlock implements StringRepresentable {
    SINGLE("single"),
    CORNER("corner"),
    CORNER_PIECE("corner_piece"),
    DOUBLE("double"),
    INNER_CORNER("inner_corner"),
    MIDDLE("middle"),
    SIDE("side");

    private final String name;

    AllSidesConnectingBlock(final String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return this.name;
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }
}
