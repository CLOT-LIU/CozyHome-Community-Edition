package net.luckystudio.cozyhome.item.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.luckystudio.cozyhome.block.custom.seatable.sofas.SofaBlock;
import net.luckystudio.cozyhome.block.custom.seatable.sofas.SofaBlockEntityRenderer;
import net.luckystudio.cozyhome.client.CozyHomeModelLayers;
import net.luckystudio.cozyhome.util.ModColorHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class SofaItemRenderer extends BlockEntityWithoutLevelRenderer {

    private ModelPart sofa;

    public SofaItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext displayContext, PoseStack poseStack,
                             MultiBufferSource buffer, int packedLight, int packedOverlay) {
        if (this.sofa == null) {
            this.sofa = Minecraft.getInstance().getEntityModels().bakeLayer(CozyHomeModelLayers.SOFA);
        }
        poseStack.pushPose();
        int color = ModColorHandler.getStackColorArgb(stack);
        poseStack.translate(0.5, 1.125, 0.5);
        poseStack.mulPose(Axis.XP.rotationDegrees(180));
        poseStack.scale(0.85f, 0.85f, 0.85f);

        Block block = Block.byItem(stack.getItem());
        BlockState blockState = block.defaultBlockState();
        SofaBlock.SofaType sofaType = ((SofaBlock) blockState.getBlock()).getSofaType();

        VertexConsumer consumer = buffer.getBuffer(SofaBlockEntityRenderer.getSofaRenderLayer(sofaType));
        this.sofa.render(poseStack, consumer, packedLight, packedOverlay,
                ((color >> 16) & 0xFF) / 255.0F, ((color >> 8) & 0xFF) / 255.0F,
                (color & 0xFF) / 255.0F, ((color >>> 24) & 0xFF) / 255.0F);
        poseStack.popPose();
    }
}
