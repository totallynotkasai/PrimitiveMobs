package net.daveyx0.primitivemobs.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.daveyx0.primitivemobs.PrimitiveMobs;
import net.daveyx0.primitivemobs.entity.passive.FilchLizardEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class FilchLizardModel extends EntityModel<FilchLizardEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(PrimitiveMobs.rl("filch_lizard"), "main");

    private final ModelPart body;
    private final ModelPart tail;
    private final ModelPart leg1, leg2, leg3, leg4;
    private final ModelPart foldHead, foldFilch1, foldFilch2;
    private final ModelPart head;
    private boolean holdingLoot;

    public FilchLizardModel(ModelPart root) {
        this.body = root.getChild("body");
        this.tail = root.getChild("tail");
        this.leg1 = root.getChild("leg1");
        this.leg2 = root.getChild("leg2");
        this.leg3 = root.getChild("leg3");
        this.leg4 = root.getChild("leg4");
        this.foldHead = root.getChild("fold_head");
        this.foldFilch1 = root.getChild("fold_filch1");
        this.foldFilch2 = root.getChild("fold_filch2");
        this.head = root.getChild("head");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 6).addBox(-2F, -1.5F, -6F, 4F, 3F, 12F), PartPose.offset(0F, 21F, 0F));
        root.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(32, 9).addBox(-1F, -0.5F, 0F, 2F, 2F, 10F), PartPose.offset(0F, 21F, 6F));
        root.addOrReplaceChild("leg1", CubeListBuilder.create().texOffs(16, 0).addBox(0F, -0.5F, -0.5F, 4F, 1F, 1F), PartPose.offset(2F, 22F, -4F));
        root.addOrReplaceChild("leg2", CubeListBuilder.create().texOffs(16, 3).addBox(-4F, -0.5F, -0.5F, 4F, 1F, 1F), PartPose.offset(-2F, 22F, -4F));
        root.addOrReplaceChild("leg3", CubeListBuilder.create().texOffs(16, 0).addBox(0F, -0.5F, -0.5F, 4F, 1F, 1F), PartPose.offset(2F, 22F, 5F));
        root.addOrReplaceChild("leg4", CubeListBuilder.create().texOffs(16, 3).addBox(-4F, -0.5F, -0.5F, 4F, 1F, 1F), PartPose.offset(-2F, 22F, 5F));

        root.addOrReplaceChild("fold_head", CubeListBuilder.create().texOffs(0, 0).addBox(-2F, -0.5F, -4F, 4F, 2F, 4F), PartPose.offset(0F, 21F, -6F));
        root.addOrReplaceChild("fold_filch1", CubeListBuilder.create().texOffs(0, 22).addBox(1F, -1.5F, 0F, 1F, 3F, 6F), PartPose.offsetAndRotation(0F, 21F, -6F, 0F, 0.0349066F, 0F));
        root.addOrReplaceChild("fold_filch2", CubeListBuilder.create().texOffs(14, 22).addBox(-2F, -1.5F, 0F, 1F, 3F, 6F), PartPose.offsetAndRotation(0F, 21F, -6F, 0F, -0.0349066F, 0F));

        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-2F, -2.5F, -4F, 4F, 2F, 4F), PartPose.offset(0F, 12F, -1F));
        head.addOrReplaceChild("filch1", CubeListBuilder.create().texOffs(0, 22).addBox(0F, -2.5F, 2.5F, 1F, 3F, 6F), PartPose.rotation(0.3665191F, 1.570796F, -0.296706F));
        head.addOrReplaceChild("filch2", CubeListBuilder.create().texOffs(14, 22).addBox(-1F, -2.5F, 2.5F, 1F, 3F, 6F), PartPose.rotation(0.3665191F, -1.570796F, 0.296706F));
        head.addOrReplaceChild("filch3", CubeListBuilder.create().texOffs(0, 22).addBox(-0.5F, -2.5F, 2F, 1F, 3F, 6F), PartPose.rotation(0F, 1.570796F, -0.2617994F));
        head.addOrReplaceChild("filch4", CubeListBuilder.create().texOffs(14, 22).addBox(-0.5F, -2.5F, 2F, 1F, 3F, 6F), PartPose.rotation(0F, -1.570796F, 0.2617994F));
        head.addOrReplaceChild("filch5", CubeListBuilder.create().texOffs(0, 22).addBox(-1F, -2.5F, 1.5F, 1F, 3F, 6F), PartPose.rotation(-0.3839724F, 1.570796F, -0.2617994F));
        head.addOrReplaceChild("filch6", CubeListBuilder.create().texOffs(14, 22).addBox(0F, -2.5F, 1.5F, 1F, 3F, 6F), PartPose.rotation(-0.4014257F, -1.570796F, 0.2617994F));
        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public void setupAnim(FilchLizardEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.holdingLoot = !entity.getMainHandItem().isEmpty();
        float walk = Mth.cos(limbSwing * 1.3324F + Mth.PI) * 0.6F * limbSwingAmount;
        if (holdingLoot) {
            leg1.setPos(-2F, 13F, -1F); leg1.setRotation(0F, 1.047198F, 0.6981317F);
            leg2.setPos(2F, 13F, -1F); leg2.setRotation(0F, -1.047198F, -0.6981317F);
            leg3.setPos(2F, 20F, 5F); leg3.setRotation(0F, 0F, 1.396263F);
            leg4.setPos(-2F, 20F, 5F); leg4.setRotation(0F, 0F, -1.396263F);
            body.setPos(0F, 16F, 2F); body.setRotation(-0.9948377F, 0F, 0F);
            tail.setPos(0F, 20F, 6F); tail.setRotation(0.6806784F, 0F, 0F);
            head.xRot = headPitch * Mth.DEG_TO_RAD;
            head.yRot = netHeadYaw * Mth.DEG_TO_RAD;
        } else {
            leg1.setPos(2F, 22F, -4F); leg1.setRotation(0F, walk, 0.3839724F);
            leg2.setPos(-2F, 22F, -4F); leg2.setRotation(0F, -walk, -0.3839724F);
            leg3.setPos(2F, 22F, 5F); leg3.setRotation(0F, 0F, 0.3839724F);
            leg4.setPos(-2F, 22F, 5F); leg4.setRotation(0F, 0F, -0.3839724F);
            body.setPos(0F, 21F, 0F); body.setRotation(0F, 0F, 0F);
            tail.setPos(0F, 21F, 6F); tail.setRotation(0F, 0F, 0F);
            foldHead.xRot = headPitch * Mth.DEG_TO_RAD;
            foldHead.yRot = netHeadYaw * Mth.DEG_TO_RAD;
        }
        leg3.yRot = walk;
        leg4.yRot = walk;
        tail.yRot = -Mth.cos(limbSwing * 1.3324F + Mth.PI) * 0.2F * limbSwingAmount;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay, int color) {
        if (holdingLoot) {
            head.render(poseStack, consumer, packedLight, packedOverlay, color);
        } else {
            foldHead.render(poseStack, consumer, packedLight, packedOverlay, color);
            foldFilch1.render(poseStack, consumer, packedLight, packedOverlay, color);
            foldFilch2.render(poseStack, consumer, packedLight, packedOverlay, color);
        }
        body.render(poseStack, consumer, packedLight, packedOverlay, color);
        tail.render(poseStack, consumer, packedLight, packedOverlay, color);
        leg1.render(poseStack, consumer, packedLight, packedOverlay, color);
        leg2.render(poseStack, consumer, packedLight, packedOverlay, color);
        leg3.render(poseStack, consumer, packedLight, packedOverlay, color);
        leg4.render(poseStack, consumer, packedLight, packedOverlay, color);
    }
}
