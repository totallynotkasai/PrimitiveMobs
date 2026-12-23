package net.daveyx0.primitivemobs.item;

import net.daveyx0.primitivemobs.util.PMClientHooks;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;

import java.util.ArrayList;
import java.util.List;

public class GoblinMaceItem extends SwordItem {
    public static final float ARMOR_DAMAGE_PERCENTAGE = 0.10F;

    public GoblinMaceItem(Tier tier, Properties properties) {
        super(tier, properties);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (!target.level().isClientSide) {
            List<EquipmentSlot> damageableSlots = new ArrayList<>(4);
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                ItemStack piece = target.getItemBySlot(slot);
                if (!piece.isEmpty() && piece.isDamageableItem()) {
                    damageableSlots.add(slot);
                }
            }
            if (!damageableSlots.isEmpty()) {
                EquipmentSlot chosen = damageableSlots.get(target.getRandom().nextInt(damageableSlots.size()));
                ItemStack piece = target.getItemBySlot(chosen);
                int amount = Math.max(1, (int) (piece.getMaxDamage() * ARMOR_DAMAGE_PERCENTAGE));
                piece.hurtAndBreak(amount, target, chosen);
            }
        }
        return super.hurtEnemy(stack, target, attacker);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        if (PMClientHooks.isShiftDown() || flag.isAdvanced()) {
            tooltip.add(Component.translatable("tooltip.primitivemobs.goblin_mace.details")
                    .withStyle(ChatFormatting.GOLD));
        } else {
            tooltip.add(Component.translatable("tooltip.primitivemobs.hold_shift")
                    .withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
        }
    }
}
