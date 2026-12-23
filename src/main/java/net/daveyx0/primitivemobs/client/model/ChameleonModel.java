package net.daveyx0.primitivemobs.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.daveyx0.primitivemobs.PrimitiveMobs;
import net.daveyx0.primitivemobs.entity.passive.ChameleonEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class ChameleonModel extends EntityModel<ChameleonEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(PrimitiveMobs.rl("chameleon"), "main");

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart head2;
    private final ModelPart eyeLeft;
    private final ModelPart eyeRight;
    private final ModelPart legFL1, legFR1, legFL2, legFR2;
    private final ModelPart legBL1, legBR1, legBL2, legBR2;

    public ChameleonModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.head2 = root.getChild("head2");
        this.eyeLeft = root.getChild("eye_left");
        this.eyeRight = root.getChild("eye_right");
        this.legFL1 = root.getChild("leg_fl1");
        this.legFR1 = root.getChild("leg_fr1");
        this.legFL2 = root.getChild("leg_fl2");
        this.legFR2 = root.getChild("leg_fr2");
        this.legBL1 = root.getChild("leg_bl1");
        this.legBR1 = root.getChild("leg_br1");
        this.legBL2 = root.getChild("leg_bl2");
        this.legBR2 = root.getChild("leg_br2");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body1", CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-2F, -1F, 0F, 4F, 4F, 6F),
                PartPose.offsetAndRotation(0F, 20F, -4F, 0.1487144F, 0F, 0F));
        root.addOrReplaceChild("body2", CubeListBuilder.create().texOffs(0, 11).mirror().addBox(-1.5F, -2F, 5.5F, 3F, 3F, 2F),
                PartPose.offsetAndRotation(0F, 20F, -4F, -0.0743572F, 0F, 0F));
        root.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(0, 17).mirror().addBox(-1F, -1F, -0.2F, 2F, 4F, 4F),
                PartPose.offsetAndRotation(0F, 20F, 3F, -0.4461433F, 0F, -0.5948578F));
        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(25, 0).mirror().addBox(-1.5F, -1.5F, -3.5F, 3F, 3F, 4F),
                PartPose.offsetAndRotation(0F, 21F, -4F, 0.2974289F, 0F, 0F));
        root.addOrReplaceChild("head2", CubeListBuilder.create().texOffs(25, 8).mirror().addBox(-1F, -2F, -3F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0F, 21F, -4F, -0.7063936F, 0F, 0F));
        root.addOrReplaceChild("eye_left", CubeListBuilder.create().texOffs(34, 8).mirror().addBox(1.3F, -0.5F, -2F, 1F, 1F, 1F),
                PartPose.offsetAndRotation(0F, 21F, -4F, 0.1115358F, 0.2230717F, -0.0743572F));
        root.addOrReplaceChild("eye_right", CubeListBuilder.create().texOffs(34, 11).mirror().addBox(-2.3F, -0.5F, -2F, 1F, 1F, 1F),
                PartPose.offsetAndRotation(0F, 21F, -4F, 0.1115358F, -0.2230705F, 0.074351F));
        root.addOrReplaceChild("leg_fl1", CubeListBuilder.create().texOffs(45, 0).mirror().addBox(-0.5F, 0F, -0.5F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(2F, 21F, -3.5F, 1.115358F, 0.2974367F, 0.1115513F));
        root.addOrReplaceChild("leg_fr1", CubeListBuilder.create().texOffs(50, 0).mirror().addBox(-0.5F, 0F, -0.5F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(-2F, 21F, -3.5F, 1.115358F, -0.297439F, -0.111544F));
        root.addOrReplaceChild("leg_fl2", CubeListBuilder.create().texOffs(45, 4).mirror().addBox(-0.5F, -0.5F, 2F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(2F, 21F, -3.5F, -0.4635966F, 0.297439F, 0.111544F));
        root.addOrReplaceChild("leg_fr2", CubeListBuilder.create().texOffs(50, 4).mirror().addBox(-0.5F, -0.5F, 2F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(-2F, 21F, -3.5F, -0.4635966F, -0.297439F, -0.111544F));
        root.addOrReplaceChild("leg_bl1", CubeListBuilder.create().texOffs(45, 9).mirror().addBox(-0.7F, 0F, -0.5F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(1F, 21F, 3F, -1.152532F, -0.8179311F, -0.1487144F));
        root.addOrReplaceChild("leg_br1", CubeListBuilder.create().texOffs(50, 9).mirror().addBox(-0.3F, 0F, -0.5F, 1F, 2F, 1F),
                PartPose.offsetAndRotation(-1F, 21F, 3F, -1.152528F, 0.8179334F, 0.1487195F));
        root.addOrReplaceChild("leg_bl2", CubeListBuilder.create().texOffs(45, 13).mirror().addBox(-0.7F, -0.5F, -3F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(1F, 21F, 3F, 0.426418F, -0.8179311F, -0.1487195F));
        root.addOrReplaceChild("leg_br2", CubeListBuilder.create().texOffs(50, 13).mirror().addBox(-0.3F, -0.5F, -3F, 1F, 3F, 1F),
                PartPose.offsetAndRotation(-1F, 21F, 3F, 0.426418F, 0.8179311F, 0.1487195F));
        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public void setupAnim(ChameleonEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        float pitchRad = headPitch * Mth.DEG_TO_RAD;
        float yawRad = netHeadYaw * Mth.DEG_TO_RAD;
        head.xRot = pitchRad + 0.2974289F;
        head.yRot = yawRad;
        head2.xRot = pitchRad - 0.7063936F;
        head2.yRot = yawRad;
        eyeLeft.xRot = pitchRad + 0.1396263F;
        eyeLeft.yRot = yawRad;
        eyeRight.xRot = pitchRad + 0.1396263F;
        eyeRight.yRot = yawRad;

        float walk = Mth.cos(limbSwing * 1.3324F + Mth.PI) * 0.6F * limbSwingAmount;
        legFL1.xRot = walk + 1.115358F;
        legFL2.xRot = walk - 0.4635966F;
        legFR1.xRot = -walk + 1.115358F;
        legFR2.xRot = -walk - 0.4635966F;
        legBL1.xRot = -walk - 1.152532F;
        legBL2.xRot = -walk + 0.426418F;
        legBR1.xRot = walk - 1.152532F;
        legBR2.xRot = walk + 0.426418F;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay, int color) {
        if (this.young) {
            poseStack.pushPose();
            poseStack.scale(0.5F, 0.5F, 0.5F);
            poseStack.translate(0.0F, 1.5F, 0.0F);
            root.render(poseStack, consumer, packedLight, packedOverlay, color);
            poseStack.popPose();
        } else {
            root.render(poseStack, consumer, packedLight, packedOverlay, color);
        }
    }
}
