package net.luckystudio.cozyhome.block.custom.seatable.chairs;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;

/**
 * 椅子模型。1.20.1 的 CubeListBuilder.mirror() 就地生效且无法复位，
 * 混合镜像的分件拆成独立子件（与 Fabric 版 UV/几何完全一致）。
 */
public class ChairModel extends Model {
    private final ModelPart chair;
    private final ModelPart bbMain;

    public ChairModel(ModelPart root) {
        super(RenderType::entitySolid);
        this.chair = root.getChild("chair");
        this.bbMain = root.getChild("bb_main");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition chair = root.addOrReplaceChild("chair", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));

        PartDefinition back = chair.addOrReplaceChild("back", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, -10.0F, 4.0F, -0.1309F, 0.0F, 0.0F));
        back.addOrReplaceChild("back_a", CubeListBuilder.create()
                        .texOffs(28, 0).addBox(-6.0F, -16.0F, 1.0F, 12.0F, 16.0F, 0.0F, CubeDeformation.NONE)
                        .texOffs(0, 0).addBox(4.0F, -14.0F, 0.0F, 2.0F, 14.0F, 2.0F, CubeDeformation.NONE)
                        .texOffs(8, 0).addBox(4.0F, -14.0F, 0.0F, 2.0F, 14.0F, 2.0F, new CubeDeformation(0.25F)),
                PartPose.ZERO);
        back.addOrReplaceChild("back_b", CubeListBuilder.create().mirror()
                        .texOffs(0, 0).addBox(-6.0F, -14.0F, 0.0F, 2.0F, 14.0F, 2.0F, CubeDeformation.NONE)
                        .texOffs(8, 0).addBox(-6.0F, -14.0F, 0.0F, 2.0F, 14.0F, 2.0F, new CubeDeformation(0.25F)),
                PartPose.ZERO);

        PartDefinition seat = chair.addOrReplaceChild("seat", CubeListBuilder.create()
                        .texOffs(16, 16).addBox(-6.0F, 0.0F, -11.0F, 12.0F, 2.0F, 12.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, -10.0F, 5.0F));

        PartDefinition southEastLeg = seat.addOrReplaceChild("south_east_leg_outer_r1", CubeListBuilder.create(),
                PartPose.offsetAndRotation(-5.0F, 2.0F, 0.0F, 0.0436F, 0.0F, 0.0436F));
        southEastLeg.addOrReplaceChild("se_a", CubeListBuilder.create()
                        .texOffs(8, 16).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.25F)),
                PartPose.ZERO);
        southEastLeg.addOrReplaceChild("se_b", CubeListBuilder.create().mirror()
                        .texOffs(0, 16).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F, CubeDeformation.NONE),
                PartPose.ZERO);

        PartDefinition southWestLeg = seat.addOrReplaceChild("south_west_leg_outer_r1", CubeListBuilder.create(),
                PartPose.offsetAndRotation(5.0F, 2.0F, 0.0F, 0.0436F, 0.0F, -0.0436F));
        southWestLeg.addOrReplaceChild("sw_a", CubeListBuilder.create().mirror()
                        .texOffs(8, 16).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.25F)),
                PartPose.ZERO);
        southWestLeg.addOrReplaceChild("sw_b", CubeListBuilder.create()
                        .texOffs(0, 16).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F, CubeDeformation.NONE),
                PartPose.ZERO);

        seat.addOrReplaceChild("north_west_leg_outer_r1", CubeListBuilder.create().mirror()
                        .texOffs(8, 16).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.25F))
                        .texOffs(0, 16).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(5.0F, 2.0F, -10.0F, -0.0436F, -0.0019F, -0.0436F));

        seat.addOrReplaceChild("north_east_leg_outer_r1", CubeListBuilder.create()
                        .texOffs(8, 16).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.25F))
                        .texOffs(0, 16).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(-5.0F, 2.0F, -10.0F, -0.0436F, 0.0F, 0.0436F));

        PartDefinition bbMain = root.addOrReplaceChild("bb_main", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
        bbMain.addOrReplaceChild("west_cover_r1", CubeListBuilder.create()
                        .texOffs(20, 20).addBox(0.0F, 0.0F, -5.0F, 0.0F, 8.0F, 10.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(5.0F, -8.0F, 0.0F, 0.0F, 0.0F, -0.0436F));
        bbMain.addOrReplaceChild("east_cover_r1", CubeListBuilder.create()
                        .texOffs(20, 20).addBox(-10.0F, 0.0F, -5.0F, 0.0F, 8.0F, 10.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(5.0F, -8.0F, 0.0F, 0.0F, 0.0F, 0.0436F));
        bbMain.addOrReplaceChild("back_cover_r1", CubeListBuilder.create()
                        .texOffs(40, 30).addBox(-5.0F, 0.0F, 0.0F, 10.0F, 8.0F, 0.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(0.0F, -8.0F, 5.0F, 0.0436F, 0.0F, 0.0F));
        bbMain.addOrReplaceChild("front_cover_r1", CubeListBuilder.create()
                        .texOffs(0, 30).addBox(-5.0F, 0.0F, 0.0F, 10.0F, 8.0F, 0.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(0.0F, -8.0F, -5.0F, -0.0436F, 0.0F, 0.0F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay,
                               float red, float green, float blue, float alpha) {
        this.chair.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        this.bbMain.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
