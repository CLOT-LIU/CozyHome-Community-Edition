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

/** 椅子坐垫模型。 */
public class CushionModel extends Model {
    private final ModelPart bbMain;

    public CushionModel(ModelPart root) {
        super(RenderType::entitySolid);
        this.bbMain = root.getChild("bb_main");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition bbMain = root.addOrReplaceChild("bb_main", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-5.0F, -11.0F, -5.0F, 10.0F, 1.0F, 10.0F, CubeDeformation.NONE)
                        .texOffs(-12, 11).addBox(-6.0F, -10.01F, -6.0F, 12.0F, 0.0F, 12.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 24.0F, 0.0F));

        bbMain.addOrReplaceChild("front_r1", CubeListBuilder.create()
                        .texOffs(0, 23).addBox(-6.0F, 0.0F, 0.0F, 12.0F, 10.0F, 0.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(0.0F, -10.0F, -6.0F, -0.0436F, 0.0F, 0.0F));
        bbMain.addOrReplaceChild("east_r1", CubeListBuilder.create()
                        .texOffs(0, 21).addBox(0.0F, 0.0F, -6.0F, 0.0F, 10.0F, 12.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(-6.0F, -10.0F, 0.0F, 0.0F, 0.0F, 0.0436F));
        bbMain.addOrReplaceChild("west_r1", CubeListBuilder.create()
                        .texOffs(0, 21).addBox(0.0F, 0.0F, -6.0F, 0.0F, 10.0F, 12.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(6.0F, -10.0F, 0.0F, 0.0F, 0.0F, -0.0436F));
        bbMain.addOrReplaceChild("south_r1", CubeListBuilder.create()
                        .texOffs(0, 43).addBox(-6.0F, 0.0F, 0.0F, 12.0F, 10.0F, 0.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(0.0F, -10.0F, 6.0F, 0.0436F, 0.0F, 0.0F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay,
                               float red, float green, float blue, float alpha) {
        this.bbMain.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
