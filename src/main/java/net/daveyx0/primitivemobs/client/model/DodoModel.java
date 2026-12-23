package net.daveyx0.primitivemobs.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.daveyx0.primitivemobs.PrimitiveMobs;
import net.daveyx0.primitivemobs.entity.passive.DodoEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class DodoModel extends EntityModel<DodoEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(PrimitiveMobs.rl("dodo"), "main");

    private final ModelPart body;
    private final ModelPart neck;
    private final ModelPart beak;
    private final ModelPart wing1;
    private final ModelPart wing2;
    private final ModelPart leg1;
    private final ModelPart leg2;
    private final ModelPart feet1;
    private final ModelPart feet2;
    private final ModelPart tail;

    public DodoModel(ModelPart root) {
        this.body = root.getChild("body");
        this.neck = root.getChild("neck");
        this.beak = root.getChild("beak");
        this.wing1 = root.getChild("wing1");
        this.wing2 = root.getChild("wing2");
        this.leg1 = root.getChild("leg1");
        this.leg2 = root.getChild("leg2");
        this.feet1 = root.getChild("feet1");
        this.feet2 = root.getChild("feet2");
        this.tail = root.getChild("tail");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 12).addBox(-4F, -4F, -6F, 8F, 8F, 12F),
                PartPose.offsetAndRotation(0F, 16F, 0F, -0.1919862F, 0F, 0F));
        root.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(29, 0).mirror().addBox(-2F, -10F, -3F, 4F, 10F, 4F),
                PartPose.offsetAndRotation(0F, 16F, -6F, -0.2443461F, 0F, 0F));
        root.addOrReplaceChild("beak", CubeListBuilder.create().texOffs(14, 0).mirror().addBox(-1F, -10F, -3F, 2F, 3F, 5F),
                PartPose.offsetAndRotation(0F, 16F, -6F, 0.2792527F, 0F, 0F));
        root.addOrReplaceChild("wing1", CubeListBuilder.create().texOffs(0, 14).mirror().addBox(0F, 0F, 0F, 1F, 5F, 5F),
                PartPose.offsetAndRotation(4F, 12F, -3F, -0.1919862F, 0F, 0F));
        root.addOrReplaceChild("wing2", CubeListBuilder.create().texOffs(28, 14).mirror().addBox(-1F, 0F, 0F, 1F, 5F, 5F),
                PartPose.offsetAndRotation(-4F, 12F, -3F, -0.1919862F, 0F, 0F));
        root.addOrReplaceChild("leg1", CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-0.5F, 0F, 0F, 1F, 4F, 1F),
                PartPose.offset(2F, 20F, 0F));
        root.addOrReplaceChild("leg2", CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-0.5F, 0F, 0F, 1F, 4F, 1F),
                PartPose.offset(-2F, 20F, 0F));
        root.addOrReplaceChild("feet1", CubeListBuilder.create().texOffs(1, 8).mirror().addBox(-1.5F, 3F, -2F, 3F, 1F, 3F),
                PartPose.offset(2F, 20F, 0F));
        root.addOrReplaceChild("feet2", CubeListBuilder.create().texOffs(1, 8).mirror().addBox(-1.5F, 3F, -2F, 3F, 1F, 3F),
                PartPose.offset(-2F, 20F, 0F));
        root.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(4, 0).mirror().addBox(-1F, -1F, 0F, 2F, 2F, 3F),
                PartPose.offset(0F, 13F, 5F));
        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public void setupAnim(DodoEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.neck.xRot = headPitch * Mth.DEG_TO_RAD * 0.8F - 0.2443461F;
        this.neck.yRot = netHeadYaw * Mth.DEG_TO_RAD * 0.8F;
        this.beak.xRot = headPitch * Mth.DEG_TO_RAD * 0.8F + 0.2792527F;
        this.beak.yRot = netHeadYaw * Mth.DEG_TO_RAD * 0.8F;
        this.leg2.xRot = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
        this.leg1.xRot = Mth.cos(limbSwing * 0.6662F + Mth.PI) * 1.4F * limbSwingAmount;
        this.feet1.xRot = this.leg1.xRot;
        this.feet2.xRot = this.leg2.xRot;
        float flap = (Mth.sin(entity.flap * 0.6F) + 1.0F) * entity.flapSpeed;
        this.wing2.zRot = flap;
        this.wing1.zRot = -flap;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay, int color) {
        if (this.young) {
            poseStack.pushPose();
            poseStack.translate(0.0F, 5.0F / 16.0F, 2.0F / 16.0F);
            neck.render(poseStack, consumer, packedLight, packedOverlay, color);
            beak.render(poseStack, consumer, packedLight, packedOverlay, color);
            poseStack.popPose();
            poseStack.pushPose();
            poseStack.scale(0.5F, 0.5F, 0.5F);
            poseStack.translate(0.0F, 1.5F, 0.0F);
            renderBody(poseStack, consumer, packedLight, packedOverlay, color);
            poseStack.popPose();
        } else {
            renderBody(poseStack, consumer, packedLight, packedOverlay, color);
            neck.render(poseStack, consumer, packedLight, packedOverlay, color);
            beak.render(poseStack, consumer, packedLight, packedOverlay, color);
        }
    }

    private void renderBody(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay, int color) {
        body.render(poseStack, consumer, packedLight, packedOverlay, color);
        wing1.render(poseStack, consumer, packedLight, packedOverlay, color);
        wing2.render(poseStack, consumer, packedLight, packedOverlay, color);
        leg1.render(poseStack, consumer, packedLight, packedOverlay, color);
        leg2.render(poseStack, consumer, packedLight, packedOverlay, color);
        feet1.render(poseStack, consumer, packedLight, packedOverlay, color);
        feet2.render(poseStack, consumer, packedLight, packedOverlay, color);
        tail.render(poseStack, consumer, packedLight, packedOverlay, color);
    }
}
