package net.luckystudio.cozyhome.block.custom.telescope;

// Made with Blockbench 4.12.4 —— 移植自 Fabric Yarn 版，转换为 1.20.1 Mojmap 写法
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.RenderType;

public class TelescopeModel extends Model {
    private final ModelPart holder;
    private final ModelPart head;

    public TelescopeModel(ModelPart root) {
        super(RenderType::entityCutout);
        this.holder = root.getChild("holder");
        this.head = this.holder.getChild("head");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition meshDefinition = new MeshDefinition();
        PartDefinition partDefinition = meshDefinition.getRoot();

        PartDefinition holder = partDefinition.addOrReplaceChild("holder", CubeListBuilder.create().texOffs(0, 29)
                        .addBox(-3.0F, -2.5F, -1.5F, 6.0F, 3.0F, 3.0F, new CubeDeformation(0.0F))
                        .texOffs(16, 19).addBox(-1.5F, 0.5F, -1.5F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 19.0F, 0.0F));

        holder.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 16)
                        .addBox(-1.5F, -5.5F, -10.2F, 3.0F, 3.0F, 10.0F, new CubeDeformation(0.0F))
                        .texOffs(0, 0).addBox(-2.5F, -6.5F, -0.3F, 5.0F, 5.0F, 11.0F, new CubeDeformation(0.0F))
                        .texOffs(21, -10).addBox(0.0F, -2.5F, -4.8F, 0.0F, 5.0F, 10.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 1.5F, -0.2F));

        return LayerDefinition.create(meshDefinition, 64, 64);
    }

    @Override
    public void renderToBuffer(PoseStack matrices, VertexConsumer vertices, int light, int overlay, float red, float green, float blue, float alpha) {
        this.holder.render(matrices, vertices, light, overlay, red, green, blue, alpha);
    }

    public void setRotations(float yaw, float pitch) {
        this.holder.yRot = (float) Math.toRadians(yaw);
        this.head.xRot = (float) Math.toRadians(pitch);
    }
}
