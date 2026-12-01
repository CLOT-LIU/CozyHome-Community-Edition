package net.luckystudio.cozyhome.item.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.luckystudio.cozyhome.block.custom.seatable.chairs.ChairBlock;
import net.luckystudio.cozyhome.block.custom.seatable.chairs.ChairBlockEntityRenderer;
import net.luckystudio.cozyhome.client.CozyHomeModelLayers;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class ChairItemRenderer extends BlockEntityWithoutLevelRenderer {

    private ModelPart chair;

    public ChairItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext displayContext, PoseStack poseStack,
                             MultiBufferSource buffer, int packedLight, int packedOverlay) {
        if (this.chair == null) {
            this.chair = Minecraft.getInstance().getEntityModels().bakeLayer(CozyHomeModelLayers.CHAIR);
        }
        poseStack.pushPose();
        poseStack.translate(0.5, 1.125, 0.5);
        poseStack.mulPose(Axis.XP.rotationDegrees(180));
        poseStack.scale(0.85f, 0.85f, 0.85f);

        Block block = Block.byItem(stack.getItem());
        BlockState blockState = block.defaultBlockState();
        ChairBlock.ChairType chairType = ((ChairBlock) blockState.getBlock()).getChairType();

        VertexConsumer consumer = buffer.getBuffer(ChairBlockEntityRenderer.getChairRenderLayer(chairType, blockState));
        this.chair.render(poseStack, consumer, packedLight, packedOverlay);
        poseStack.popPose();
    }
}
