package net.daveyx0.primitivemobs.entity.monster;

import net.daveyx0.primitivemobs.config.PMConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.SwellGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.animal.Ocelot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Collection;

public class RocketCreeperEntity extends PrimitiveCreeperBase {
    private static final EntityDataAccessor<Boolean> DATA_ROCKET =
            SynchedEntityData.defineId(RocketCreeperEntity.class, EntityDataSerializers.BOOLEAN);

    private int fuseChargeTicks;

    public RocketCreeperEntity(EntityType<? extends RocketCreeperEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PrimitiveCreeperBase.createBaseAttributes().add(Attributes.MOVEMENT_SPEED, 0.35D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_ROCKET, false);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new SwellGoal(this));
        this.goalSelector.addGoal(3, new AvoidEntityGoal<>(this, Ocelot.class, 6.0F, 1.0D, 1.2D));
        this.goalSelector.addGoal(3, new AvoidEntityGoal<>(this, Cat.class, 6.0F, 1.0D, 1.2D));
        this.goalSelector.addGoal(4, new MeleeAttackGoal(this, 1.0D, false));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.targetSelector.addGoal(2, new HurtByTargetGoal(this));
    }

    public boolean isRocket() {
        return this.entityData.get(DATA_ROCKET);
    }

    public void setRocket(boolean rocket) {
        this.entityData.set(DATA_ROCKET, rocket);
    }

    private boolean hasClearanceAbove(Entity target) {
        if (PMConfig.ROCKET_CREEPER_ALWAYS_JUMP.get()) {
            return true;
        }
        BlockPos start = this.blockPosition().above();
        for (int i = 0; i < 5; i++) {
            if (!this.level().getBlockState(start.above(i)).isAir()) {
                return false;
            }
        }
        return this.getSensing().hasLineOfSight(target);
    }

    @Override
    public void tick() {
        LivingEntity target = this.getTarget();
        if (target != null && this.distanceToSqr(target) > 25.0D) {
            this.setSwellDir(-1);
        }

        if (this.getSwellDir() > 0) {
            fuseChargeTicks++;
        } else {
            fuseChargeTicks = 0;
        }

        if (fuseChargeTicks > 15 && this.isAlive() && target != null && this.onGround() && hasClearanceAbove(target)) {
            this.playSound(SoundEvents.FIREWORK_ROCKET_LAUNCH, 1.0F, 0.5F);
            this.setDeltaMovement(
                    (target.getX() - this.getX()) / 6.0D,
                    1.15D,
                    (target.getZ() - this.getZ()) / 6.0D);
            this.setRocket(true);
            this.fuseChargeTicks = 0;
            this.setSwellDir(-1);
        }

        if (this.isRocket() && this.level().isClientSide) {
            this.level().addParticle(ParticleTypes.SMOKE, this.getX(), this.getY(), this.getZ(), 0.0D, -0.05D, 0.0D);
        }

        super.tick();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        if (!isRocket()) {
            super.playStepSound(pos, state);
        }
    }

    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
        if (this.isRocket()) {
            detonateRocket();
            return false;
        }
        return false;
    }

    private void detonateRocket() {
        if (this.level().isClientSide) {
            return;
        }
        boolean destroy = this.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
        float mult = this.isPowered() ? 2.0F : 1.0F;
        if (isPrimitiveTamed()) {
            this.setRocket(false);
            this.hurt(this.damageSources().generic(), 1.0F);
        } else {
            this.discard();
        }
        this.level().explode(this, this.getX(), this.getY(), this.getZ(), 3.0F * mult,
                destroy ? Level.ExplosionInteraction.MOB : Level.ExplosionInteraction.NONE);
        spawnLingeringEffects();
    }

    private void spawnLingeringEffects() {
        Collection<MobEffectInstance> effects = this.getActiveEffects();
        if (!effects.isEmpty()) {
            AreaEffectCloud cloud = new AreaEffectCloud(this.level(), this.getX(), this.getY(), this.getZ());
            cloud.setRadius(2.5F);
            cloud.setRadiusOnUse(-0.5F);
            cloud.setWaitTime(10);
            cloud.setDuration(cloud.getDuration() / 2);
            cloud.setRadiusPerTick(-cloud.getRadius() / (float) cloud.getDuration());
            for (MobEffectInstance effect : effects) {
                cloud.addEffect(new MobEffectInstance(effect));
            }
            this.level().addFreshEntity(cloud);
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Rocket", isRocket());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setRocket(tag.getBoolean("Rocket"));
    }
}
