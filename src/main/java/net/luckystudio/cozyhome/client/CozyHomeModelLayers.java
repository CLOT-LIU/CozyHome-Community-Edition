package net.luckystudio.cozyhome.client;

import net.luckystudio.cozyhome.CozyHomeMod;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.ResourceLocation;

/** 自定义模型层注册表（对应 Fabric ModEntityModelLayers）。 */
public final class CozyHomeModelLayers {
    private CozyHomeModelLayers() {}

    public static final ModelLayerLocation TELESCOPE = main("telescope");
    public static final ModelLayerLocation SOFA = main("sofa");
    public static final ModelLayerLocation COUCH_CUSHION = main("couch_cushion");
    public static final ModelLayerLocation CHAIR = main("chair");
    public static final ModelLayerLocation CUSHION = main("cushion");
    public static final ModelLayerLocation SOFA_CUSHION = main("sofa_cushion");
    public static final ModelLayerLocation GRANDFATHER_CLOCK = main("grandfather_clock");
    public static final ModelLayerLocation WALL_CLOCK = main("wall_clock");
    public static final ModelLayerLocation BATHTUB_LIQUID = main("bathtub_liquid");

    private static ModelLayerLocation main(String id) {
        return new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(CozyHomeMod.MOD_ID, id), "main");
    }
}
