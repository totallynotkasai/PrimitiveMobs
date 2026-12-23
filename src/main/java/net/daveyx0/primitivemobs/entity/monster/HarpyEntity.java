package net.daveyx0.primitivemobs.entity.monster;

import net.daveyx0.primitivemobs.entity.ai.FlyingAroundGoal;
import net.daveyx0.primitivemobs.registry.PMSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class HarpyEntity extends Monster {
    public HarpyEntity(EntityType<? extends HarpyEntity> type, Level level) {
        super(type, level);
        this.moveControl = new FlyingMoveControl(this, 10, true);
        this.setNoGravity(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.FLYING_SPEED, 0.50D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.ATTACK_DAMAGE, 4.0D);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        FlyingPathNavigation nav = new FlyingPathNavigation(this, level);
        nav.setCanOpenDoors(false);
        nav.setCanFloat(true);
        return nav;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new HarpyLiftGoal(this));
        this.goalSelector.addGoal(2, new FlyingAroundGoal(this, 10.0D, 0.8D));
        this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public void tick() {
        super.tick();
        if (this.isVehicle()) {
            this.setDeltaMovement(this.getDeltaMovement().x * 0.9D, 0.25D, this.getDeltaMovement().z * 0.9D);
            if (!this.level().isClientSide
                    && (heightAboveGround() >= 18 || !this.level().isEmptyBlock(this.blockPosition().above(2)))) {
                this.ejectPassengers();
            }
        }
    }

    private int heightAboveGround() {
        BlockPos pos = this.blockPosition();
        for (int i = 1; i < 40; i++) {
            if (!this.level().isEmptyBlock(pos.below(i))) {
                return i;
            }
        }
        return 20;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!this.level().isClientSide && this.isVehicle()) {
            this.ejectPassengers();
        }
        return super.hurt(source, amount);
    }

    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {}

    @Override
    protected SoundEvent getAmbientSound() {
        return PMSounds.HARPY_IDLE.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return PMSounds.HARPY_HURT.get();
    }

    private static class HarpyLiftGoal extends Goal {
        private final HarpyEntity harpy;

        HarpyLiftGoal(HarpyEntity harpy) {
            this.harpy = harpy;
        }

        @Override
        public boolean canUse() {
            LivingEntity target = harpy.getTarget();
            return target != null && target.isAlive() && !harpy.isVehicle();
        }

        @Override
        public void tick() {
            LivingEntity target = harpy.getTarget();
            if (target == null) {
                return;
            }
            harpy.getMoveControl().setWantedPosition(target.getX(), target.getY() + 0.5D, target.getZ(), 1.35D);
            if (harpy.distanceToSqr(target) < 3.2D && !target.isPassenger()) {
                harpy.doHurtTarget(target);
                if (!harpy.level().isClientSide && harpy.random.nextInt(3) == 0) {
                    target.startRiding(harpy, true);
                }
            }
        }
    }
}
