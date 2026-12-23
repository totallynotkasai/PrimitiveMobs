package net.daveyx0.primitivemobs.entity.ai;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/**
 * Absorbed MultiMob goal: causes a mob to step back / kite away from a target within {@code maxDistance}.
 */
public class BackOffFromEntityGoal extends Goal {
    private final PathfinderMob mob;
    private final double maxDistance;
    private final boolean fleeWhenTargeted;
    private final double speedModifier;
    private LivingEntity threat;
    private Vec3 retreatPos;

    public BackOffFromEntityGoal(PathfinderMob mob, double maxDistance, boolean fleeWhenTargeted) {
        this(mob, maxDistance, fleeWhenTargeted, 1.15D);
    }

    public BackOffFromEntityGoal(PathfinderMob mob, double maxDistance, boolean fleeWhenTargeted, double speedModifier) {
        this.mob = mob;
        this.maxDistance = maxDistance;
        this.fleeWhenTargeted = fleeWhenTargeted;
        this.speedModifier = speedModifier;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        LivingEntity target = mob.getTarget();
        if (target == null || !target.isAlive()) {
            return false;
        }
        if (mob.distanceTo(target) > maxDistance) {
            return false;
        }
        if (fleeWhenTargeted && mob.getLastHurtByMob() != target && mob.distanceTo(target) > maxDistance * 0.5D) {
            return false;
        }
        Vec3 away = DefaultRandomPos.getPosAway(mob, 8, 4, target.position());
        if (away == null) {
            return false;
        }
        this.threat = target;
        this.retreatPos = away;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        return threat != null && threat.isAlive() && !mob.getNavigation().isDone() && mob.distanceTo(threat) < maxDistance + 2.0D;
    }

    @Override
    public void start() {
        if (retreatPos != null) {
            mob.getNavigation().moveTo(retreatPos.x, retreatPos.y, retreatPos.z, speedModifier);
        }
    }

    @Override
    public void stop() {
        threat = null;
        retreatPos = null;
    }
}
