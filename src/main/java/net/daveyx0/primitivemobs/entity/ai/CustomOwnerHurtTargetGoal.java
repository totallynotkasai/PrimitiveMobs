package net.daveyx0.primitivemobs.entity.ai;

import net.daveyx0.primitivemobs.entity.TameablePrimitiveMob;
import net.daveyx0.primitivemobs.registry.PMAttachments;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;

import java.util.EnumSet;

public class CustomOwnerHurtTargetGoal extends TargetGoal {
    private final TameablePrimitiveMob tameable;
    private LivingEntity ownerLastHurt;
    private int timestamp;

    public CustomOwnerHurtTargetGoal(Mob mob) {
        super(mob, false);
        this.tameable = (TameablePrimitiveMob) mob;
        this.setFlags(EnumSet.of(Flag.TARGET));
    }

    @Override
    public boolean canUse() {
        if (!tameable.isPrimitiveTamed() || tameable.getFollowState() == PMAttachments.TameableData.STATE_SITTING) {
            return false;
        }
        LivingEntity owner = tameable.getPrimitiveOwner();
        if (owner == null) {
            return false;
        }
        ownerLastHurt = owner.getLastHurtMob();
        int i = owner.getLastHurtMobTimestamp();
        return i != timestamp && ownerLastHurt != null
                && ownerLastHurt != mob
                && !tameable.isOwnedBy(ownerLastHurt)
                && canAttack(ownerLastHurt, TargetingConditions.DEFAULT);
    }

    @Override
    public void start() {
        mob.setTarget(ownerLastHurt);
        LivingEntity owner = tameable.getPrimitiveOwner();
        if (owner != null) {
            timestamp = owner.getLastHurtMobTimestamp();
        }
        super.start();
    }
}
