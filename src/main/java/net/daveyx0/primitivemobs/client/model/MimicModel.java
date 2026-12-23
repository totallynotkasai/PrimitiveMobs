package net.daveyx0.primitivemobs.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.daveyx0.primitivemobs.PrimitiveMobs;
import net.daveyx0.primitivemobs.entity.monster.MimicEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class MimicModel extends EntityModel<MimicEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(PrimitiveMobs.rl("mimic"), "main");

    private final ModelPart root;
    private final ModelPart top;
    private final ModelPart lock;

    public MimicModel(ModelPart root) {
        this.root = root;
        this.top = root.getChild("top");
        this.lock = root.getChild("lock");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("top", CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-7F, -5F, -14F, 14F, 5F, 14F),
                PartPose.offset(0F, 15F, 7F));
        root.addOrReplaceChild("lock", CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-1F, -2F, -15F, 2F, 4F, 1F),
                PartPose.offset(0F, 15F, 7F));
        root.addOrReplaceChild("bottom", CubeListBuilder.create().texOffs(0, 19).mirror().addBox(-7F, 0F, -7F, 14F, 10F, 14F),
                PartPose.offset(0F, 14F, 0F));
        root.addOrReplaceChild("teeth", CubeListBuilder.create().texOffs(0, 43).mirror().addBox(-6.5F, -1F, -6.5F, 13F, 1F, 13F),
                PartPose.offset(0F, 14F, 0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(MimicEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        float chomp = -(Mth.sin(ageInTicks * 0.25F) * 0.35F + 0.35F);
        this.top.xRot = chomp;
        this.lock.xRot = chomp;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay, int color) {
        root.render(poseStack, consumer, packedLight, packedOverlay, color);
    }
}
