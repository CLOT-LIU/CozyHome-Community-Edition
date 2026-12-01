package net.luckystudio.cozyhome.block.custom.seatable.sofas;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;

/**
 * 沙发模型（对应 Fabric SofaModel，128x128）。
 * 注意 1.20.1 的 CubeListBuilder.mirror() 是就地生效且不可复位，
 * 所以镜像盒子全部拆成独立子部件，保证 UV 与 Fabric 完全一致。
 */
public class SofaModel extends Model {

    private final ModelPart dyeable;
    private final ModelPart frame;

    public SofaModel(ModelPart root) {
        super(RenderType::entityCutout);
        this.dyeable = root.getChild("dyeable");
        this.frame = root.getChild("frame");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition dyeable = root.addOrReplaceChild("dyeable",
                CubeListBuilder.create().texOffs(48, 0)
                        .addBox(-7.0F, -3.0F, -16.0F, 14.0F, 1.0F, 13.0F),
                PartPose.offset(0.0F, 19.0F, 7.0F));

        dyeable.addOrReplaceChild("left_arm_r1",
                CubeListBuilder.create().texOffs(44, 14)
                        .addBox(-3.0F, -5.0F, -9.0F, 6.0F, 6.0F, 18.0F),
                PartPose.offsetAndRotation(9.0F, -5.0F, -8.0F, 0.0F, 0.0F, 0.2618F));

        dyeable.addOrReplaceChild("right_arm_r1",
                CubeListBuilder.create().texOffs(44, 14).mirror()
                        .addBox(-3.0F, -5.0F, -9.0F, 6.0F, 6.0F, 18.0F),
                PartPose.offsetAndRotation(-9.0F, -5.0F, -8.0F, 0.0F, 0.0F, -0.2618F));

        dyeable.addOrReplaceChild("head_r1",
                CubeListBuilder.create().texOffs(0, 0)
                        .addBox(-8.0F, -26.5F, -4.5F, 16.0F, 8.0F, 8.0F)
                        .texOffs(0, 16)
                        .addBox(-8.0F, -18.5F, -2.5F, 16.0F, 21.0F, 6.0F),
                PartPose.offsetAndRotation(0.0F, -0.5F, -0.5F, -0.1309F, 0.0F, 0.0F));

        PartDefinition frame = root.addOrReplaceChild("frame",
                CubeListBuilder.create(),
                PartPose.offset(17.0F, 24.0F, 0.0F));

        frame.addOrReplaceChild("left_leg",
                CubeListBuilder.create().texOffs(54, 38).mirror()
                        .addBox(-27.0F, -10.0F, -9.0F, 3.0F, 8.0F, 16.0F),
                PartPose.ZERO);
        frame.addOrReplaceChild("right_leg",
                CubeListBuilder.create().texOffs(54, 38)
                        .addBox(-10.0F, -10.0F, -9.0F, 3.0F, 8.0F, 16.0F),
                PartPose.ZERO);
        frame.addOrReplaceChild("left_foot_back",
                CubeListBuilder.create().texOffs(0, 0).mirror()
                        .addBox(-24.0F, -2.0F, -7.0F, 2.0F, 2.0F, 2.0F),
                PartPose.ZERO);
        frame.addOrReplaceChild("right_foot_back",
                CubeListBuilder.create().texOffs(0, 0)
                        .addBox(-12.0F, -2.0F, -7.0F, 2.0F, 2.0F, 2.0F),
                PartPose.ZERO);
        frame.addOrReplaceChild("right_foot_front",
                CubeListBuilder.create().texOffs(0, 0)
                        .addBox(-12.0F, -2.0F, 5.0F, 2.0F, 2.0F, 2.0F),
                PartPose.ZERO);
        frame.addOrReplaceChild("left_foot_front",
                CubeListBuilder.create().texOffs(0, 0).mirror()
                        .addBox(-24.0F, -2.0F, 5.0F, 2.0F, 2.0F, 2.0F),
                PartPose.ZERO);
        frame.addOrReplaceChild("base",
                CubeListBuilder.create().texOffs(0, 43)
                        .addBox(-24.0F, -7.0F, -9.0F, 14.0F, 5.0F, 13.0F),
                PartPose.ZERO);
        frame.addOrReplaceChild("cube_r1",
                CubeListBuilder.create().texOffs(0, 61)
                        .addBox(-8.0F, 2.5F, -2.5F, 16.0F, 1.0F, 6.0F),
                PartPose.offsetAndRotation(-17.0F, -5.5F, 6.5F, -0.1309F, 0.0F, 0.0F));

        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay,
                               float red, float green, float blue, float alpha) {
        this.dyeable.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        this.frame.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
