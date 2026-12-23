package net.daveyx0.primitivemobs.item;

import net.daveyx0.primitivemobs.registry.PMDataComponents;
import net.daveyx0.primitivemobs.util.ColorUtil;
import net.daveyx0.primitivemobs.util.PMClientHooks;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public class CamouflageArmorItem extends ArmorItem {
    public CamouflageArmorItem(Holder<ArmorMaterial> material, Type type, Properties properties) {
        super(material, type, properties
                .component(PMDataComponents.CAMOUFLAGE_ENABLED.get(), true)
                .component(DataComponents.DYED_COLOR, new DyedItemColor(ColorUtil.DEFAULT_WHITE, false)));
    }

    public static boolean isCamouflageEnabled(ItemStack stack) {
        return stack.getOrDefault(PMDataComponents.CAMOUFLAGE_ENABLED.get(), true);
    }

    public static void setCamouflageEnabled(ItemStack stack, boolean enabled) {
        stack.set(PMDataComponents.CAMOUFLAGE_ENABLED.get(), enabled);
    }

    public static int getColor(ItemStack stack) {
        DyedItemColor dyed = stack.get(DataComponents.DYED_COLOR);
        return dyed != null ? dyed.rgb() : ColorUtil.DEFAULT_WHITE;
    }

    public static void setColor(ItemStack stack, int rgb, BlockState sampledState) {
        stack.set(DataComponents.DYED_COLOR, new DyedItemColor(rgb & 0xFFFFFF, false));
        if (sampledState != null && !sampledState.isAir()) {
            ResourceLocation id = BuiltInRegistries.BLOCK.getKey(sampledState.getBlock());
            stack.set(PMDataComponents.CAMOUFLAGE_BLOCK.get(), id);
        }
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        super.inventoryTick(stack, level, entity, slotId, isSelected);
        if (!level.isClientSide && entity instanceof LivingEntity living && living.tickCount % 5 == 0
                && living.getItemBySlot(this.getEquipmentSlot()) == stack && isCamouflageEnabled(stack)) {
            updateFromGround(stack, level, living);
        }
    }

    public static void updateFromGround(ItemStack stack, Level level, LivingEntity wearer) {
        BlockPos pos = ColorUtil.findBlockPosBelow(wearer);
        BlockState state = level.getBlockState(pos);
        if (!state.isAir()) {
            int targetRgb = ColorUtil.sampleMapColor(level, pos, state);
            int nextRgb = ColorUtil.stepToward(getColor(stack), targetRgb, 24);
            setColor(stack, nextRgb, state);
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown()) {
            if (!level.isClientSide) {
                boolean enabled = !isCamouflageEnabled(stack);
                setCamouflageEnabled(stack, enabled);
                player.displayClientMessage(Component.translatable(
                        enabled ? "message.primitivemobs.camouflage.enabled" : "message.primitivemobs.camouflage.disabled"), true);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        return super.use(level, player, hand);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        boolean enabled = isCamouflageEnabled(stack);
        tooltip.add(Component.translatable(enabled
                ? "tooltip.primitivemobs.camouflage.enabled"
                : "tooltip.primitivemobs.camouflage.disabled")
                .withStyle(enabled ? ChatFormatting.GREEN : ChatFormatting.GRAY));

        ResourceLocation blockId = stack.get(PMDataComponents.CAMOUFLAGE_BLOCK.get());
        if (blockId != null) {
            Block block = BuiltInRegistries.BLOCK.getOptional(blockId).orElse(Blocks.AIR);
            if (block != Blocks.AIR) {
                tooltip.add(Component.translatable("tooltip.primitivemobs.camouflage.block", block.getName())
                        .withStyle(ChatFormatting.DARK_GRAY));
            }
        }

        if (flag.isAdvanced() || PMClientHooks.isShiftDown()) {
            tooltip.add(Component.translatable("tooltip.primitivemobs.camouflage.details")
                    .withStyle(ChatFormatting.AQUA));
        } else {
            tooltip.add(Component.translatable("tooltip.primitivemobs.hold_shift")
                    .withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
        }
    }

    public static boolean hasFullSet(LivingEntity entity) {
        return entity.getItemBySlot(EquipmentSlot.HEAD).getItem() instanceof CamouflageArmorItem
                && entity.getItemBySlot(EquipmentSlot.CHEST).getItem() instanceof CamouflageArmorItem
                && entity.getItemBySlot(EquipmentSlot.LEGS).getItem() instanceof CamouflageArmorItem
                && entity.getItemBySlot(EquipmentSlot.FEET).getItem() instanceof CamouflageArmorItem;
    }
}
