package net.daveyx0.primitivemobs.entity.ai;

import net.daveyx0.primitivemobs.config.PMConfig;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.EnumSet;
import java.util.function.Predicate;

/**
 * Absorbed MultiMob goal: sneaky item theft from nearby players (honors PMConfig.GOBLIN_ITEM_THEFT).
 */
public class StealFromPlayerGoal extends Goal {
    private final PathfinderMob mob;
    private final double speed;
    private final Predicate<ItemStack> stealFilter;
    private Player victim;
    private int stealCooldown;

    public StealFromPlayerGoal(PathfinderMob mob, double speed, Predicate<ItemStack> stealFilter) {
        this.mob = mob;
        this.speed = speed;
        this.stealFilter = stealFilter;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (!PMConfig.GOBLIN_ITEM_THEFT.get() || stealCooldown > 0) {
            if (stealCooldown > 0) {
                stealCooldown--;
            }
            return false;
        }
        if (!mob.getMainHandItem().isEmpty()) {
            return false;
        }
        Player nearest = mob.level().getNearestPlayer(mob, 10.0D);
        if (nearest == null || nearest.isCreative() || nearest.isSpectator()) {
            return false;
        }
        if (findStealableSlot(nearest) == -1) {
            return false;
        }
        victim = nearest;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        return victim != null && victim.isAlive() && !victim.isCreative()
                && mob.getMainHandItem().isEmpty() && mob.distanceToSqr(victim) < 196.0D;
    }

    @Override
    public void tick() {
        if (victim == null) {
            return;
        }
        mob.getLookControl().setLookAt(victim, 30.0F, 30.0F);
        mob.getNavigation().moveTo(victim, speed);
        if (mob.distanceToSqr(victim) < 4.0D) {
            int slot = findStealableSlot(victim);
            if (slot != -1) {
                ItemStack stack = victim.getInventory().getItem(slot);
                ItemStack stolen = stack.split(1);
                mob.setItemInHand(InteractionHand.MAIN_HAND, stolen);
                mob.swing(InteractionHand.MAIN_HAND);
                stealCooldown = 200;
            }
            victim = null;
        }
    }

    @Override
    public void stop() {
        victim = null;
    }

    private int findStealableSlot(Player player) {
        for (int i = 0; i < player.getInventory().items.size(); i++) {
            ItemStack stack = player.getInventory().items.get(i);
            if (!stack.isEmpty() && stealFilter.test(stack)) {
                return i;
            }
        }
        return -1;
    }
}
