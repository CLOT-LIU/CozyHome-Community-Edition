package net.luckystudio.cozyhome.block.custom.seatable.sofas;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.luckystudio.cozyhome.CozyHomeMod;
import net.luckystudio.cozyhome.block.util.ModProperties;
import net.luckystudio.cozyhome.client.CozyHomeModelLayers;
import net.luckystudio.cozyhome.init.CozyHomeItems;
import net.luckystudio.cozyhome.item.custom.CushionItem;
import net.luckystudio.cozyhome.util.ModColorHandler;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.state.BlockState;

import java.util.EnumMap;
import java.util.Map;

public class SofaBlockEntityRenderer implements BlockEntityRenderer<SofaBlockEntity> {

    private static final Map<SofaBlock.SofaType, ResourceLocation> SOFA_TEXTURES = new EnumMap<>(SofaBlock.SofaType.class);

    static {
        SOFA_TEXTURES.put(SofaBlock.SofaType.OAK, texture("oak_sofa"));
        SOFA_TEXTURES.put(SofaBlock.SofaType.SPRUCE, texture("spruce_sofa"));
        SOFA_TEXTURES.put(SofaBlock.SofaType.BIRCH, texture("birch_sofa"));
        SOFA_TEXTURES.put(SofaBlock.SofaType.JUNGLE, texture("jungle_sofa"));
        SOFA_TEXTURES.put(SofaBlock.SofaType.ACACIA, texture("acacia_sofa"));
        SOFA_TEXTURES.put(SofaBlock.SofaType.DARK_OAK, texture("dark_oak_sofa"));
        SOFA_TEXTURES.put(SofaBlock.SofaType.MANGROVE, texture("mangrove_sofa"));
        SOFA_TEXTURES.put(SofaBlock.SofaType.CHERRY, texture("cherry_sofa"));
        SOFA_TEXTURES.put(SofaBlock.SofaType.BAMBOO, texture("bamboo_sofa"));
        SOFA_TEXTURES.put(SofaBlock.SofaType.CRIMSON, texture("crimson_sofa"));
        SOFA_TEXTURES.put(SofaBlock.SofaType.WARPED, texture("warped_sofa"));
        SOFA_TEXTURES.put(SofaBlock.SofaType.PRINCESS, texture("princess_sofa"));
        SOFA_TEXTURES.put(SofaBlock.SofaType.IRON, texture("iron_sofa"));
        SOFA_TEXTURES.put(SofaBlock.SofaType.GLASS, texture("glass_sofa"));
        SOFA_TEXTURES.put(SofaBlock.SofaType.UNDEAD, texture("undead_sofa"));
        SOFA_TEXTURES.put(SofaBlock.SofaType.OMINOUS, texture("ominous_sofa_inactive"));
    }

    private final ModelPart sofa;
    private final ModelPart cushion;

    public SofaBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.sofa = context.bakeLayer(CozyHomeModelLayers.SOFA);
        this.cushion = context.bakeLayer(CozyHomeModelLayers.SOFA_CUSHION);
    }

    @Override
    public void render(SofaBlockEntity entity, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        poseStack.pushPose();

        int color = ModColorHandler.getBlockColor(entity, -17170434);

        poseStack.translate(0.5, 1.5, 0.5);
        poseStack.mulPose(Axis.XP.rotationDegrees(180));
        poseStack.mulPose(Axis.YP.rotationDegrees(ModProperties.setSeatRotationFromRotation(entity.getBlockState())));

        BlockState blockState = entity.getBlockState();
        SofaBlock.SofaType sofaType = ((SofaBlock) blockState.getBlock()).getSofaType();
        ResourceLocation sofaTexture = SOFA_TEXTURES.get(sofaType);

        // 框架部分不染色
        VertexConsumer frameConsumer = bufferSource.getBuffer(RenderType.entityCutoutNoCullZOffset(sofaTexture));
        this.sofa.getChild("frame").render(poseStack, frameConsumer, packedLight, packedOverlay);

        // 可染色部分
        VertexConsumer dyeableConsumer = bufferSource.getBuffer(RenderType.entityCutout(sofaTexture));
        this.sofa.getChild("dyeable").render(poseStack, dyeableConsumer, packedLight, packedOverlay,
                ((color >> 16) & 0xFF) / 255.0F, ((color >> 8) & 0xFF) / 255.0F, (color & 0xFF) / 255.0F,
                ((color >>> 24) & 0xFF) / 255.0F);

        // 坐垫
        if (!entity.isEmpty() && entity.getStack().getItem() instanceof CushionItem) {
            Item item = entity.getStack().getItem();
            int cushionColor = ModColorHandler.getStackColorArgb(entity.getStack());
            VertexConsumer cushionConsumer = bufferSource.getBuffer(RenderType.entityCutoutNoCullZOffset(getCushionTexture(item)));
            this.cushion.render(poseStack, cushionConsumer, packedLight, packedOverlay,
                    ((cushionColor >> 16) & 0xFF) / 255.0F, ((cushionColor >> 8) & 0xFF) / 255.0F,
                    (cushionColor & 0xFF) / 255.0F, ((cushionColor >>> 24) & 0xFF) / 255.0F);
        }

        poseStack.popPose();
    }

    public static RenderType getSofaRenderLayer(SofaBlock.SofaType type) {
        return RenderType.entityCutoutNoCullZOffset(SOFA_TEXTURES.get(type));
    }

    private static ResourceLocation getCushionTexture(Item item) {
        if (item == CozyHomeItems.HAY_CUSHION.get()) {
            return ResourceLocation.fromNamespaceAndPath(CozyHomeMod.MOD_ID, "textures/block/cushion/hay_cushion.png");
        }
        if (item == CozyHomeItems.TRADER_CUSHION.get()) {
            return ResourceLocation.fromNamespaceAndPath(CozyHomeMod.MOD_ID, "textures/block/cushion/trader_cushion.png");
        }
        return ResourceLocation.fromNamespaceAndPath(CozyHomeMod.MOD_ID, "textures/block/cushion/cushion.png");
    }

    private static ResourceLocation texture(String name) {
        return ResourceLocation.fromNamespaceAndPath(CozyHomeMod.MOD_ID, "textures/block/sofa/" + name + ".png");
    }
}
