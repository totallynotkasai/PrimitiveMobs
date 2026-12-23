package net.daveyx0.primitivemobs.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.daveyx0.primitivemobs.PrimitiveMobs;
import net.daveyx0.primitivemobs.entity.monster.HarpyEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class HarpyModel extends EntityModel<HarpyEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(PrimitiveMobs.rl("harpy"), "main");

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart wingLeft, wingRight;
    private final ModelPart legLeft, legRight, legLeftOverlay, legRightOverlay;

    public HarpyModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.wingLeft = root.getChild("wing_left");
        this.wingRight = root.getChild("wing_right");
        this.legLeft = root.getChild("leg_left");
        this.legRight = root.getChild("leg_right");
        this.legLeftOverlay = root.getChild("leg_left_overlay");
        this.legRightOverlay = root.getChild("leg_right_overlay");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 16).mirror().addBox(-4F, -6F, -3F, 10F, 14F, 8F),
                PartPose.offsetAndRotation(-1F, 10F, -2F, 0.2443461F, 0F, 0F));
        root.addOrReplaceChild("leg_left_overlay", CubeListBuilder.create().texOffs(20, 38).mirror().addBox(-2.5F, -2F, -2.5F, 5F, 6F, 5F),
                PartPose.offset(3F, 18F, 0F));
        root.addOrReplaceChild("leg_right_overlay", CubeListBuilder.create().texOffs(0, 38).mirror().addBox(-2.5F, -2F, -2.5F, 5F, 6F, 5F),
                PartPose.offset(-3F, 18F, 0F));
        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-4F, -4F, -8F, 8F, 8F, 8F),
                PartPose.offset(0F, 7F, -4F));
        root.addOrReplaceChild("wing_left", CubeListBuilder.create().texOffs(44, 38).mirror().addBox(0F, 0F, -2F, 1F, 14F, 8F),
                PartPose.offsetAndRotation(5F, 5F, -4F, 0.2443461F, 0F, 0F));
        root.addOrReplaceChild("wing_right", CubeListBuilder.create().texOffs(44, 16).mirror().addBox(-1F, 0F, -2F, 1F, 14F, 8F),
                PartPose.offsetAndRotation(-5F, 5F, -4F, 0.2443461F, 0F, 0F));
        root.addOrReplaceChild("leg_right", CubeListBuilder.create().texOffs(0, 49).mirror().addBox(-2F, 1F, -2F, 4F, 5F, 4F),
                PartPose.offset(-3F, 18F, 0F));
        root.addOrReplaceChild("leg_left", CubeListBuilder.create().texOffs(16, 49).mirror().addBox(-2F, 1F, -2F, 4F, 5F, 4F),
                PartPose.offset(3F, 18F, 0F));
        root.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(32, 0).mirror().addBox(-4F, 0F, 0F, 8F, 10F, 1F),
                PartPose.offsetAndRotation(0F, 17F, 3F, 1.047198F, 0F, 0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(HarpyEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        head.xRot = headPitch * Mth.DEG_TO_RAD;
        head.yRot = netHeadYaw * Mth.DEG_TO_RAD;
        float flap = Mth.sin(ageInTicks * 0.6F) * 0.85F;
        wingLeft.zRot = -0.6F - flap;
        wingRight.zRot = 0.6F + flap;
        if (!entity.onGround()) {
            legLeft.xRot = 0.7F;
            legRight.xRot = 0.7F;
        } else {
            legLeft.xRot = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
            legRight.xRot = Mth.cos(limbSwing * 0.6662F + Mth.PI) * 1.4F * limbSwingAmount;
        }
        legLeftOverlay.xRot = legLeft.xRot;
        legRightOverlay.xRot = legRight.xRot;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay, int color) {
        root.render(poseStack, consumer, packedLight, packedOverlay, color);
    }
}
