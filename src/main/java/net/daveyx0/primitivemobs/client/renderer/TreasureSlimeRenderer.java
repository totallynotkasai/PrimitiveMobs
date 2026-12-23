package net.daveyx0.primitivemobs.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.daveyx0.primitivemobs.PrimitiveMobs;
import net.daveyx0.primitivemobs.entity.monster.TreasureSlimeEntity;
import net.minecraft.client.model.SlimeModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class TreasureSlimeRenderer extends MobRenderer<TreasureSlimeEntity, SlimeModel<TreasureSlimeEntity>> {
    private static final ResourceLocation TEXTURE = PrimitiveMobs.rl("textures/entity/treasureslime/slime_treasure.png");

    public TreasureSlimeRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new SlimeModel<>(ctx.bakeLayer(ModelLayers.SLIME)), 0.25F);
        this.addLayer(new HeldTreasureLayer(this, ctx.getItemRenderer()));
        this.addLayer(new TintedOuterLayer(this, new SlimeModel<>(ctx.bakeLayer(ModelLayers.SLIME_OUTER))));
    }

    @Override
    protected void scale(TreasureSlimeEntity entity, PoseStack poseStack, float partialTick) {
        poseStack.scale(0.999F, 0.999F, 0.999F);
        poseStack.translate(0.0F, 0.001F, 0.0F);
        float size = entity.getSize();
        float squish = Mth.lerp(partialTick, entity.oSquish, entity.squish) / (size * 0.5F + 1.0F);
        float inv = 1.0F / (squish + 1.0F);
        poseStack.scale(inv * size, 1.0F / inv * size, inv * size);
    }

    @Override
    public ResourceLocation getTextureLocation(TreasureSlimeEntity entity) {
        return TEXTURE;
    }

    private static class HeldTreasureLayer extends RenderLayer<TreasureSlimeEntity, SlimeModel<TreasureSlimeEntity>> {
        private final ItemRenderer itemRenderer;

        HeldTreasureLayer(RenderLayerParent<TreasureSlimeEntity, SlimeModel<TreasureSlimeEntity>> parent, ItemRenderer itemRenderer) {
            super(parent);
            this.itemRenderer = itemRenderer;
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, TreasureSlimeEntity entity,
                           float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
            ItemStack stack = entity.getDisplayItem();
            if (stack.isEmpty()) {
                return;
            }
            poseStack.pushPose();
            poseStack.translate(0.0F, 1.25F, 0.0F);
            poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));
            poseStack.mulPose(Axis.YP.rotationDegrees(ageInTicks * 2.0F));
            poseStack.scale(0.45F, 0.45F, 0.45F);
            itemRenderer.renderStatic(stack, ItemDisplayContext.FIXED, packedLight,
                    getOverlayCoords(entity, 0.0F), poseStack, buffer, entity.level(), entity.getId());
            poseStack.popPose();
        }
    }

    private static class TintedOuterLayer extends RenderLayer<TreasureSlimeEntity, SlimeModel<TreasureSlimeEntity>> {
        private final SlimeModel<TreasureSlimeEntity> outerModel;

        TintedOuterLayer(RenderLayerParent<TreasureSlimeEntity, SlimeModel<TreasureSlimeEntity>> parent, SlimeModel<TreasureSlimeEntity> outerModel) {
            super(parent);
            this.outerModel = outerModel;
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, TreasureSlimeEntity entity,
                           float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) {
                return;
            }
            this.getParentModel().copyPropertiesTo(outerModel);
            outerModel.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            int color = FastColor.ARGB32.color(180,
                    (entity.getTintColor() >> 16) & 0xFF,
                    (entity.getTintColor() >> 8) & 0xFF,
                    entity.getTintColor() & 0xFF);
            var consumer = buffer.getBuffer(RenderType.entityTranslucent(getTextureLocation(entity)));
            outerModel.renderToBuffer(poseStack, consumer, packedLight, getOverlayCoords(entity, 0.0F), color);
        }
    }
}
