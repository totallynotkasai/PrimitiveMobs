package net.daveyx0.primitivemobs.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.daveyx0.primitivemobs.entity.monster.HauntedToolEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class HauntedToolRenderer extends EntityRenderer<HauntedToolEntity> {
    private final ItemRenderer itemRenderer;

    public HauntedToolRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.itemRenderer = ctx.getItemRenderer();
        this.shadowRadius = 0.25F;
    }

    @Override
    public void render(HauntedToolEntity entity, float yaw, float partialTicks, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight) {
        ItemStack stack = entity.getMainHandItem();
        if (stack.isEmpty()) {
            stack = new ItemStack(Items.WOODEN_SWORD);
        }
        poseStack.pushPose();
        float time = entity.tickCount + partialTicks;
        poseStack.translate(0.0F, 0.75F + Mth.sin(time * 0.12F) * 0.12F, 0.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(-Mth.rotLerp(partialTicks, entity.yRotO, entity.getYRot())));
        poseStack.mulPose(Axis.ZP.rotationDegrees(Mth.sin(time * 0.2F) * 12.0F));
        poseStack.scale(1.15F, 1.15F, 1.15F);
        itemRenderer.renderStatic(stack, ItemDisplayContext.FIXED, packedLight,
                OverlayTexture.NO_OVERLAY, poseStack, buffer, entity.level(), entity.getId());
        poseStack.popPose();
        super.render(entity, yaw, partialTicks, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(HauntedToolEntity entity) {
        return InventoryMenu.BLOCK_ATLAS;
    }
}
