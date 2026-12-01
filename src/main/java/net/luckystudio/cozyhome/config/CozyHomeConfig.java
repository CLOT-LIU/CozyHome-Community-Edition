package net.luckystudio.cozyhome.config;

import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.ForgeConfigSpec;

/**
 * Cozy Home 通用配置（COMMON），文件位置：config/cozyhome-common.toml。
 *
 * 染料直染默认只在创造模式生效；生存模式默认必须用刷子上色
 * （右键可染色方块，副手持染料即上色并消耗 1 个）。
 * 整合包作者可把 allowSurvivalDirectDye 改为 true，恢复“生存手持染料直接上色”的手感。
 */
public final class CozyHomeConfig {

    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    public static final ForgeConfigSpec.BooleanValue ALLOW_CREATIVE_DIRECT_DYE = BUILDER
            .comment("Allow direct dyeing of dyeable blocks (sofa, couch, chair cushion, lamp) with a dye item in creative mode.",
                    "Default: true")
            .define("coloring.allowCreativeDirectDye", true);

    public static final ForgeConfigSpec.BooleanValue ALLOW_SURVIVAL_DIRECT_DYE = BUILDER
            .comment("Allow direct dyeing of dyeable blocks with a dye item in survival mode.",
                    "When false, survival players must use the Paint Brush instead (right-click a dyeable block with dye in the other hand).",
                    "Default: false")
            .define("coloring.allowSurvivalDirectDye", false);

    public static final ForgeConfigSpec SPEC = BUILDER.build();

    private CozyHomeConfig() {
    }

    /** 染料直染判定：创造模式看 allowCreativeDirectDye，其它情况看 allowSurvivalDirectDye。 */
    public static boolean allowDirectDye(Player player) {
        return player.isCreative() ? ALLOW_CREATIVE_DIRECT_DYE.get() : ALLOW_SURVIVAL_DIRECT_DYE.get();
    }
}
