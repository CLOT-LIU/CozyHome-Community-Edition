package net.luckystudio.cozyhome.block.util.interfaces;

/**
 * 可染色方块实体。1.20.1 没有 DYED_COLOR Data Component，
 * 染色结果以 RGB 整型存进方块实体 NBT 的 "Color" 键（-1 表示未染色）。
 */
public interface DyeableBlockEntity {

    /** 未染色标记。 */
    int NO_COLOR = -1;

    /** 返回 RGB 染色值，未染色返回 -1。 */
    int getDyeColor();

    void setDyeColor(int rgb);
}
