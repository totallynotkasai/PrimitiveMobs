package net.daveyx0.primitivemobs.entity.monster;

import net.daveyx0.primitivemobs.config.PMConfig;
import net.daveyx0.primitivemobs.registry.PMRegistry;
import net.daveyx0.primitivemobs.registry.PMSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

import javax.annotation.Nullable;

public class MotherSpiderEntity extends Spider {
    private static final EntityDataAccessor<Boolean> DATA_ANGRY =
            SynchedEntityData.defineId(MotherSpiderEntity.class, EntityDataSerializers.BOOLEAN);

    public MotherSpiderEntity(EntityType<? extends MotherSpiderEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Spider.createAttributes()
                .add(Attributes.MAX_HEALTH, 30.0D)
                .add(Attributes.ATTACK_DAMAGE, 4.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_ANGRY, false);
    }

    public boolean isAngry() {
        return this.entityData.get(DATA_ANGRY);
    }

    public void setAngry(boolean angry) {
        this.entityData.set(DATA_ANGRY, angry);
        this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(angry ? 6.0D : 4.0D);
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                        MobSpawnType spawnType, @Nullable SpawnGroupData groupData) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, spawnType, groupData);
        int maxSize = PMConfig.MAX_SPIDER_FAMILY_SIZE.get();
        if (maxSize > 0) {
            int count = Math.min(maxSize, 2 + this.random.nextInt(Math.max(1, maxSize - 1)));
            for (int i = 0; i < count; i++) {
                BabySpiderEntity baby = PMRegistry.BABY_SPIDER.get().create(level.getLevel());
                if (baby != null) {
                    baby.moveTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), 0.0F);
                    baby.setMotherUuid(this.getUUID());
                    if (i == 0) {
                        baby.startRiding(this, true);
                    }
                    level.addFreshEntity(baby);
                }
            }
        }
        return data;
    }

    @Override
    public void tick() {
        super.tick();
        this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(this.isVehicle() ? 0.18D : 0.30D);
        if (this.level().isClientSide && isAngry() && this.random.nextInt(4) == 0) {
            this.level().addParticle(ParticleTypes.SMOKE,
                    this.getX() + (random.nextDouble() - 0.5D),
                    this.getY() + random.nextDouble(),
                    this.getZ() + (random.nextDouble() - 0.5D),
                    0.0D, 0.0D, 0.0D);
        }
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return PMSounds.MOTHER_SPIDER_SCREECH.get();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Angry", isAngry());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setAngry(tag.getBoolean("Angry"));
    }
}
