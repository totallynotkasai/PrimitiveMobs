package net.daveyx0.primitivemobs.entity.monster;

import net.daveyx0.primitivemobs.registry.PMSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

import javax.annotation.Nullable;

public class BrainSlimeEntity extends Slime {
    private static final EntityDataAccessor<Integer> DATA_SATURATION =
            SynchedEntityData.defineId(BrainSlimeEntity.class, EntityDataSerializers.INT);

    private int attackCooldown;
    public float suckingProgress;
    public float prevSuckingProgress;

    public BrainSlimeEntity(EntityType<? extends BrainSlimeEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Slime.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 8.0D)
                .add(Attributes.ATTACK_DAMAGE, 3.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.35D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_SATURATION, 0);
    }

    public int getSaturation() {
        return this.entityData.get(DATA_SATURATION);
    }

    public void setSaturation(int value) {
        this.entityData.set(DATA_SATURATION, value);
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                        MobSpawnType spawnType, @Nullable SpawnGroupData groupData) {
        int size = 1 + this.random.nextInt(2);
        this.setSize(size, true);
        return super.finalizeSpawn(level, difficulty, spawnType, groupData);
    }

    @Override
    public void tick() {
        prevSuckingProgress = suckingProgress;
        if (attackCooldown > 0) {
            attackCooldown--;
        }

        if (getSaturation() >= 10) {
            setSaturation(getSaturation() + 1);
            if (getSaturation() >= 100 && !this.level().isClientSide) {
                this.setSize(Math.min(4, this.getSize() + 1), true);
                setSaturation(0);
                attackCooldown = 50;
            }
        }

        if (this.isPassenger()) {
            suckingProgress += 0.2F;
            if (!this.level().isClientSide && attackCooldown <= 0) {
                Entity vehicle = this.getRootVehicle();
                if (vehicle instanceof LivingEntity victim && canDrainBrain(victim)) {
                    drainHelmetOrDamage(victim);
                    setSaturation(getSaturation() + 1);
                    attackCooldown = 22;
                } else {
                    this.stopRiding();
                    attackCooldown = 20;
                }
            }
        } else {
            suckingProgress *= 0.85F;
            if (!this.level().isClientSide && attackCooldown <= 0 && getSaturation() < 10) {
                LivingEntity target = this.getTarget();
                if (target != null && target.isAlive() && canDrainBrain(target) && this.distanceToSqr(target) < 4.5D) {
                    this.playSound(PMSounds.BRAIN_SLIME_CHARGE.get(), 1.0F, 1.0F);
                    this.startRiding(target, true);
                    attackCooldown = 10;
                }
            }
        }

        super.tick();
    }

    private boolean canDrainBrain(LivingEntity entity) {
        if (entity instanceof Slime) return false;
        if (entity instanceof TamableAnimal tame && tame.isTame()) return false;
        if (entity instanceof Player player && (player.isCreative() || player.isSpectator())) return false;
        return !entity.isInvertedHealAndHarm();
    }

    private void drainHelmetOrDamage(LivingEntity victim) {
        int damage = Math.max(1, (this.getSize() + 1) / 2);
        ItemStack helmet = victim.getItemBySlot(EquipmentSlot.HEAD);
        if (!helmet.isEmpty() && helmet.isDamageableItem()) {
            helmet.hurtAndBreak(damage, victim, EquipmentSlot.HEAD);
        } else if (victim.hurt(this.damageSources().mobAttack(this), Math.max(2.0F, damage * 1.5F))) {
            this.playSound(SoundEvents.SLIME_ATTACK, 1.0F, 1.0F);
        }
        if (this.level().isClientSide) {
            this.level().addParticle(ParticleTypes.SMOKE, this.getX(), this.getY(), this.getZ(), 0.0D, 0.05D, 0.0D);
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.isPassenger()) {
            this.stopRiding();
            attackCooldown = 15;
        }
        return super.hurt(source, amount);
    }

    @Override
    public void playerTouch(Player entity) {
        // Brain Slime latches on instead of normal slime bump damage
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Saturation", getSaturation());
        tag.putInt("CurrentAttackDelay", attackCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setSaturation(tag.getInt("Saturation"));
        attackCooldown = tag.getInt("CurrentAttackDelay");
    }
}
