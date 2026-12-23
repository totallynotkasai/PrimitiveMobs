package net.daveyx0.primitivemobs.entity.monster;

import net.daveyx0.primitivemobs.entity.TameablePrimitiveMob;
import net.daveyx0.primitivemobs.entity.ai.CustomFollowOwnerGoal;
import net.daveyx0.primitivemobs.entity.ai.CustomOwnerHurtByTargetGoal;
import net.daveyx0.primitivemobs.entity.ai.CustomOwnerHurtTargetGoal;
import net.daveyx0.primitivemobs.registry.PMAttachments;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.UUID;

public class BabySpiderEntity extends Spider implements TameablePrimitiveMob {
    public static final int MAX_GROWTH_LEVEL = 5;

    private static final EntityDataAccessor<Integer> DATA_GROWTH =
            SynchedEntityData.defineId(BabySpiderEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Byte> DATA_DYE_COLOR =
            SynchedEntityData.defineId(BabySpiderEntity.class, EntityDataSerializers.BYTE);

    @Nullable
    private UUID motherUuid;
    private boolean jumpQueued;

    public BabySpiderEntity(EntityType<? extends BabySpiderEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Spider.createAttributes()
                .add(Attributes.MAX_HEALTH, 8.0D)
                .add(Attributes.ATTACK_DAMAGE, 2.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.30D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_GROWTH, 0);
        builder.define(DATA_DYE_COLOR, (byte) 0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new LeapAtTargetGoal(this, 0.4F));
        this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.0D, true));
        this.goalSelector.addGoal(4, new CustomFollowOwnerGoal(this, 1.1D, 8.0F, 2.0F));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new CustomOwnerHurtByTargetGoal(this));
        this.targetSelector.addGoal(3, new CustomOwnerHurtTargetGoal(this));
    }

    public int getGrowthLevel() {
        return this.entityData.get(DATA_GROWTH);
    }

    public void setGrowthLevel(int level) {
        int clamped = Math.max(0, Math.min(MAX_GROWTH_LEVEL, level));
        this.entityData.set(DATA_GROWTH, clamped);
        this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(8.0D + clamped * 4.0D);
        this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(2.0D + clamped * 0.8D);
        this.refreshDimensions();
    }

    public byte getDyeColorId() {
        return this.entityData.get(DATA_DYE_COLOR);
    }

    public void setDyeColorId(byte id) {
        this.entityData.set(DATA_DYE_COLOR, id);
    }

    public void setMotherUuid(@Nullable UUID uuid) {
        this.motherUuid = uuid;
    }

    public void triggerRiderJump() {
        this.jumpQueued = true;
    }

    @Override
    protected EntityDimensions getDefaultDimensions(Pose pose) {
        float scale = 0.45F + (getGrowthLevel() * 0.14F);
        return super.getDefaultDimensions(pose).scale(scale);
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (hand != InteractionHand.MAIN_HAND || !isPrimitiveTamed() || !isOwnedBy(player)) {
            return super.mobInteract(player, hand);
        }
        if (stack.is(Items.FERMENTED_SPIDER_EYE) && getGrowthLevel() < MAX_GROWTH_LEVEL) {
            if (!this.level().isClientSide) {
                setGrowthLevel(getGrowthLevel() + 1);
                this.heal(4.0F);
                stack.consume(1, player);
                this.level().broadcastEntityEvent(this, (byte) 7);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        if (stack.getItem() instanceof DyeItem dye) {
            if (!this.level().isClientSide) {
                setDyeColorId((byte) dye.getDyeColor().getId());
                stack.consume(1, player);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        if (stack.isEmpty()) {
            if (getGrowthLevel() >= MAX_GROWTH_LEVEL && !player.isShiftKeyDown()) {
                if (!this.level().isClientSide) {
                    player.startRiding(this);
                }
                return InteractionResult.sidedSuccess(this.level().isClientSide);
            } else {
                if (!this.level().isClientSide) {
                    cycleFollowState(player);
                }
                return InteractionResult.sidedSuccess(this.level().isClientSide);
            }
        }
        return super.mobInteract(player, hand);
    }

    @Override
    public LivingEntity getControllingPassenger() {
        Entity passenger = this.getFirstPassenger();
        if (getGrowthLevel() >= MAX_GROWTH_LEVEL && passenger instanceof Player player && isOwnedBy(player)) {
            return player;
        }
        return null;
    }

    @Override
    protected void tickRidden(Player player, Vec3 travelVector) {
        super.tickRidden(player, travelVector);
        this.setRot(player.getYRot(), player.getXRot() * 0.5F);
        this.yRotO = this.yBodyRot = this.yHeadRot = this.getYRot();
        if (jumpQueued && this.onGround()) {
            jumpQueued = false;
            this.jumpFromGround();
            this.setDeltaMovement(this.getDeltaMovement().add(0.0D, 0.22D, 0.0D));
        }
    }

    @Override
    protected Vec3 getRiddenInput(Player player, Vec3 travelVector) {
        return new Vec3(player.xxa * 0.5F, 0.0D, player.zza);
    }

    @Override
    protected float getRiddenSpeed(Player player) {
        return (float) this.getAttributeValue(Attributes.MOVEMENT_SPEED) * 1.35F;
    }

    @Override
    public void tick() {
        super.tick();
        if (isPrimitiveTamed() && getFollowState() == PMAttachments.TameableData.STATE_SITTING && !this.isVehicle()) {
            this.getNavigation().stop();
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.is(DamageTypes.IN_WALL) && this.isPassenger()) {
            return false;
        }
        if (!this.level().isClientSide && motherUuid != null && this.level() instanceof ServerLevel serverLevel) {
            Entity mother = serverLevel.getEntity(motherUuid);
            if (mother instanceof MotherSpiderEntity motherSpider) {
                motherSpider.setAngry(true);
                if (source.getEntity() instanceof LivingEntity attacker) {
                    motherSpider.setTarget(attacker);
                }
            }
        }
        return super.hurt(source, amount);
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return !isPrimitiveTamed() && super.removeWhenFarAway(distanceToClosestPlayer);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("GrowthLevel", getGrowthLevel());
        tag.putByte("DyeColor", getDyeColorId());
        if (motherUuid != null) {
            tag.putUUID("MotherUuid", motherUuid);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setGrowthLevel(tag.getInt("GrowthLevel"));
        setDyeColorId(tag.getByte("DyeColor"));
        if (tag.hasUUID("MotherUuid")) {
            motherUuid = tag.getUUID("MotherUuid");
        }
    }
}
