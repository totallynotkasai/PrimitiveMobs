package net.daveyx0.primitivemobs.entity.ai;

import net.daveyx0.primitivemobs.entity.TameablePrimitiveMob;
import net.daveyx0.primitivemobs.registry.PMAttachments;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;

import java.util.EnumSet;

public class CustomOwnerHurtByTargetGoal extends TargetGoal {
    private final TameablePrimitiveMob tameable;
    private LivingEntity ownerLastHurtBy;
    private int timestamp;

    public CustomOwnerHurtByTargetGoal(Mob mob) {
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
        ownerLastHurtBy = owner.getLastHurtByMob();
        int i = owner.getLastHurtByMobTimestamp();
        return i != timestamp && ownerLastHurtBy != null
                && ownerLastHurtBy != mob
                && !tameable.isOwnedBy(ownerLastHurtBy)
                && canAttack(ownerLastHurtBy, TargetingConditions.DEFAULT);
    }

    @Override
    public void start() {
        mob.setTarget(ownerLastHurtBy);
        LivingEntity owner = tameable.getPrimitiveOwner();
        if (owner != null) {
            timestamp = owner.getLastHurtByMobTimestamp();
        }
        super.start();
    }
}
