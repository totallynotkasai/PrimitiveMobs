package net.daveyx0.primitivemobs.entity.monster;

import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Skeleton;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;

public class SkeletonWarriorEntity extends Skeleton {
    public SkeletonWarriorEntity(EntityType<? extends SkeletonWarriorEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Skeleton.createAttributes().add(Attributes.MAX_HEALTH, 25.0D);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(3, new SwitchWeaponGoal(this, 5.0D, 7.0D));
    }

    @Override
    protected void populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty) {
        this.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.LEATHER_HELMET));
        this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.BOW));
    }

    @Override
    protected AbstractArrow getArrow(ItemStack arrow, float velocity, @Nullable ItemStack weapon) {
        AbstractArrow proj = super.getArrow(arrow, velocity, weapon);
        if (proj instanceof Arrow tipped) {
            tipped.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 600));
        }
        return proj;
    }

    public ItemStack getBackItem() {
        return this.getMainHandItem().is(Items.IRON_SWORD)
                ? new ItemStack(Items.BOW)
                : new ItemStack(Items.IRON_SWORD);
    }

    private static class SwitchWeaponGoal extends Goal {
        private final SkeletonWarriorEntity mob;
        private final double meleeRange;
        private final double rangedRange;

        SwitchWeaponGoal(SkeletonWarriorEntity mob, double meleeRange, double rangedRange) {
            this.mob = mob;
            this.meleeRange = meleeRange;
            this.rangedRange = rangedRange;
        }

        @Override
        public boolean canUse() {
            LivingEntity target = mob.getTarget();
            if (target == null || !target.isAlive() || !mob.getSensing().hasLineOfSight(target)) {
                return false;
            }
            double dist = mob.distanceTo(target);
            boolean holdingSword = mob.getMainHandItem().is(Items.IRON_SWORD);
            return (dist < meleeRange && !holdingSword) || (dist > rangedRange && holdingSword);
        }

        @Override
        public void start() {
            LivingEntity target = mob.getTarget();
            if (target == null) {
                return;
            }
            if (mob.distanceTo(target) < meleeRange) {
                mob.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
            } else if (mob.distanceTo(target) > rangedRange) {
                mob.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.BOW));
            }
            mob.reassessWeaponGoal();
        }
    }
}
