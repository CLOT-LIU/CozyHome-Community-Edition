package net.luckystudio.cozyhome.block.custom.telescope;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.luckystudio.cozyhome.CozyHomeMod;
import net.luckystudio.cozyhome.client.CozyHomeModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;

public class TelescopeBlockEntityRenderer implements BlockEntityRenderer<TelescopeBlockEntity> {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(CozyHomeMod.MOD_ID, "textures/entity/telescope_head.png");

    private final TelescopeModel model;

    public TelescopeBlockEntityRenderer(BlockEntityRendererProvider.Context ctx) {
        this.model = new TelescopeModel(ctx.bakeLayer(CozyHomeModelLayers.TELESCOPE));
    }

    @Override
    public void render(TelescopeBlockEntity entity, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        poseStack.pushPose();
        poseStack.translate(0.5, 2.5, 0.5);
        poseStack.mulPose(Axis.XP.rotationDegrees(180));
        poseStack.mulPose(Axis.YP.rotationDegrees(getRotationAngle(entity)));

        VertexConsumer vertexConsumer = bufferSource.getBuffer(RenderType.entityCutout(TEXTURE));
        this.model.setRotations(entity.getYaw(), entity.getPitch());
        this.model.renderToBuffer(poseStack, vertexConsumer, packedLight, packedOverlay, -1);

        poseStack.popPose();
    }

    private float getRotationAngle(TelescopeBlockEntity entity) {
        Direction facing = entity.getBlockState().getValue(TelescopeBlock.FACING);
        return switch (facing) {
            case NORTH -> 0;
            case SOUTH -> 180;
            case WEST -> -90;
            case EAST -> 90;
            default -> 0;
        };
    }
    /** 方块模型为空，本体由 BER 渲染且可能伸出单格，包围盒留出余量。 */
    @Override
    public net.minecraft.world.phys.AABB getRenderBoundingBox(TelescopeBlockEntity entity) {
        return new AABB(entity.getBlockPos()).inflate(1.0);
    }
}