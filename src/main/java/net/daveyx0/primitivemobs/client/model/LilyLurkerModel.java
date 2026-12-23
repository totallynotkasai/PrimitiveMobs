package net.daveyx0.primitivemobs.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.daveyx0.primitivemobs.PrimitiveMobs;
import net.daveyx0.primitivemobs.entity.monster.LilyLurkerEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class LilyLurkerModel extends EntityModel<LilyLurkerEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(PrimitiveMobs.rl("lily_lurker"), "main");

    private final ModelPart root;
    private final ModelPart fin1, fin2, fin3, fin4;
    private final ModelPart root1, root2;

    public LilyLurkerModel(ModelPart root) {
        this.root = root;
        this.fin1 = root.getChild("fin1");
        this.fin2 = root.getChild("fin2");
        this.fin3 = root.getChild("fin3");
        this.fin4 = root.getChild("fin4");
        this.root1 = root.getChild("root1");
        this.root2 = root.getChild("root2");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body1", CubeListBuilder.create().texOffs(28, 0).mirror().addBox(-4F, 0F, -5F, 8F, 4F, 10F),
                PartPose.offset(0F, 20F, 0F));
        root.addOrReplaceChild("fin1", CubeListBuilder.create().texOffs(0, 0).mirror().addBox(0F, 0F, -1.5F, 6F, 1F, 3F),
                PartPose.offsetAndRotation(3F, 22F, -1F, 0F, -0.6806784F, 0F));
        root.addOrReplaceChild("fin2", CubeListBuilder.create().texOffs(0, 0).mirror().addBox(0F, 0F, -1.5F, 6F, 1F, 3F),
                PartPose.offsetAndRotation(-3F, 22F, -1F, 0F, -2.460914F, 0F));
        root.addOrReplaceChild("body2", CubeListBuilder.create().texOffs(0, 10).mirror().addBox(-3F, -1F, 0F, 6F, 3F, 2F),
                PartPose.offset(0F, 22F, 5F));
        root.addOrReplaceChild("fin3", CubeListBuilder.create().texOffs(0, 4).mirror().addBox(0F, 0F, 0F, 2F, 1F, 5F),
                PartPose.offsetAndRotation(0F, 22F, 7F, 0F, 0.4712389F, 0F));
        root.addOrReplaceChild("fin4", CubeListBuilder.create().texOffs(0, 4).mirror().addBox(-2F, 0F, 0F, 2F, 1F, 5F),
                PartPose.offsetAndRotation(0F, 22F, 7F, 0F, -0.4712389F, 0F));
        root.addOrReplaceChild("root1", CubeListBuilder.create().texOffs(18, 0).mirror().addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F),
                PartPose.offsetAndRotation(0F, 21F, -2F, -0.6981317F, 0F, 0F));
        root.addOrReplaceChild("root2", CubeListBuilder.create().texOffs(18, 0).mirror().addBox(-0.5F, -4F, -0.5F, 1F, 5F, 1F),
                PartPose.offsetAndRotation(0F, 16.5F, 1F, 0.3316126F, 0F, 0F));
        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public void setupAnim(LilyLurkerEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        float swim = Mth.cos(limbSwing * 1.3324F + Mth.PI) * 0.6F * limbSwingAmount;
        fin1.yRot = swim - 0.6806784F;
        fin2.yRot = -swim - 2.460914F;
        fin3.xRot = swim;
        fin4.xRot = swim;
        root1.visible = entity.isCamouflaged();
        root2.visible = entity.isCamouflaged();
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay, int color) {
        root.render(poseStack, consumer, packedLight, packedOverlay, color);
    }
}
