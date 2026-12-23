package net.daveyx0.primitivemobs.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.daveyx0.primitivemobs.PrimitiveMobs;
import net.daveyx0.primitivemobs.client.model.ChameleonModel;
import net.daveyx0.primitivemobs.entity.passive.ChameleonEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;

public class ChameleonRenderer extends MobRenderer<ChameleonEntity, ChameleonModel> {
    private static final ResourceLocation TEXTURE = PrimitiveMobs.rl("textures/entity/chameleon/chameleon.png");

    public ChameleonRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new ChameleonModel(ctx.bakeLayer(ChameleonModel.LAYER)), 0.35F);
    }

    @Override
    protected void scale(ChameleonEntity entity, PoseStack poseStack, float partialTick) {
        int rgb = entity.getSkinRgb();
        // Store tint via model render color hook handled by overriding render
        super.scale(entity, poseStack, partialTick);
    }

    @Override
    public ResourceLocation getTextureLocation(ChameleonEntity entity) {
        return TEXTURE;
    }

    @Override
    public void render(ChameleonEntity entity, float entityYaw, float partialTicks, PoseStack poseStack,
                       net.minecraft.client.renderer.MultiBufferSource buffer, int packedLight) {
        int rgb = entity.getSkinRgb();
        int tint = FastColor.ARGB32.opaque(rgb);
        poseStack.pushPose();
        this.model.young = entity.isBaby();
        this.model.prepareMobModel(entity, 0, 0, partialTicks);
        float walkSpeed = entity.walkAnimation.speed(partialTicks);
        float walkPos = entity.walkAnimation.position(partialTicks);
        float bob = this.getBob(entity, partialTicks);
        float bodyRot = net.minecraft.util.Mth.rotLerp(partialTicks, entity.yBodyRotO, entity.yBodyRot);
        float headRot = net.minecraft.util.Mth.rotLerp(partialTicks, entity.yHeadRotO, entity.yHeadRot);
        float pitch = net.minecraft.util.Mth.lerp(partialTicks, entity.xRotO, entity.getXRot());
        this.setupRotations(entity, poseStack, bob, bodyRot, partialTicks, 1.0F);
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        poseStack.translate(0.0F, -1.501F, 0.0F);
        this.model.setupAnim(entity, walkPos, walkSpeed, bob, headRot - bodyRot, pitch);
        var renderType = this.model.renderType(getTextureLocation(entity));
        var consumer = buffer.getBuffer(renderType);
        this.model.renderToBuffer(poseStack, consumer, packedLight, getOverlayCoords(entity, 0.0F), tint);
        poseStack.popPose();
    }
}
