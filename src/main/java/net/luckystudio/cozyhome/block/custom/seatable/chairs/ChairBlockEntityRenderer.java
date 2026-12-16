package net.luckystudio.cozyhome.block.custom.seatable.chairs;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.luckystudio.cozyhome.CozyHomeMod;
import net.luckystudio.cozyhome.block.custom.AbstractSeatBlock;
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

public class ChairBlockEntityRenderer implements BlockEntityRenderer<ChairBlockEntity> {

    private static final Map<ChairBlock.ChairType, ResourceLocation> CHAIR_TEXTURES = new EnumMap<>(ChairBlock.ChairType.class);

    static {
        for (ChairBlock.ChairType type : ChairBlock.ChairType.values()) {
            String name = type.name().toLowerCase();
            String file = type == ChairBlock.ChairType.OMINOUS ? "ominous_chair_inactive" : name + "_chair";
            CHAIR_TEXTURES.put(type, ResourceLocation.fromNamespaceAndPath(CozyHomeMod.MOD_ID, "textures/block/chair/" + file + ".png"));
        }
    }

    private final ModelPart chair;
    private final ModelPart cushion;

    public ChairBlockEntityRenderer(BlockEntityRendererProvider.Context ctx) {
        this.chair = ctx.bakeLayer(CozyHomeModelLayers.CHAIR);
        this.cushion = ctx.bakeLayer(CozyHomeModelLayers.CUSHION);
    }

    @Override
    public void render(ChairBlockEntity entity, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        poseStack.pushPose();
        handleSlide(entity, partialTick);
        BlockState blockState = entity.getBlockState();
        int rot = blockState.getValue(ChairBlock.ROTATION);
        if (canTuck(rot)) {
            applyTuckOffset(entity, rot, poseStack);
        } else {
            poseStack.translate(0.5, 1.5, 0.5);
        }
        poseStack.mulPose(Axis.XP.rotationDegrees(180));
        poseStack.mulPose(Axis.YP.rotationDegrees(ModProperties.setSeatRotationFromRotation(blockState)));

        ChairBlock.ChairType chairType = ((ChairBlock) blockState.getBlock()).getChairType();
        VertexConsumer chairConsumer = bufferSource.getBuffer(getChairRenderLayer(chairType, blockState));
        this.chair.render(poseStack, chairConsumer, packedLight, packedOverlay);

        if (!entity.isEmpty() && entity.getStack().getItem() instanceof CushionItem) {
            Item item = entity.getStack().getItem();
            int cushionColor = ModColorHandler.getStackColorArgb(entity.getStack());
            VertexConsumer cushionConsumer = bufferSource.getBuffer(getCushionRenderLayer(item));
            this.cushion.render(poseStack, cushionConsumer, packedLight, packedOverlay, cushionColor);
        }

        poseStack.popPose();
    }

    private static boolean canTuck(int rot) {
        return rot == 0 || rot == 4 || rot == 8 || rot == 12;
    }

    private static void handleSlide(ChairBlockEntity entity, float partialTick) {
        if (entity.getBlockState().getValue(ChairBlock.TUCKED)) {
            entity.currentOffset = Math.min(entity.currentOffset + 0.1f * partialTick, 0.625f);
        } else {
            entity.currentOffset = Math.max(entity.currentOffset - 0.1f * partialTick, 0.0f);
        }
    }

    private static void applyTuckOffset(ChairBlockEntity entity, int rot, PoseStack poseStack) {
        float offset = entity.currentOffset;
        switch (rot) {
            case 0 -> poseStack.translate(0.5, 1.5, 0.5 - offset);
            case 4 -> poseStack.translate(0.5 + offset, 1.5, 0.5);
            case 8 -> poseStack.translate(0.5, 1.5, 0.5 + offset);
            case 12 -> poseStack.translate(0.5 - offset, 1.5, 0.5);
            default -> poseStack.translate(0.5, 1.5, 0.5);
        }
    }

    public static RenderType getChairRenderLayer(ChairBlock.ChairType type, BlockState blockState) {
        ResourceLocation texture;
        if (type == ChairBlock.ChairType.OMINOUS) {
            texture = ResourceLocation.fromNamespaceAndPath(CozyHomeMod.MOD_ID, blockState.getValue(AbstractSeatBlock.TRIGGERED)
                    ? "textures/block/chair/ominous_chair_active.png"
                    : "textures/block/chair/ominous_chair_inactive.png");
        } else {
            texture = CHAIR_TEXTURES.get(type);
        }
        return RenderType.entityCutoutNoCullZOffset(texture);
    }

    public static RenderType getCushionRenderLayer(Item item) {
        ResourceLocation texture;
        if (item == CozyHomeItems.HAY_CUSHION.get()) {
            texture = ResourceLocation.fromNamespaceAndPath(CozyHomeMod.MOD_ID, "textures/block/cushion/hay_cushion.png");
        } else if (item == CozyHomeItems.TRADER_CUSHION.get()) {
            texture = ResourceLocation.fromNamespaceAndPath(CozyHomeMod.MOD_ID, "textures/block/cushion/trader_cushion.png");
        } else {
            texture = ResourceLocation.fromNamespaceAndPath(CozyHomeMod.MOD_ID, "textures/block/cushion/cushion.png");
        }
        return RenderType.entityCutoutNoCullZOffset(texture);
    }

    @Override
    public int getViewDistance() {
        return 64;
    }
    /** 方块模型为空，本体由 BER 渲染且可能伸出单格，包围盒留出余量。 */
    @Override
    public net.minecraft.world.phys.AABB getRenderBoundingBox(ChairBlockEntity entity) {
        return new AABB(entity.getBlockPos()).inflate(1.0);
    }
}