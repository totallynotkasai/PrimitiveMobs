package net.daveyx0.primitivemobs.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.daveyx0.primitivemobs.PrimitiveMobs;
import net.daveyx0.primitivemobs.entity.monster.VoidEyeEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class VoidEyeModel extends EntityModel<VoidEyeEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(PrimitiveMobs.rl("void_eye"), "main");

    private final ModelPart root;
    private final ModelPart body1;
    private final ModelPart body2;
    private final ModelPart eye;

    public VoidEyeModel(ModelPart root) {
        this.root = root;
        this.body1 = root.getChild("body1");
        this.body2 = root.getChild("body2");
        this.eye = root.getChild("eye");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body1", CubeListBuilder.create().texOffs(0, 10).mirror().addBox(-4.5F, -4.5F, -4.5F, 9F, 9F, 9F),
                PartPose.offset(0F, 17F, 0F));
        root.addOrReplaceChild("body2", CubeListBuilder.create().texOffs(0, 28).mirror().addBox(-6.5F, -6.5F, -6.5F, 13F, 13F, 19F),
                PartPose.offset(0F, 17F, 0F));
        root.addOrReplaceChild("eye", CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-2.5F, -2.5F, -2.5F, 5F, 5F, 5F),
                PartPose.offset(0F, 17F, 0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(VoidEyeEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        body1.zRot = -ageInTicks * 0.02F;
        body2.zRot = ageInTicks * 0.02F;
        eye.yRot = netHeadYaw * Mth.DEG_TO_RAD;
        eye.xRot = headPitch * Mth.DEG_TO_RAD;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay, int color) {
        root.render(poseStack, consumer, packedLight, packedOverlay, color);
    }
}
