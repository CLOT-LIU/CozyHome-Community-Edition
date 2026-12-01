package net.luckystudio.cozyhome.item.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.luckystudio.cozyhome.block.custom.clocks.wall_clock.WallClockBlock;
import net.luckystudio.cozyhome.block.custom.clocks.wall_clock.WallClockBlockEntityRenderer;
import net.luckystudio.cozyhome.client.CozyHomeModelLayers;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class WallClockItemRenderer extends BlockEntityWithoutLevelRenderer {

    private ModelPart wallClock;

    public WallClockItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext displayContext, PoseStack poseStack,
                             MultiBufferSource buffer, int packedLight, int packedOverlay) {
        if (this.wallClock == null) {
            this.wallClock = Minecraft.getInstance().getEntityModels().bakeLayer(CozyHomeModelLayers.WALL_CLOCK);
        }
        poseStack.pushPose();
        poseStack.translate(0.5, 1.5, 0.5);
        poseStack.mulPose(Axis.XP.rotationDegrees(180));

        Block block = Block.byItem(stack.getItem());
        BlockState blockState = block.defaultBlockState();
        WallClockBlock.ClockType clockType = ((WallClockBlock) blockState.getBlock()).getClockType();

        VertexConsumer consumer = buffer.getBuffer(WallClockBlockEntityRenderer.getClockRenderLayer(clockType));
        this.wallClock.render(poseStack, consumer, packedLight, packedOverlay);
        poseStack.popPose();
    }
}
