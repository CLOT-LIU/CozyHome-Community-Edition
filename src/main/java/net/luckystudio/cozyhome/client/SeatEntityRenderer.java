package net.luckystudio.cozyhome.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.luckystudio.cozyhome.CozyHomeMod;
import net.luckystudio.cozyhome.entity.custom.SeatEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

/**
 * 隐形座椅实体渲染器（对应 Fabric 版 SeatRenderer：渲染为空、不绘制任何内容）。
 *
 * 必须先注册：1.20.1 的 EntityRenderDispatcher 在渲染实体时不做空值检查，
 * 若 EntityType 没有对应渲染器会直接 NPE 并崩溃。椅子/沙发/长椅/浴缸/望远镜
 * 坐下时都会生成 SeatEntity，因此缺注册等于「一坐就崩」。
 */
public class SeatEntityRenderer extends EntityRenderer<SeatEntity> {

    /** 仅为满足接口返回值的有效纹理路径（该实体不参与实际渲染）。 */
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(CozyHomeMod.MOD_ID, "textures/block/cushion/cushion.png");

    public SeatEntityRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0f;
    }

    @Override
    public void render(SeatEntity entity, float entityYaw, float partialTicks, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight) {
        // 座椅实体本身不可见，不提交任何顶点。
    }

    @Override
    public ResourceLocation getTextureLocation(SeatEntity entity) {
        return TEXTURE;
    }
}
