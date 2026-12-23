package net.daveyx0.primitivemobs.entity.item;

import net.daveyx0.primitivemobs.registry.PMRegistry;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

public class SpiderEggEntity extends PrimitiveThrowableEggEntity {
    public SpiderEggEntity(EntityType<? extends SpiderEggEntity> type, Level level) {
        super(type, level);
    }

    public SpiderEggEntity(Level level, LivingEntity shooter) {
        super(PMRegistry.SPIDER_EGG_ENTITY.get(), level, shooter, PMRegistry.BABY_SPIDER.get(), 1);
        this.setItem(PMRegistry.SPIDER_EGG.get().getDefaultInstance());
    }

    public SpiderEggEntity(Level level, double x, double y, double z) {
        super(PMRegistry.SPIDER_EGG_ENTITY.get(), level, x, y, z, PMRegistry.BABY_SPIDER.get(), 1);
        this.setItem(PMRegistry.SPIDER_EGG.get().getDefaultInstance());
    }

    @Override
    protected Item getDefaultItem() {
        return PMRegistry.SPIDER_EGG.get();
    }

    @Override
    protected void onHit(HitResult result) {
        if (!this.level().isClientSide) {
            ItemEntity shell = new ItemEntity(this.level(), this.getX(), this.getY() + 0.5D, this.getZ(),
                    new ItemStack(PMRegistry.SPIDER_EGGSHELL.get()));
            shell.setDefaultPickUpDelay();
            this.level().addFreshEntity(shell);
        }
        super.onHit(result);
    }
}
