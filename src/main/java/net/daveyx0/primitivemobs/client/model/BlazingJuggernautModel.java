package net.daveyx0.primitivemobs.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.daveyx0.primitivemobs.PrimitiveMobs;
import net.daveyx0.primitivemobs.entity.monster.BlazingJuggernautEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class BlazingJuggernautModel extends EntityModel<BlazingJuggernautEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(PrimitiveMobs.rl("blazing_juggernaut"), "main");

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart[] sticks = new ModelPart[12];

    public BlazingJuggernautModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        for (int i = 0; i < sticks.length; i++) {
            this.sticks[i] = root.getChild("stick" + i);
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(8, 17).mirror().addBox(-3F, -5F, -2.5F, 6F, 5F, 5F),
                PartPose.offset(0F, -1F, 0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(0, 27).mirror().addBox(5F, -4.5F, -2.5F, 3F, 9F, 4F),
                PartPose.offsetAndRotation(0F, 4F, 0F, 0F, -0.0698132F, -0.0349066F));
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-6F, -4.5F, -4F, 12F, 9F, 8F),
                PartPose.offset(0F, 4F, 0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(0, 27).mirror().addBox(-8F, -4.5F, -2.5F, 3F, 9F, 4F),
                PartPose.offsetAndRotation(0F, 4F, 0F, 0F, 0.0698132F, 0.0349066F));
        root.addOrReplaceChild("right_shoulder", CubeListBuilder.create().texOffs(30, 17).mirror().addBox(3.5F, -7.5F, -4.5F, 5F, 5F, 7F),
                PartPose.offsetAndRotation(0F, 4F, 0F, 0F, -0.1396263F, 0F));
        root.addOrReplaceChild("left_shoulder", CubeListBuilder.create().texOffs(30, 17).mirror().addBox(-8.5F, -7.5F, -4.5F, 5F, 5F, 7F),
                PartPose.offsetAndRotation(0F, 4F, 0F, 0F, 0.1396263F, 0F));
        for (int i = 0; i < 12; i++) {
            root.addOrReplaceChild("stick" + i, CubeListBuilder.create().texOffs(0, 18).addBox(0F, 0F, 0F, 2F, 8F, 2F), PartPose.ZERO);
        }
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(BlazingJuggernautEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        float f = ageInTicks * Mth.PI * -0.1F;
        for (int i = 0; i < 4; i++) {
            sticks[i].y = 6.0F + Mth.cos(((float) (i * 2) + ageInTicks) * 0.25F);
            sticks[i].x = Mth.cos(f) * 9.0F;
            sticks[i].z = Mth.sin(f) * 9.0F;
            f++;
        }
        f = (Mth.PI / 4F) + ageInTicks * Mth.PI * 0.03F;
        for (int i = 4; i < 8; i++) {
            sticks[i].y = 5.0F + Mth.cos(((float) (i * 2) + ageInTicks) * 0.25F);
            sticks[i].x = Mth.cos(f) * 11.0F;
            sticks[i].z = Mth.sin(f) * 11.0F;
            f++;
        }
        f = 0.47123894F + ageInTicks * Mth.PI * -0.05F;
        for (int i = 8; i < 12; i++) {
            sticks[i].y = 4.0F + Mth.cos(((float) i * 1.5F + ageInTicks) * 0.5F);
            sticks[i].x = Mth.cos(f) * 13.0F;
            sticks[i].z = Mth.sin(f) * 13.0F;
            f++;
        }
        head.yRot = netHeadYaw * Mth.DEG_TO_RAD;
        head.xRot = headPitch * Mth.DEG_TO_RAD;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay, int color) {
        root.render(poseStack, consumer, packedLight, packedOverlay, color);
    }
}
