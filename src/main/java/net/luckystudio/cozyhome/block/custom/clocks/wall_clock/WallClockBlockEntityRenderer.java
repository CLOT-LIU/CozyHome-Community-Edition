package net.luckystudio.cozyhome.block.custom.clocks.wall_clock;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.luckystudio.cozyhome.CozyHomeMod;
import net.luckystudio.cozyhome.block.util.ModProperties;
import net.luckystudio.cozyhome.client.CozyHomeModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;

import java.util.EnumMap;
import java.util.Map;

public class WallClockBlockEntityRenderer implements BlockEntityRenderer<WallClockBlockEntity> {

    private static final Map<WallClockBlock.ClockType, ResourceLocation> TEXTURES = new EnumMap<>(WallClockBlock.ClockType.class);

    static {
        for (WallClockBlock.ClockType type : WallClockBlock.ClockType.values()) {
            String name = type.name().toLowerCase();
            // OMINOUS 默认用 inactive 贴图
            String file = type == WallClockBlock.ClockType.OMINOUS
                    ? "ominous_wall_clock_inactive"
                    : name + "_wall_clock";
            TEXTURES.put(type, ResourceLocation.fromNamespaceAndPath(CozyHomeMod.MOD_ID, "textures/block/wall_clock/" + file + ".png"));
        }
    }

    public static RenderType getClockRenderLayer(WallClockBlock.ClockType type) {
        return RenderType.entityCutoutNoCullZOffset(TEXTURES.get(type));
    }

    private final WallClockModel model;

    public WallClockBlockEntityRenderer(BlockEntityRendererProvider.Context ctx) {
        this.model = new WallClockModel(ctx.bakeLayer(CozyHomeModelLayers.WALL_CLOCK));
    }

    @Override
    public void render(WallClockBlockEntity entity, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        BlockState blockState = entity.getBlockState();
        poseStack.pushPose();
        poseStack.translate(0.5, 1.5, 0.5);
        poseStack.mulPose(Axis.XP.rotationDegrees(180));
        poseStack.mulPose(Axis.YP.rotationDegrees(ModProperties.setSeatRotationFromFacing(blockState)));

        WallClockBlock.ClockType clockType = ((WallClockBlock) blockState.getBlock()).getClockType();

        float interpolatedHourAngle = Mth.lerp(partialTick, entity.lastHourHandAngle, entity.currentHourHandAngle);
        float interpolatedMinuteAngle = Mth.lerp(partialTick, entity.lastMinuteHandAngle, entity.currentMinuteHandAngle);

        this.model.setAngles(
                interpolatedHourAngle * ((float) Math.PI / 180.0f),
                interpolatedMinuteAngle * ((float) Math.PI / 180.0f)
        );

        VertexConsumer vertexConsumer = bufferSource.getBuffer(RenderType.entityCutoutNoCullZOffset(TEXTURES.get(clockType)));
        model.renderToBuffer(poseStack, vertexConsumer, packedLight, packedOverlay, 1.0f, 1.0f, 1.0f, 1.0f);
        poseStack.popPose();
    }

    @Override
    public int getViewDistance() {
        return 64;
    }
}
