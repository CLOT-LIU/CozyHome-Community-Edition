package net.luckystudio.cozyhome.block.custom.clocks.grandfather_clock;

// Made with Blockbench 4.11.2 —— 移植自 Fabric Yarn 版，转换为 1.20.1 Mojmap 写法
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.RenderType;

public class GrandfatherClockModel extends Model {
    private final ModelPart main;
    private final ModelPart minHand;
    private final ModelPart hourHand;
    private final ModelPart pendulum;

    public GrandfatherClockModel(ModelPart root) {
        super(RenderType::entityCutoutNoCullZOffset);
        this.main = root.getChild("main");
        this.minHand = root.getChild("min_hand");
        this.hourHand = root.getChild("hour_hand");
        this.pendulum = root.getChild("pendulum");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition meshDefinition = new MeshDefinition();
        PartDefinition partDefinition = meshDefinition.getRoot();

        partDefinition.addOrReplaceChild("main", CubeListBuilder.create().texOffs(56, 95)
                        .addBox(-5.0F, -15.0F, 2.5F, 10.0F, 8.0F, 10.0F, new CubeDeformation(0.0F))
                        .texOffs(56, 73).addBox(-7.0F, -15.0F, 0.5F, 14.0F, 8.0F, 14.0F, new CubeDeformation(0.0F))
                        .texOffs(0, 0).addBox(-7.0F, -7.0F, 0.5F, 14.0F, 14.0F, 14.0F, new CubeDeformation(0.0F))
                        .texOffs(42, 11).addBox(-1.0F, -1.0F, -0.5F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                        .texOffs(0, 73).addBox(-7.0F, 7.0F, 0.5F, 14.0F, 28.0F, 14.0F, new CubeDeformation(0.0F))
                        .texOffs(27, 44).addBox(-6.0F, 7.0F, 12.5F, 12.0F, 28.0F, 1.0F, new CubeDeformation(0.0F))
                        .texOffs(53, 35).addBox(5.0F, 7.0F, 2.5F, 1.0F, 28.0F, 10.0F, new CubeDeformation(0.0F))
                        .texOffs(75, 35).addBox(-6.0F, 7.0F, 2.5F, 1.0F, 28.0F, 10.0F, new CubeDeformation(0.0F))
                        .texOffs(0, 44).addBox(-6.0F, 7.0F, 1.5F, 12.0F, 28.0F, 1.0F, new CubeDeformation(0.0F))
                        .texOffs(0, 28).addBox(-7.0F, 35.0F, 0.5F, 14.0F, 2.0F, 14.0F, new CubeDeformation(0.0F))
                        .texOffs(97, 45).addBox(-4.0F, 10.0F, 1.5F, 8.0F, 22.0F, 1.0F, new CubeDeformation(0.0F))
                        .texOffs(42, 0).addBox(-4.5F, -4.5F, 0.4F, 9.0F, 9.0F, 0.0F, new CubeDeformation(0.0F))
                        .texOffs(0, 9).addBox(-1.0F, -1.0F, -0.5F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                        .texOffs(68, 14).addBox(-1.0F, -1.0F, 0.5F, 2.0F, 2.0F, 4.0F, new CubeDeformation(0.0F))
                        .texOffs(78, 14).addBox(-1.0F, 3.0F, 6.5F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F))
                        .texOffs(68, 0).addBox(-3.0F, -3.0F, 4.5F, 6.0F, 6.0F, 6.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -13.0F, -7.5F));

        partDefinition.addOrReplaceChild("min_hand", CubeListBuilder.create().texOffs(48, 9)
                        .addBox(-0.5F, -4.5F, 0.0F, 1.0F, 5.0F, 0.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -13.0F, -7.5F));

        partDefinition.addOrReplaceChild("hour_hand", CubeListBuilder.create().texOffs(50, 10)
                        .addBox(-0.5F, -3.5F, 0.25F, 1.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -13.0F, -7.5F));

        partDefinition.addOrReplaceChild("pendulum", CubeListBuilder.create().texOffs(60, 0)
                        .addBox(-2.0F, 0.0F, 0.0F, 4.0F, 20.0F, 0.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -6.0F, 0.0F));

        return LayerDefinition.create(meshDefinition, 128, 128);
    }

    @Override
    public void renderToBuffer(PoseStack matrices, VertexConsumer vertices, int light, int overlay, float red, float green, float blue, float alpha) {
        main.render(matrices, vertices, light, overlay, red, green, blue, alpha);
        minHand.render(matrices, vertices, light, overlay, red, green, blue, alpha);
        hourHand.render(matrices, vertices, light, overlay, red, green, blue, alpha);
        pendulum.render(matrices, vertices, light, overlay, red, green, blue, alpha);
    }

    public void setAngles(float hourHandTurnAmount, float minuteHandTurnAmount, float pendulumSwingAmount) {
        this.minHand.zRot = minuteHandTurnAmount;
        this.hourHand.zRot = hourHandTurnAmount;
        this.pendulum.zRot = pendulumSwingAmount;
    }
}
