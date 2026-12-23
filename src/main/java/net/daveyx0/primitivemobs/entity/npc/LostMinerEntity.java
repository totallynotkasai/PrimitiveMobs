package net.daveyx0.primitivemobs.entity.npc;

import net.daveyx0.primitivemobs.config.PMConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.UUID;

public class LostMinerEntity extends AbstractPrimitiveMerchant {
    private static final EntityDataAccessor<Boolean> DATA_SAVED =
            SynchedEntityData.defineId(LostMinerEntity.class, EntityDataSerializers.BOOLEAN);

    @Nullable
    private UUID rescuerUuid;

    public LostMinerEntity(EntityType<? extends LostMinerEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.30D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_SAVED, false);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.25D));
        this.goalSelector.addGoal(2, new FollowRescuerGoal(this));
        this.goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 0.7D));
        this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));
    }

    public boolean isSaved() {
        return this.entityData.get(DATA_SAVED);
    }

    public void setSaved(boolean saved) {
        this.entityData.set(DATA_SAVED, saved);
    }

    @Override
    protected boolean canTradeNow() {
        return isSaved();
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (!isSaved() && hand == InteractionHand.MAIN_HAND) {
            if (!this.level().isClientSide) {
                if (player.getUUID().equals(rescuerUuid)) {
                    rescuerUuid = null;
                    player.displayClientMessage(Component.translatable("message.primitivemobs.miner.stopped"), true);
                } else {
                    rescuerUuid = player.getUUID();
                    this.setPersistenceRequired();
                    player.displayClientMessage(Component.translatable("message.primitivemobs.miner.following"), true);
                }
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        return super.mobInteract(player, hand);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide && !isSaved() && this.tickCount % 20 == 0) {
            BlockPos pos = this.blockPosition();
            if (this.level().canSeeSky(pos) && pos.getY() >= this.level().getSeaLevel() - 8) {
                completeRescue();
            }
        }
    }

    private void completeRescue() {
        setSaved(true);
        int min = PMConfig.LOST_MINER_EMERALD_MIN.get();
        int bonus = PMConfig.LOST_MINER_EMERALD_BONUS.get();
        int reward = min + (bonus > 0 ? this.random.nextInt(bonus + 1) : 0);
        if (reward > 0) {
            this.spawnAtLocation(new ItemStack(Items.EMERALD, reward));
        }
        this.playSound(SoundEvents.VILLAGER_CELEBRATE, 1.0F, 1.0F);
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                    this.getX(), this.getY() + 1.2D, this.getZ(), 12, 0.4D, 0.5D, 0.4D, 0.05D);
        }
        if (rescuerUuid != null) {
            Player rescuer = this.level().getPlayerByUUID(rescuerUuid);
            if (rescuer != null) {
                rescuer.displayClientMessage(Component.translatable("message.primitivemobs.miner.saved", reward), true);
            }
            rescuerUuid = null;
        }
    }

    @Override
    protected MerchantOffers createInitialOffers() {
        MerchantOffers list = new MerchantOffers();
        list.add(new MerchantOffer(new ItemCost(Items.RAW_IRON, 6), new ItemStack(Items.EMERALD, 1), 12, 2, 0.05F));
        list.add(new MerchantOffer(new ItemCost(Items.RAW_GOLD, 4), new ItemStack(Items.EMERALD, 1), 10, 2, 0.05F));
        list.add(new MerchantOffer(new ItemCost(Items.COBBLESTONE, 32), new ItemStack(Items.EMERALD, 1), 16, 1, 0.05F));
        list.add(new MerchantOffer(new ItemCost(Items.EMERALD, 2), new ItemStack(Items.IRON_PICKAXE, 1), 4, 3, 0.05F));
        list.add(new MerchantOffer(new ItemCost(Items.EMERALD, 1), new ItemStack(Items.TORCH, 16), 12, 1, 0.05F));
        return list;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return PMConfig.LOST_MINER_SOUNDS.get() ? SoundEvents.VILLAGER_AMBIENT : null;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return PMConfig.LOST_MINER_SOUNDS.get() ? SoundEvents.VILLAGER_HURT : null;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return PMConfig.LOST_MINER_SOUNDS.get() ? SoundEvents.VILLAGER_DEATH : null;
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return !isSaved() && rescuerUuid == null && super.removeWhenFarAway(distanceToClosestPlayer);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Saved", isSaved());
        if (rescuerUuid != null) {
            tag.putUUID("RescuerUuid", rescuerUuid);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setSaved(tag.getBoolean("Saved"));
        if (tag.hasUUID("RescuerUuid")) {
            rescuerUuid = tag.getUUID("RescuerUuid");
        }
    }

    private static class FollowRescuerGoal extends Goal {
        private final LostMinerEntity miner;
        private Player rescuer;

        FollowRescuerGoal(LostMinerEntity miner) {
            this.miner = miner;
        }

        @Override
        public boolean canUse() {
            if (miner.isSaved() || miner.rescuerUuid == null) {
                return false;
            }
            Player player = miner.level().getPlayerByUUID(miner.rescuerUuid);
            if (player == null || !player.isAlive() || miner.distanceToSqr(player) < 9.0D) {
                return false;
            }
            rescuer = player;
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            return !miner.isSaved() && rescuer != null && rescuer.isAlive() && miner.distanceToSqr(rescuer) > 4.0D;
        }

        @Override
        public void tick() {
            if (rescuer != null) {
                miner.getLookControl().setLookAt(rescuer, 15.0F, miner.getMaxHeadXRot());
                miner.getNavigation().moveTo(rescuer, 1.05D);
            }
        }

        @Override
        public void stop() {
            rescuer = null;
        }
    }
}
