package net.daveyx0.primitivemobs.entity.monster;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class MimicEntity extends Monster {
    private static final EntityDataAccessor<BlockState> DATA_CHEST =
            SynchedEntityData.defineId(MimicEntity.class, EntityDataSerializers.BLOCK_STATE);

    public float nomProgress;
    public float prevNomProgress;
    private boolean explode;
    private int explosionTimer;

    public MimicEntity(EntityType<? extends MimicEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 40.0D)
                .add(Attributes.FOLLOW_RANGE, 40.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.40D)
                .add(Attributes.ATTACK_DAMAGE, 7.0D)
                .add(Attributes.ARMOR, 10.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.8D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_CHEST, Blocks.CHEST.defaultBlockState());
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15D, false));
        this.goalSelector.addGoal(3, new MoveTowardsRestrictionGoal(this, 1.0D));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    public BlockState getChestState() {
        return this.entityData.get(DATA_CHEST);
    }

    public void setChestState(BlockState state) {
        this.entityData.set(DATA_CHEST, state);
    }

    public void setToExplode() {
        this.explode = true;
    }

    @Override
    public void tick() {
        prevNomProgress = nomProgress;
        super.tick();
        if (this.onGround() && this.getDeltaMovement().horizontalDistanceSqr() > 0.0025D) {
            this.setDeltaMovement(this.getDeltaMovement().x, 0.36D, this.getDeltaMovement().z);
        }
        nomProgress += 0.35F;

        if (this.level().isClientSide && this.random.nextInt(80) == 0) {
            this.level().addParticle(ParticleTypes.SPLASH,
                    this.getX(), this.getY() + 0.35D, this.getZ(), 0.0D, 0.0D, 0.0D);
        }

        if (explode) {
            this.getNavigation().stop();
            if (this.level().isClientSide) {
                this.level().addParticle(ParticleTypes.LARGE_SMOKE,
                        this.getX() + (random.nextDouble() - 0.5D),
                        this.getY() + 0.8D,
                        this.getZ() + (random.nextDouble() - 0.5D),
                        0.0D, 0.05D, 0.0D);
            }
            if (explosionTimer == 0) {
                this.playSound(SoundEvents.CREEPER_PRIMED, 1.0F, 1.0F);
            } else if (explosionTimer >= 40 && !this.level().isClientSide) {
                boolean grief = this.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
                this.level().explode(this, this.getX(), this.getY(), this.getZ(), 2.0F,
                        grief ? Level.ExplosionInteraction.MOB : Level.ExplosionInteraction.NONE);
                this.discard();
            }
            explosionTimer++;
        }
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.WOOD_HIT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.WOOD_BREAK;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.put("ChestState", NbtUtils.writeBlockState(getChestState()));
        tag.putBoolean("Explode", explode);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("ChestState")) {
            setChestState(NbtUtils.readBlockState(this.level().holderLookup(Registries.BLOCK), tag.getCompound("ChestState")));
        }
        explode = tag.getBoolean("Explode");
    }
}
