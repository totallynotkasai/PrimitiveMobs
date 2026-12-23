package net.daveyx0.primitivemobs.entity.ai;

import net.daveyx0.primitivemobs.entity.TameablePrimitiveMob;
import net.daveyx0.primitivemobs.registry.PMAttachments;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

/**
 * Absorbed MultiMob follow-owner goal for {@link TameablePrimitiveMob} entities.
 */
public class CustomFollowOwnerGoal extends Goal {
    private final PathfinderMob mob;
    private final TameablePrimitiveMob tameable;
    private final double speed;
    private final float startDistance;
    private final float stopDistance;
    private LivingEntity owner;
    private int timeToRecalcPath;

    public CustomFollowOwnerGoal(PathfinderMob mob, double speed, float startDistance, float stopDistance) {
        this.mob = mob;
        this.tameable = (TameablePrimitiveMob) mob;
        this.speed = speed;
        this.startDistance = startDistance;
        this.stopDistance = stopDistance;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (!tameable.isPrimitiveTamed() || tameable.getFollowState() != PMAttachments.TameableData.STATE_FOLLOWING) {
            return false;
        }
        LivingEntity living = tameable.getPrimitiveOwner();
        if (living == null || living.isSpectator()) {
            return false;
        }
        if (mob.distanceToSqr(living) < (double) (startDistance * startDistance)) {
            return false;
        }
        this.owner = living;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        return owner != null && owner.isAlive()
                && tameable.getFollowState() == PMAttachments.TameableData.STATE_FOLLOWING
                && !mob.getNavigation().isDone()
                && mob.distanceToSqr(owner) > (double) (stopDistance * stopDistance);
    }

    @Override
    public void tick() {
        if (owner == null) {
            return;
        }
        mob.getLookControl().setLookAt(owner, 10.0F, mob.getMaxHeadXRot());
        if (--timeToRecalcPath <= 0) {
            timeToRecalcPath = 10;
            double distSq = mob.distanceToSqr(owner);
            if (distSq > 256.0D) {
                mob.teleportTo(owner.getX() + (mob.getRandom().nextDouble() - 0.5D) * 2.0D,
                        owner.getY(),
                        owner.getZ() + (mob.getRandom().nextDouble() - 0.5D) * 2.0D);
            } else {
                mob.getNavigation().moveTo(owner, speed);
            }
        }
    }

    @Override
    public void stop() {
        owner = null;
        mob.getNavigation().stop();
    }
}
