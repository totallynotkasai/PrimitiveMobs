package net.daveyx0.primitivemobs.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.daveyx0.primitivemobs.PrimitiveMobs;
import net.daveyx0.primitivemobs.entity.monster.BrainSlimeEntity;
import net.minecraft.client.model.SlimeModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class BrainSlimeRenderer extends MobRenderer<BrainSlimeEntity, SlimeModel<BrainSlimeEntity>> {
    private static final ResourceLocation TEXTURE = PrimitiveMobs.rl("textures/entity/brainslime/slime_brain.png");

    public BrainSlimeRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new SlimeModel<>(ctx.bakeLayer(ModelLayers.SLIME)), 0.25F);
        this.addLayer(new GelLayer(this, new SlimeModel<>(ctx.bakeLayer(ModelLayers.SLIME_OUTER))));
    }

    @Override
    protected void scale(BrainSlimeEntity entity, PoseStack poseStack, float partialTick) {
        float size = entity.getSize();
        float squish = Mth.lerp(partialTick, entity.oSquish, entity.squish) / (size * 0.5F + 1.0F);
        float inv = 1.0F / (squish + 1.0F);
        poseStack.scale(inv * size, 1.0F / inv * size, inv * size);
    }

    @Override
    public ResourceLocation getTextureLocation(BrainSlimeEntity entity) {
        return TEXTURE;
    }

    private static class GelLayer extends RenderLayer<BrainSlimeEntity, SlimeModel<BrainSlimeEntity>> {
        private final SlimeModel<BrainSlimeEntity> outer;

        GelLayer(RenderLayerParent<BrainSlimeEntity, SlimeModel<BrainSlimeEntity>> parent, SlimeModel<BrainSlimeEntity> outer) {
            super(parent);
            this.outer = outer;
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, BrainSlimeEntity entity,
                           float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
            this.getParentModel().copyPropertiesTo(outer);
            outer.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            outer.renderToBuffer(poseStack, buffer.getBuffer(RenderType.entityTranslucent(getTextureLocation(entity))),
                    packedLight, getOverlayCoords(entity, 0.0F), -1);
        }
    }
}
