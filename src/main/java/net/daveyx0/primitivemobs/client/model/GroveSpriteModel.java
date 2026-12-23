package net.daveyx0.primitivemobs.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.daveyx0.primitivemobs.PrimitiveMobs;
import net.daveyx0.primitivemobs.entity.passive.GroveSpriteEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class GroveSpriteModel extends EntityModel<GroveSpriteEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(PrimitiveMobs.rl("grovesprite"), "main");

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart rightArm, leftArm, rightLeg, leftLeg;

    public GroveSpriteModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-3F, -6F, -3F, 6F, 6F, 6F),
                PartPose.offset(0F, 13F, 0F));
        head.addOrReplaceChild("headwear", CubeListBuilder.create().texOffs(24, 0).addBox(-3F, -6F, 2F, 6F, 6F, 2F), PartPose.ZERO);
        head.addOrReplaceChild("stem", CubeListBuilder.create().texOffs(24, 8).addBox(-0.5F, -9F, 0F, 1F, 3F, 1F), PartPose.ZERO);
        for (int i = 0; i < 3; i++) {
            head.addOrReplaceChild("leaf" + i, CubeListBuilder.create().texOffs(0, 22).addBox(-1.5F, -9F, -5.25F, 3F, 1F, 5F),
                    PartPose.rotation(0F, 2.0F * (i + 1.0F), 0F));
        }

        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(24, 12).addBox(-2.5F, 0F, -2F, 5F, 6F, 4F),
                PartPose.offset(0F, 13F, 0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(12, 12).addBox(-2F, -1F, -1.5F, 3F, 5F, 3F),
                PartPose.offset(-3.5F, 14F, 0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(12, 12).mirror().addBox(-1F, -1F, -1.5F, 3F, 5F, 3F),
                PartPose.offset(3.5F, 14F, 0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 12).addBox(-1.5F, 0F, -1.5F, 3F, 5F, 3F),
                PartPose.offset(-1.5F, 19F, 0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 12).mirror().addBox(-1.5F, 0F, -1.5F, 3F, 5F, 3F),
                PartPose.offset(1.5F, 19F, 0F));
        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public void setupAnim(GroveSpriteEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        head.yRot = netHeadYaw * Mth.DEG_TO_RAD;
        head.xRot = headPitch * Mth.DEG_TO_RAD;
        float walk = Mth.cos(limbSwing * 1.3324F + Mth.PI) * 0.8F * limbSwingAmount;
        leftArm.xRot = walk;
        rightArm.xRot = -walk;
        rightLeg.xRot = walk;
        leftLeg.xRot = -walk;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay, int color) {
        root.render(poseStack, consumer, packedLight, packedOverlay, color);
    }
}
