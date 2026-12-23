package net.daveyx0.primitivemobs.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.daveyx0.primitivemobs.entity.monster.PrimitiveCreeperBase;
import net.minecraft.client.model.CreeperModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EnergySwirlLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class PrimitiveCreeperRenderer<T extends PrimitiveCreeperBase> extends MobRenderer<T, CreeperModel<T>> {
    private static final ResourceLocation POWER_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/creeper/creeper_armor.png");
    private final ResourceLocation texture;

    public PrimitiveCreeperRenderer(EntityRendererProvider.Context ctx, ResourceLocation texture) {
        super(ctx, new CreeperModel<>(ctx.bakeLayer(ModelLayers.CREEPER)), 0.5F);
        this.texture = texture;
        this.addLayer(new PowerLayer<>(this, ctx.getModelSet()));
    }

    @Override
    protected void scale(T entity, PoseStack poseStack, float partialTick) {
        float swell = entity.getSwelling(partialTick);
        float pulse = 1.0F + Mth.sin(swell * 100.0F) * swell * 0.01F;
        swell = Mth.clamp(swell, 0.0F, 1.0F);
        swell *= swell;
        swell *= swell;
        float xz = (1.0F + swell * 0.4F) * pulse;
        float y = (1.0F + swell * 0.1F) / pulse;
        if (entity.isBaby()) {
            poseStack.scale(0.55F * xz, 0.55F * y, 0.55F * xz);
        } else {
            poseStack.scale(xz, y, xz);
        }
    }

    @Override
    protected float getWhiteOverlayProgress(T entity, float partialTick) {
        float swell = entity.getSwelling(partialTick);
        return (int) (swell * 10.0F) % 2 == 0 ? 0.0F : Mth.clamp(swell, 0.5F, 1.0F);
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return texture;
    }

    private static class PowerLayer<T extends PrimitiveCreeperBase> extends EnergySwirlLayer<T, CreeperModel<T>> {
        private final CreeperModel<T> model;

        PowerLayer(RenderLayerParent<T, CreeperModel<T>> parent, EntityModelSet modelSet) {
            super(parent);
            this.model = new CreeperModel<>(modelSet.bakeLayer(ModelLayers.CREEPER_ARMOR));
        }

        @Override
        protected float xOffset(float tickCount) {
            return tickCount * 0.01F;
        }

        @Override
        protected ResourceLocation getTextureLocation() {
            return POWER_LOCATION;
        }

        @Override
        protected EntityModel<T> model() {
            return model;
        }
    }
}
