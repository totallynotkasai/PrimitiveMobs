package net.daveyx0.primitivemobs.entity.ai;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

/**
 * Absorbed MultiMob goal: random airborne wandering using MoveControl (works cleanly with FlyingMoveControl).
 */
public class FlyingAroundGoal extends Goal {
    private final Mob mob;
    private final double range;
    private final double speed;

    public FlyingAroundGoal(Mob mob, double range, double speed) {
        this.mob = mob;
        this.range = range;
        this.speed = speed;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        return !mob.getMoveControl().hasWanted() && mob.getRandom().nextInt(7) == 0;
    }

    @Override
    public boolean canContinueToUse() {
        return false;
    }

    @Override
    public void start() {
        RandomSource random = mob.getRandom();
        double x = mob.getX() + (random.nextDouble() * 2.0D - 1.0D) * range;
        double y = mob.getY() + (random.nextDouble() * 2.0D - 1.0D) * (range * 0.5D);
        double z = mob.getZ() + (random.nextDouble() * 2.0D - 1.0D) * range;
        BlockPos target = BlockPos.containing(x, y, z);
        if (mob.level().isEmptyBlock(target)) {
            mob.getMoveControl().setWantedPosition(x, y, z, speed);
        }
    }
}
