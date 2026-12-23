package net.daveyx0.primitivemobs.entity.monster;

import net.daveyx0.primitivemobs.entity.ai.FlyingAroundGoal;
import net.daveyx0.primitivemobs.registry.PMSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;

public class VoidEyeEntity extends Monster {
    private static final EntityDataAccessor<Integer> DATA_TARGET_ID =
            SynchedEntityData.defineId(VoidEyeEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_SEEN =
            SynchedEntityData.defineId(VoidEyeEntity.class, EntityDataSerializers.BOOLEAN);

    private int beamTicks;

    public VoidEyeEntity(EntityType<? extends VoidEyeEntity> type, Level level) {
        super(type, level);
        this.moveControl = new FlyingMoveControl(this, 10, true);
        this.setNoGravity(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.ATTACK_DAMAGE, 5.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.30D)
                .add(Attributes.FLYING_SPEED, 0.45D)
                .add(Attributes.FOLLOW_RANGE, 30.0D)
                .add(Attributes.MAX_HEALTH, 15.0D);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        FlyingPathNavigation nav = new FlyingPathNavigation(this, level);
        nav.setCanOpenDoors(false);
        nav.setCanFloat(true);
        return nav;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_TARGET_ID, 0);
        builder.define(DATA_SEEN, false);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new VoidEyeBeamGoal(this));
        this.goalSelector.addGoal(2, new FlyingAroundGoal(this, 8.0D, 0.7D));
        this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    public int getActiveTargetId() {
        return this.entityData.get(DATA_TARGET_ID);
    }

    public void setActiveTargetId(int id) {
        this.entityData.set(DATA_TARGET_ID, id);
    }

    public boolean isSeenByPlayer() {
        return this.entityData.get(DATA_SEEN);
    }

    public void setSeenByPlayer(boolean seen) {
        this.entityData.set(DATA_SEEN, seen);
    }

    @Nullable
    public LivingEntity getBeamTarget() {
        int id = getActiveTargetId();
        if (id == 0) {
            return null;
        }
        Entity e = this.level().getEntity(id);
        return e instanceof LivingEntity living ? living : null;
    }

    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {}

    @Override
    protected SoundEvent getAmbientSound() {
        return PMSounds.VOID_EYE_IDLE.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ENDERMAN_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENDERMAN_DEATH;
    }

    private static class VoidEyeBeamGoal extends Goal {
        private final VoidEyeEntity eye;

        VoidEyeBeamGoal(VoidEyeEntity eye) {
            this.eye = eye;
        }

        @Override
        public boolean canUse() {
            LivingEntity target = eye.getTarget();
            return target != null && target.isAlive() && eye.distanceToSqr(target) < 324.0D;
        }

        @Override
        public void stop() {
            eye.setActiveTargetId(0);
            eye.beamTicks = 0;
        }

        @Override
        public void tick() {
            LivingEntity target = eye.getTarget();
            if (target == null || !eye.getSensing().hasLineOfSight(target)) {
                eye.setActiveTargetId(0);
                eye.beamTicks = 0;
                return;
            }
            eye.getLookControl().setLookAt(target, 30.0F, 30.0F);
            eye.setActiveTargetId(target.getId());
            eye.beamTicks++;
            if (eye.beamTicks >= 40) {
                if (!eye.level().isClientSide) {
                    target.hurt(eye.damageSources().magic(), eye.isSeenByPlayer() ? 2.5F : 5.0F);
                    target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0));
                    target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 80, 0));
                }
                eye.beamTicks = 0;
            }
        }
    }
}
