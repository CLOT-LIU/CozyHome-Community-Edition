package net.luckystudio.cozyhome.block.custom.clocks.grandfather_clock;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.luckystudio.cozyhome.CozyHomeMod;
import net.luckystudio.cozyhome.block.util.ModProperties;
import net.luckystudio.cozyhome.block.util.enums.TripleTallBlock;
import net.luckystudio.cozyhome.client.CozyHomeModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import java.util.EnumMap;
import java.util.Map;

public class GrandfatherClockBlockEntityRenderer implements BlockEntityRenderer<GrandfatherClockBlockEntity> {

    private static final Map<GrandfatherClockBlock.GrandfatherClockType, ResourceLocation> TEXTURES = new EnumMap<>(GrandfatherClockBlock.GrandfatherClockType.class);

    static {
        for (GrandfatherClockBlock.GrandfatherClockType type : GrandfatherClockBlock.GrandfatherClockType.values()) {
            String name = type.name().toLowerCase();
            String file = type == GrandfatherClockBlock.GrandfatherClockType.OMINOUS
                    ? "ominous_grandfather_clock_inactive"
                    : name + "_grandfather_clock";
            TEXTURES.put(type, ResourceLocation.fromNamespaceAndPath(CozyHomeMod.MOD_ID, "textures/block/grandfather_clock/" + file + ".png"));
        }
    }

    private final GrandfatherClockModel model;

    public GrandfatherClockBlockEntityRenderer(BlockEntityRendererProvider.Context ctx) {
        this.model = new GrandfatherClockModel(ctx.bakeLayer(CozyHomeModelLayers.GRANDFATHER_CLOCK));
    }

    /**
     * 必须走"全局方块实体"渲染路径。
     *
     * 落地钟的方块模型是空模型，钟体只在 TOP 那一格的 BER 里向下渲染约 2.6 格，
     * 而 TOP 与 BOTTOM 之间隔着 2 格 —— 它们在 1.20.1 里属于不同的 chunk section（16×16×16）。
     * LevelRenderer 的主渲染循环只遍历 renderChunksInFrustum 内的 section，
     * 再取该 section CompiledChunk 的 renderableBlockEntities（RebuildTask.handleBlockEntity 里
     * 按 renderer.shouldRenderOffScreen() 分流）。于是玩家贴近钟体朝下看时，
     * TOP 所在 section 一旦出了视锥，整个钟体就不会被提交渲染，只剩选择框（来自 VoxelShape，独立绘制）。
     *
     * 返回 true 后该 BE 在编译 section 时被放进 globalBlockEntities，
     * LevelRenderer 每帧单独遍历这个集合，只做 getRenderBoundingBox 的视锥判断
     * （Forge 默认 INFINITE_EXTENT_AABB，且 Frustum.isVisible 对它是特判直接放行），
     * 不再受 section 剔除影响。距离仍由 BlockEntityRenderDispatcher 的 shouldRender + getViewDistance 限制。
     */
    @Override
    public boolean shouldRenderOffScreen(GrandfatherClockBlockEntity entity) {
        return true;
    }

    /**
     * 钟体只在 TOP 那一格的 BER 里向下渲染，模型实测纵跨约 y-3.39 ~ y+0.67（相对 TOP 方块原点），
     * 即覆盖 BOTTOM/MIDDLE/TOP 三层并略微伸出。默认的渲染包围盒覆盖不到这部分，
     * 这里按模型实际尺寸给盒，避免模型超出格子时被整体剔除。
     */
    @Override
    public net.minecraft.world.phys.AABB getRenderBoundingBox(GrandfatherClockBlockEntity entity) {
        net.minecraft.core.BlockPos pos = entity.getBlockPos();
        return new net.minecraft.world.phys.AABB(pos.getX(), pos.getY() - 3, pos.getZ(),
                pos.getX() + 1, pos.getY() + 1, pos.getZ() + 1).inflate(0.5);
    }

    @Override
    public void render(GrandfatherClockBlockEntity entity, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        BlockState blockState = entity.getBlockState();
        if (blockState.getValue(GrandfatherClockBlock.TRIPLE_TALL_BLOCK) != TripleTallBlock.TOP) {
            return;
        }
        poseStack.pushPose();
        poseStack.translate(0.5, -0.5, 0.5);
        poseStack.mulPose(Axis.XP.rotationDegrees(180));
        poseStack.mulPose(Axis.YP.rotationDegrees(ModProperties.setSeatRotationFromRotation(blockState)));

        GrandfatherClockBlock.GrandfatherClockType clockType = ((GrandfatherClockBlock) blockState.getBlock()).getGrandfatherClockType();

        float interpolatedHourAngle = Mth.lerp(partialTick, entity.lastHourHandAngle, entity.currentHourHandAngle);
        float interpolatedMinuteAngle = Mth.lerp(partialTick, entity.lastMinuteHandAngle, entity.currentMinuteHandAngle);
        float interpolatedPendulumAngle = Mth.lerp(partialTick, entity.lastPendulumAngle, entity.currentPendulumAngle);

        this.model.setAngles(
                interpolatedHourAngle * ((float) Math.PI / 180.0f),
                interpolatedMinuteAngle * ((float) Math.PI / 180.0f),
                interpolatedPendulumAngle * ((float) Math.PI / 180.0f)
        );

        VertexConsumer vertexConsumer = bufferSource.getBuffer(getRenderType(clockType, blockState));
        model.renderToBuffer(poseStack, vertexConsumer, packedLight, packedOverlay, -1);
        poseStack.popPose();
    }

    public static RenderType getRenderType(GrandfatherClockBlock.GrandfatherClockType type, BlockState blockState) {
        ResourceLocation identifier;
        if (type == GrandfatherClockBlock.GrandfatherClockType.OMINOUS) {
            identifier = blockState.getValue(BlockStateProperties.TRIGGERED)
                    ? ResourceLocation.fromNamespaceAndPath(CozyHomeMod.MOD_ID, "textures/block/grandfather_clock/ominous_grandfather_clock_active.png")
                    : ResourceLocation.fromNamespaceAndPath(CozyHomeMod.MOD_ID, "textures/block/grandfather_clock/ominous_grandfather_clock_inactive.png");
        } else {
            identifier = TEXTURES.get(type);
        }
        return RenderType.entityCutoutNoCullZOffset(identifier);
    }

    @Override
    public int getViewDistance() {
        return 64;
    }
}
