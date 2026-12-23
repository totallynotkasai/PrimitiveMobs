package net.daveyx0.primitivemobs.entity.item;

import net.daveyx0.primitivemobs.config.PMConfig;
import net.daveyx0.primitivemobs.registry.PMRegistry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;

public class PrimitiveTntEntity extends Entity {
    private static final EntityDataAccessor<Integer> DATA_FUSE =
            SynchedEntityData.defineId(PrimitiveTntEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> DATA_STRENGTH =
            SynchedEntityData.defineId(PrimitiveTntEntity.class, EntityDataSerializers.FLOAT);

    @Nullable
    private LivingEntity owner;

    public PrimitiveTntEntity(EntityType<? extends PrimitiveTntEntity> type, Level level) {
        super(type, level);
        this.blocksBuilding = true;
    }

    public PrimitiveTntEntity(Level level, double x, double y, double z, @Nullable LivingEntity owner, float strength, int fuse) {
        this(PMRegistry.PRIMITIVE_TNT.get(), level);
        this.setPos(x, y, z);
        double angle = level.random.nextDouble() * (Math.PI * 2.0D);
        this.setDeltaMovement(-Math.sin(angle) * 0.02D, 0.2D, -Math.cos(angle) * 0.02D);
        this.setFuse(fuse);
        this.setStrength(strength);
        this.xo = x;
        this.yo = y;
        this.zo = z;
        this.owner = owner;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_FUSE, 60);
        builder.define(DATA_STRENGTH, 1.5F);
    }

    @Override
    protected MovementEmission getMovementEmission() {
        return MovementEmission.NONE;
    }

    @Override
    public boolean isPickable() {
        return !this.isRemoved();
    }

    @Override
    public void tick() {
        this.applyGravity();
        this.move(MoverType.SELF, this.getDeltaMovement());
        this.setDeltaMovement(this.getDeltaMovement().scale(0.98D));
        if (this.onGround()) {
            this.setDeltaMovement(this.getDeltaMovement().multiply(0.7D, -0.5D, 0.7D));
        }

        int fuse = getFuse() - 1;
        setFuse(fuse);
        if (fuse <= 0) {
            this.discard();
            if (!this.level().isClientSide) {
                boolean destroyBlocks = PMConfig.FESTIVE_CREEPER_DESTRUCTION.get()
                        && this.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
                Level.ExplosionInteraction interaction = destroyBlocks
                        ? Level.ExplosionInteraction.TNT
                        : Level.ExplosionInteraction.NONE;
                this.level().explode(this, this.getX(), this.getY(0.0625D), this.getZ(), getStrength(), interaction);
            }
        } else {
            this.updateInWaterStateAndDoFluidPushing();
            if (this.level().isClientSide) {
                this.level().addParticle(ParticleTypes.SMOKE, this.getX(), this.getY() + 0.5D, this.getZ(), 0.0D, 0.0D, 0.0D);
            }
        }
    }

    @Override
    protected double getDefaultGravity() {
        return 0.04D;
    }

    public int getFuse() {
        return this.entityData.get(DATA_FUSE);
    }

    public void setFuse(int fuse) {
        this.entityData.set(DATA_FUSE, fuse);
    }

    public float getStrength() {
        return this.entityData.get(DATA_STRENGTH);
    }

    public void setStrength(float strength) {
        this.entityData.set(DATA_STRENGTH, strength);
    }

    @Nullable
    public LivingEntity getOwner() {
        return owner;
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putShort("Fuse", (short) getFuse());
        tag.putFloat("Strength", getStrength());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        setFuse(tag.getShort("Fuse"));
        if (tag.contains("Strength")) {
            setStrength(tag.getFloat("Strength"));
        }
    }
}
