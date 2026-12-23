package net.daveyx0.primitivemobs.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.daveyx0.primitivemobs.PrimitiveMobs;
import net.daveyx0.primitivemobs.entity.monster.FlameSpewerEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class FlameSpewerModel extends EntityModel<FlameSpewerEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(PrimitiveMobs.rl("flame_spewer"), "main");

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart mouth;
    private final ModelPart[] tentacles = new ModelPart[8];

    public FlameSpewerModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.mouth = root.getChild("mouth");
        for (int i = 0; i < 8; i++) {
            this.tentacles[i] = root.getChild("tentacle" + i);
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-7F, -16F, -7F, 14F, 16F, 14F),
                PartPose.offset(0F, 21F, 0F));
        root.addOrReplaceChild("mouth", CubeListBuilder.create().texOffs(43, 0).mirror().addBox(-2F, -5F, -10F, 4F, 4F, 4F),
                PartPose.offsetAndRotation(0F, 21F, 0F, 0.1570796F, 0F, 0F));
        for (int i = 0; i < 8; i++) {
            root.addOrReplaceChild("tentacle" + i, CubeListBuilder.create().texOffs(0, 30).mirror().addBox(-2F, 0F, -26F, 4F, 4F, 24F),
                    PartPose.offsetAndRotation(0F, 18F, 0F, 0.4537856F, (float) Math.toRadians(22.5 + 45 * i), 0F));
        }
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(FlameSpewerEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        body.yRot = netHeadYaw * Mth.DEG_TO_RAD;
        mouth.yRot = body.yRot;
        for (int i = 0; i < tentacles.length; i++) {
            tentacles[i].xRot = 0.4537856F + Mth.sin(ageInTicks * 0.15F + i * 0.7F) * 4.0F * Mth.DEG_TO_RAD;
        }
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay, int color) {
        root.render(poseStack, consumer, packedLight, packedOverlay, color);
    }
}
