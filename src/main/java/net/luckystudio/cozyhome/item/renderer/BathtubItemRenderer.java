package net.luckystudio.cozyhome.item.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.luckystudio.cozyhome.block.custom.water_holding_blocks.bathtub.BathTubBlock;
import net.luckystudio.cozyhome.block.util.enums.DoubleLongPart;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;

public class BathtubItemRenderer extends BlockEntityWithoutLevelRenderer {

    public BathtubItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext displayContext, PoseStack poseStack,
                             MultiBufferSource buffer, int packedLight, int packedOverlay) {
        poseStack.pushPose();

        Block block = Block.byItem(stack.getItem());
        BlockState frontState = block.defaultBlockState()
                .setValue(BathTubBlock.FACING, Direction.SOUTH)
                .setValue(BathTubBlock.PART, DoubleLongPart.FRONT);
        BlockState backState = block.defaultBlockState()
                .setValue(BathTubBlock.FACING, Direction.SOUTH)
                .setValue(BathTubBlock.PART, DoubleLongPart.BACK);

        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(
                backState, poseStack, buffer, packedLight, packedOverlay, ModelData.EMPTY, null);

        poseStack.translate(0, 0, -1);

        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(
                frontState, poseStack, buffer, packedLight, packedOverlay, ModelData.EMPTY, null);

        poseStack.popPose();
    }
}
