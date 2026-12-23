package net.daveyx0.primitivemobs.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.daveyx0.primitivemobs.PrimitiveMobs;
import net.daveyx0.primitivemobs.entity.monster.GoblinEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class GoblinModel extends EntityModel<GoblinEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(PrimitiveMobs.rl("goblin"), "main");

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart rightArm, leftArm, rightLeg, leftLeg;
    private final ModelPart bag;

    public GoblinModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
        this.bag = root.getChild("bag");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-4F, -9F, -5.1F, 8F, 10F, 8F),
                PartPose.offset(0F, 7F, -3F));
        head.addOrReplaceChild("nose", CubeListBuilder.create().texOffs(24, 0).mirror().addBox(-1F, -2F, -7F, 2F, 4F, 2F),
                PartPose.rotation(-0.3490659F, 0F, 0F));
        head.addOrReplaceChild("ear1", CubeListBuilder.create().texOffs(33, 0).mirror().addBox(0F, -9F, 0F, 1F, 3F, 5F),
                PartPose.rotation(0.4537856F, 0F, 0.5759587F));
        head.addOrReplaceChild("ear2", CubeListBuilder.create().texOffs(46, 0).mirror().addBox(-1F, -9F, 0F, 1F, 3F, 5F),
                PartPose.rotation(0.4537856F, 0F, -0.5759587F));
        head.addOrReplaceChild("helmet", CubeListBuilder.create().texOffs(0, 36).mirror().addBox(-4.5F, -9.5F, -5.5F, 9F, 11F, 9F), PartPose.ZERO);

        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(17, 20).mirror().addBox(-5F, 0F, -4F, 10F, 10F, 6F),
                PartPose.offset(0F, 6F, 0F));
        root.addOrReplaceChild("armor", CubeListBuilder.create().texOffs(37, 36).mirror().addBox(-5.5F, -0.5F, -4.5F, 11F, 11F, 7F),
                PartPose.offset(0F, 6F, 0F));
        root.addOrReplaceChild("bag", CubeListBuilder.create().texOffs(64, 0).mirror().addBox(-8F, -8F, 0F, 16F, 16F, 16F),
                PartPose.offsetAndRotation(0F, 8F, 2F, 0.1396263F, 0F, 0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 22).mirror().addBox(-2.1F, 0F, -2F, 4F, 8F, 4F),
                PartPose.offset(2F, 16F, -1F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 22).mirror().addBox(-1.9F, 0F, -2F, 4F, 8F, 4F),
                PartPose.offset(-2F, 16F, -1F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(48, 22).mirror().addBox(-4F, -1F, -2F, 4F, 10F, 4F),
                PartPose.offset(-5F, 7F, -1F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(48, 22).mirror().addBox(0F, -1F, -2F, 4F, 10F, 4F),
                PartPose.offset(5F, 7F, -1F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(GoblinEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        head.yRot = netHeadYaw * Mth.DEG_TO_RAD;
        head.xRot = headPitch * Mth.DEG_TO_RAD;
        rightArm.xRot = Mth.cos(limbSwing * 0.6662F + Mth.PI) * 1.4F * limbSwingAmount;
        leftArm.xRot = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
        rightLeg.xRot = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
        leftLeg.xRot = Mth.cos(limbSwing * 0.6662F + Mth.PI) * 1.4F * limbSwingAmount;
        bag.xRot = 0.1396263F + Mth.cos(limbSwing * 0.6662F) * 0.1F * limbSwingAmount;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay, int color) {
        root.render(poseStack, consumer, packedLight, packedOverlay, color);
    }
}
