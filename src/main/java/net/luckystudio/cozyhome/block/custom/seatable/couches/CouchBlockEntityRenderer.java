package net.luckystudio.cozyhome.block.custom.seatable.couches;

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

/** 长椅渲染器：长椅本体走 JSON 方块模型，这里只渲染坐垫（对应 Fabric CouchBlockEntityRenderer）。 */
public class CouchBlockEntityRenderer implements BlockEntityRenderer<CouchBlockEntity> {

    private final ModelPart cushion;

    public CouchBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.cushion = context.bakeLayer(CozyHomeModelLayers.COUCH_CUSHION);
    }

    @Override
    public void render(CouchBlockEntity entity, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        poseStack.pushPose();

        poseStack.translate(0.5, 1.5, 0.5);
        poseStack.mulPose(Axis.XP.rotationDegrees(180));
        poseStack.mulPose(Axis.YP.rotationDegrees(ModProperties.setSeatRotationFromShape(entity.getBlockState()) + 180));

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

    private static ResourceLocation getCushionTexture(Item item) {
        if (item == CozyHomeItems.HAY_CUSHION.get()) {
            return ResourceLocation.fromNamespaceAndPath(CozyHomeMod.MOD_ID, "textures/block/cushion/hay_cushion.png");
        }
        if (item == CozyHomeItems.TRADER_CUSHION.get()) {
            return ResourceLocation.fromNamespaceAndPath(CozyHomeMod.MOD_ID, "textures/block/cushion/trader_cushion.png");
        }
        return ResourceLocation.fromNamespaceAndPath(CozyHomeMod.MOD_ID, "textures/block/cushion/cushion.png");
    }
}
