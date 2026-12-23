package net.daveyx0.primitivemobs.entity.monster;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.Squid;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.PathType;

public class LilyLurkerEntity extends Monster {
    private static final EntityDataAccessor<Boolean> DATA_CAMOUFLAGED =
            SynchedEntityData.defineId(LilyLurkerEntity.class, EntityDataSerializers.BOOLEAN);

    private int aggroTimer;

    public LilyLurkerEntity(EntityType<? extends LilyLurkerEntity> type, Level level) {
        super(type, level);
        this.setPathfindingMalus(PathType.WATER, 0.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.ATTACK_DAMAGE, 4.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.30D)
                .add(Attributes.FOLLOW_RANGE, 24.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_CAMOUFLAGED, true);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.15D, false));
        this.goalSelector.addGoal(2, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(3, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Squid.class, true));
    }

    public boolean isCamouflaged() {
        return this.entityData.get(DATA_CAMOUFLAGED);
    }

    public void setCamouflaged(boolean camouflaged) {
        this.entityData.set(DATA_CAMOUFLAGED, camouflaged);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide) {
            LivingEntity target = this.getTarget();
            if (isCamouflaged()) {
                this.setDeltaMovement(0.0D, this.isInWater() ? 0.02D : this.getDeltaMovement().y, 0.0D);
                if (target != null && this.distanceToSqr(target) < 12.25D) {
                    setCamouflaged(false);
                    aggroTimer = 200;
                }
            } else {
                if (target == null || !target.isAlive() || this.distanceToSqr(target) > 100.0D) {
                    if (--aggroTimer <= 0 && this.isInWater()) {
                        setCamouflaged(true);
                    }
                } else {
                    aggroTimer = 200;
                }
            }
        }
    }

    @Override
    public boolean canCollideWith(Entity entity) {
        return isCamouflaged() || super.canCollideWith(entity);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Camouflaged", isCamouflaged());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setCamouflaged(tag.getBoolean("Camouflaged"));
    }
}
