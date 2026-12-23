package net.daveyx0.primitivemobs.entity.monster;

import net.daveyx0.primitivemobs.config.PMConfig;
import net.daveyx0.primitivemobs.entity.item.ThrownBlockEntity;
import net.daveyx0.primitivemobs.registry.PMRegistry;
import net.daveyx0.primitivemobs.registry.PMSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;

public class TrollagerEntity extends Monster {
    private static final EntityDataAccessor<Integer> DATA_ANIM_STATE =
            SynchedEntityData.defineId(TrollagerEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_STONE =
            SynchedEntityData.defineId(TrollagerEntity.class, EntityDataSerializers.BOOLEAN);

    public TrollagerEntity(EntityType<? extends TrollagerEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MOVEMENT_SPEED, 0.23D)
                .add(Attributes.ATTACK_DAMAGE, 8.0D)
                .add(Attributes.MAX_HEALTH, 50.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.FOLLOW_RANGE, 40.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_ANIM_STATE, 0);
        builder.define(DATA_STONE, false);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new TrollagerAttackGoal(this));
        this.goalSelector.addGoal(3, new MoveTowardsRestrictionGoal(this, 1.0D));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, IronGolem.class, true));
    }

    public int getAnimState() {
        return this.entityData.get(DATA_ANIM_STATE);
    }

    public void setAnimState(int state) {
        this.entityData.set(DATA_ANIM_STATE, state);
    }

    public boolean isStone() {
        return this.entityData.get(DATA_STONE);
    }

    public void setStone(boolean stone) {
        this.entityData.set(DATA_STONE, stone);
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                        MobSpawnType spawnType, @Nullable SpawnGroupData groupData) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, spawnType, groupData);
        if (this.random.nextInt(20) == 0) {
            GoblinEntity goblin = PMRegistry.GOBLIN.get().create(level.getLevel());
            if (goblin != null) {
                goblin.moveTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), 0.0F);
                goblin.finalizeSpawn(level, difficulty, MobSpawnType.JOCKEY, null);
                level.addFreshEntity(goblin);
                goblin.startRiding(this, true);
            }
        }
        return data;
    }

    @Override
    public void aiStep() {
        if (!this.level().isClientSide) {
            boolean inSunlight = this.level().isDay() && this.level().canSeeSky(this.blockPosition());
            setStone(inSunlight);
            if (inSunlight) {
                this.getNavigation().stop();
                this.setDeltaMovement(0.0D, this.getDeltaMovement().y, 0.0D);
                return;
            }
        }
        super.aiStep();
    }

    private static class TrollagerAttackGoal extends Goal {
        private final TrollagerEntity troll;
        private int cooldown;

        TrollagerAttackGoal(TrollagerEntity troll) {
            this.troll = troll;
        }

        @Override
        public boolean canUse() {
            LivingEntity target = troll.getTarget();
            return !troll.isStone() && target != null && target.isAlive();
        }

        @Override
        public void tick() {
            LivingEntity target = troll.getTarget();
            if (target == null) {
                return;
            }
            troll.getLookControl().setLookAt(target, 30.0F, 30.0F);
            double distSq = troll.distanceToSqr(target);
            troll.getNavigation().moveTo(target, 1.1D);

            if (cooldown > 0) {
                cooldown--;
                return;
            }

            if (distSq <= 12.25D) {
                troll.setAnimState(1);
                troll.playSound(PMSounds.TROLLAGER_ATTACK.get(), 1.2F, 0.9F);
                troll.doHurtTarget(target);
                target.knockback(1.4D, troll.getX() - target.getX(), troll.getZ() - target.getZ());
                cooldown = 30;
            } else if (distSq <= 256.0D && troll.getSensing().hasLineOfSight(target)) {
                troll.setAnimState(2);
                troll.playSound(PMSounds.TROLLAGER_ATTACK.get(), 1.2F, 0.7F);
                if (!troll.level().isClientSide) {
                    BlockPos grabPos = troll.blockPosition().below();
                    BlockState state = troll.level().getBlockState(grabPos);
                    if (state.isAir() || state.getDestroySpeed(troll.level(), grabPos) < 0) {
                        state = Blocks.COBBLESTONE.defaultBlockState();
                    } else if (PMConfig.TROLLAGER_DESTRUCTION.get()
                            && troll.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)
                            && !state.is(Blocks.BEDROCK)) {
                        troll.level().destroyBlock(grabPos, false);
                    }
                    ThrownBlockEntity boulder = new ThrownBlockEntity(troll.level(),
                            troll.getX(), troll.getEyeY(), troll.getZ(), troll, state);
                    boulder.setDeltaMovement(
                            (target.getX() - troll.getX()) / 14.0D,
                            (target.getY() - troll.getEyeY()) / 14.0D + 0.35D,
                            (target.getZ() - troll.getZ()) / 14.0D);
                    troll.level().addFreshEntity(boulder);
                }
                cooldown = 70;
            }
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return PMSounds.TROLLAGER_IDLE.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return PMSounds.TROLLAGER_HIT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return PMSounds.TROLLAGER_DEATH.get();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("IsStone", isStone());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setStone(tag.getBoolean("IsStone"));
    }
}
