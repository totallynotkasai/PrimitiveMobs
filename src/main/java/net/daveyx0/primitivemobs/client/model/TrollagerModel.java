package net.daveyx0.primitivemobs.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.daveyx0.primitivemobs.PrimitiveMobs;
import net.daveyx0.primitivemobs.entity.monster.TrollagerEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class TrollagerModel extends EntityModel<TrollagerEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(PrimitiveMobs.rl("trollager"), "main");

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart mouth;
    private final ModelPart legLeft, legRight;
    private final ModelPart armLeft, armRight;

    public TrollagerModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.mouth = this.head.getChild("mouth");
        this.legLeft = root.getChild("leg_left");
        this.legRight = root.getChild("leg_right");
        this.armLeft = root.getChild("arm_left");
        this.armRight = root.getChild("arm_right");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-4F, -9.5F, -5.1F, 8F, 10F, 8F),
                PartPose.offset(0F, 5F, -10F));
        head.addOrReplaceChild("nose", CubeListBuilder.create().texOffs(24, 0).mirror().addBox(-1F, -2.5F, -7F, 2F, 5F, 2F),
                PartPose.rotation(-0.1570796F, 0F, 0F));
        head.addOrReplaceChild("mouth", CubeListBuilder.create().texOffs(32, 5).mirror().addBox(-4.5F, -2F, -5.5F, 9F, 4F, 9F), PartPose.ZERO);

        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 20).mirror().addBox(-8F, -10.5F, -6F, 16F, 21F, 12F),
                PartPose.offsetAndRotation(0F, 6.5F, 0F, 0.9599311F, 0F, 0F));
        root.addOrReplaceChild("leg_left", CubeListBuilder.create().texOffs(69, 3).mirror().addBox(-3F, 0F, -3F, 6F, 9F, 6F),
                PartPose.offset(4F, 15F, 5F));
        root.addOrReplaceChild("leg_right", CubeListBuilder.create().texOffs(69, 3).mirror().addBox(-3F, 0F, -3F, 6F, 9F, 6F),
                PartPose.offset(-4F, 15F, 5F));
        root.addOrReplaceChild("arm_left", CubeListBuilder.create().texOffs(57, 24).mirror().addBox(-6F, -3F, -3F, 6F, 23F, 6F),
                PartPose.offsetAndRotation(8F, 4F, -6F, 0F, Mth.PI, 0F));
        root.addOrReplaceChild("arm_right", CubeListBuilder.create().texOffs(57, 24).mirror().addBox(-6F, -3F, -3F, 6F, 23F, 6F),
                PartPose.offset(-8F, 4F, -6F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(TrollagerEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        if (!entity.isStone()) {
            head.xRot = headPitch * Mth.DEG_TO_RAD;
            head.yRot = netHeadYaw * Mth.DEG_TO_RAD;
            legRight.xRot = Mth.cos(limbSwing * 0.6662F + Mth.PI) * 0.8F * limbSwingAmount;
            legLeft.xRot = -Mth.cos(limbSwing * 0.6662F + Mth.PI) * 0.8F * limbSwingAmount;
            armLeft.xRot = Mth.cos(limbSwing * 0.6662F + Mth.PI) * 0.8F * limbSwingAmount;
            armRight.xRot = Mth.cos(limbSwing * 0.6662F + Mth.PI) * 0.8F * limbSwingAmount;
            mouth.xRot = Mth.sin(ageInTicks * 0.5F) * 4.5F * Mth.DEG_TO_RAD;
            mouth.zRot = Mth.cos(ageInTicks * 0.5F) * 2.5F * Mth.DEG_TO_RAD;
        }
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay, int color) {
        root.render(poseStack, consumer, packedLight, packedOverlay, color);
    }
}
