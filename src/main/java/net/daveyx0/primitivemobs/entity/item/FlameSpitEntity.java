package net.daveyx0.primitivemobs.entity.item;

import net.daveyx0.primitivemobs.registry.PMRegistry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class FlameSpitEntity extends SmallFireball {
    public FlameSpitEntity(EntityType<? extends FlameSpitEntity> type, Level level) {
        super(type, level);
    }

    public FlameSpitEntity(Level level, LivingEntity shooter, Vec3 velocity) {
        super(PMRegistry.FLAME_SPIT.get(), level);
        this.setOwner(shooter);
        this.setPos(shooter.getX(), shooter.getEyeY() - 0.1D, shooter.getZ());
        this.setDeltaMovement(velocity.normalize().scale(0.65D));
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            for (int i = 0; i < 4; i++) {
                this.level().addParticle(ParticleTypes.FLAME,
                        this.getX() + (random.nextDouble() - 0.5D) * 0.2D,
                        this.getY() + (random.nextDouble() - 0.5D) * 0.2D,
                        this.getZ() + (random.nextDouble() - 0.5D) * 0.2D,
                        0.0D, 0.0D, 0.0D);
            }
        }
        if (this.tickCount > 35) {
            this.discard();
        }
    }
}
