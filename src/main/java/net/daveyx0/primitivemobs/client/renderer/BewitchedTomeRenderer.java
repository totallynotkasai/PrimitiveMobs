package net.daveyx0.primitivemobs.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.daveyx0.primitivemobs.PrimitiveMobs;
import net.daveyx0.primitivemobs.entity.monster.BewitchedTomeEntity;
import net.minecraft.client.model.BookModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class BewitchedTomeRenderer extends EntityRenderer<BewitchedTomeEntity> {
    private static final ResourceLocation TEXTURE = PrimitiveMobs.rl("textures/entity/enchantedbook/book.png");
    private final BookModel bookModel;

    public BewitchedTomeRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.bookModel = new BookModel(ctx.bakeLayer(ModelLayers.BOOK));
        this.shadowRadius = 0.25F;
    }

    @Override
    public void render(BewitchedTomeEntity entity, float yaw, float partialTicks, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        float time = entity.tickCount + partialTicks;
        poseStack.translate(0.0F, 0.75F + Mth.sin(time * 0.1F) * 0.12F, 0.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(90.0F - Mth.rotLerp(partialTicks, entity.yRotO, entity.getYRot())));
        poseStack.mulPose(Axis.ZP.rotationDegrees(80.0F));
        float open = Mth.clamp(0.45F + Mth.sin(time * 0.2F) * 0.35F, 0.0F, 1.0F);
        this.bookModel.setupAnim(time, 0.1F, 0.9F, open);
        this.bookModel.renderToBuffer(poseStack, buffer.getBuffer(RenderType.entitySolid(TEXTURE)),
                packedLight, OverlayTexture.NO_OVERLAY, -1);
        poseStack.popPose();
        super.render(entity, yaw, partialTicks, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(BewitchedTomeEntity entity) {
        return TEXTURE;
    }
}
