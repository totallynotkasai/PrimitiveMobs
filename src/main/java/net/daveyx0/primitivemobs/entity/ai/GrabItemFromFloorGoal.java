package net.daveyx0.primitivemobs.entity.ai;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;

import java.util.EnumSet;
import java.util.List;
import java.util.function.Predicate;

/**
 * Absorbed MultiMob goal: picks up matching dropped items into the mob's hand.
 */
public class GrabItemFromFloorGoal extends Goal {
    private final Mob mob;
    private final double range;
    private final double speed;
    private final Predicate<ItemStack> filter;
    private final InteractionHand hand;
    private ItemEntity targetItem;

    public GrabItemFromFloorGoal(Mob mob, double range, double speed, InteractionHand hand, Predicate<ItemStack> filter) {
        this.mob = mob;
        this.range = range;
        this.speed = speed;
        this.hand = hand;
        this.filter = filter;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (!mob.getItemInHand(hand).isEmpty()) {
            return false;
        }
        List<ItemEntity> items = mob.level().getEntitiesOfClass(ItemEntity.class,
                mob.getBoundingBox().inflate(range),
                item -> item.isAlive() && !item.getItem().isEmpty() && filter.test(item.getItem()));
        if (items.isEmpty()) {
            return false;
        }
        targetItem = items.get(0);
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        return targetItem != null && targetItem.isAlive() && mob.getItemInHand(hand).isEmpty();
    }

    @Override
    public void tick() {
        if (targetItem == null) {
            return;
        }
        mob.getNavigation().moveTo(targetItem, speed);
        if (mob.distanceToSqr(targetItem) < 2.25D) {
            ItemStack taken = targetItem.getItem().split(1);
            mob.setItemInHand(hand, taken);
            if (targetItem.getItem().isEmpty()) {
                targetItem.discard();
            }
            targetItem = null;
        }
    }

    @Override
    public void stop() {
        targetItem = null;
    }
}
