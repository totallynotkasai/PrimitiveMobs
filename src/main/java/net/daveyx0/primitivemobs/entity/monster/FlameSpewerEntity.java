package net.daveyx0.primitivemobs.entity.monster;

import net.daveyx0.primitivemobs.entity.item.FlameSpitEntity;
import net.daveyx0.primitivemobs.registry.PMSounds;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;

public class FlameSpewerEntity extends Monster implements RangedAttackMob {
    private static final EntityDataAccessor<Integer> DATA_ATTACK_TIME =
            SynchedEntityData.defineId(FlameSpewerEntity.class, EntityDataSerializers.INT);

    public FlameSpewerEntity(EntityType<? extends FlameSpewerEntity> type, Level level) {
        super(type, level);
        this.setPathfindingMalus(PathType.LAVA, 10.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.ATTACK_DAMAGE, 6.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.23D)
                .add(Attributes.FOLLOW_RANGE, 48.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_ATTACK_TIME, 10);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(2, new FlameSpewGoal(this));
        this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    @Override
    public boolean isSensitiveToWater() {
        return true;
    }

    public int getAttackTime() {
        return this.entityData.get(DATA_ATTACK_TIME);
    }

    public void setAttackTime(int value) {
        this.entityData.set(DATA_ATTACK_TIME, value);
    }

    @Override
    public void performRangedAttack(LivingEntity target, float velocity) {
        Vec3 dir = new Vec3(
                target.getX() - this.getX(),
                target.getY(0.5D) - this.getEyeY(),
                target.getZ() - this.getZ());
        FlameSpitEntity spit = new FlameSpitEntity(this.level(), this, dir);
        this.level().addFreshEntity(spit);
        this.playSound(SoundEvents.BLAZE_SHOOT, 1.0F, 1.0F);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return PMSounds.FLAME_SPEWER_IDLE.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.SQUID_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.SQUID_DEATH;
    }

    private static class FlameSpewGoal extends Goal {
        private final FlameSpewerEntity mob;
        private int cooldown = 20;

        FlameSpewGoal(FlameSpewerEntity mob) {
            this.mob = mob;
        }

        @Override
        public boolean canUse() {
            LivingEntity target = mob.getTarget();
            return target != null && target.isAlive() && mob.distanceToSqr(target) < 400.0D;
        }

        @Override
        public void tick() {
            LivingEntity target = mob.getTarget();
            if (target == null) {
                return;
            }
            mob.getLookControl().setLookAt(target, 30.0F, 30.0F);
            mob.setAttackTime(cooldown);
            if (--cooldown <= 0 && mob.getSensing().hasLineOfSight(target)) {
                mob.performRangedAttack(target, 1.0F);
                cooldown = 35;
            }
        }
    }
}
