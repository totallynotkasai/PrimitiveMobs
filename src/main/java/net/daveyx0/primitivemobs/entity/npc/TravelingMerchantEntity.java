package net.daveyx0.primitivemobs.entity.npc;

import net.daveyx0.primitivemobs.config.PMConfig;
import net.daveyx0.primitivemobs.registry.PMRegistry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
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

import java.util.Optional;

public class TravelingMerchantEntity extends AbstractPrimitiveMerchant {
    private boolean settled;

    public TravelingMerchantEntity(EntityType<? extends TravelingMerchantEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.30D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.25D));
        this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.7D));
        this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));
    }

    public boolean isSettled() {
        return settled;
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return !settled && super.removeWhenFarAway(distanceToClosestPlayer);
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (hand == InteractionHand.MAIN_HAND && !settled && PMConfig.MERCHANT_CAN_SETTLE.get() && stack.is(Items.EMERALD_BLOCK)) {
            if (!this.level().isClientSide) {
                settled = true;
                this.setPersistenceRequired();
                stack.consume(1, player);
                this.playSound(SoundEvents.VILLAGER_CELEBRATE, 1.0F, 1.0F);
                this.level().broadcastEntityEvent(this, (byte) 14);
                player.displayClientMessage(Component.translatable("message.primitivemobs.merchant.settled"), true);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        return super.mobInteract(player, hand);
    }

    @Override
    protected MerchantOffers createInitialOffers() {
        MerchantOffers list = new MerchantOffers();
        list.add(new MerchantOffer(new ItemCost(Items.EMERALD, 3), new ItemStack(PMRegistry.CAMOUFLAGE_DYE.get(), 2), 8, 2, 0.05F));
        list.add(new MerchantOffer(new ItemCost(Items.EMERALD, 4), new ItemStack(PMRegistry.SPIDER_EGG.get(), 1), 4, 4, 0.05F));
        list.add(new MerchantOffer(new ItemCost(Items.EMERALD, 2), new ItemStack(PMRegistry.DODO_EGG.get(), 2), 6, 2, 0.05F));
        list.add(new MerchantOffer(new ItemCost(Items.EMERALD, 5), new ItemStack(PMRegistry.MYSTERY_EGG_1.get(), 1), 3, 5, 0.05F));
        list.add(new MerchantOffer(new ItemCost(Items.EMERALD, 5), new ItemStack(PMRegistry.MYSTERY_EGG_2.get(), 1), 3, 5, 0.05F));
        list.add(new MerchantOffer(new ItemCost(Items.EMERALD, 5), new ItemStack(PMRegistry.MYSTERY_EGG_3.get(), 1), 3, 5, 0.05F));
        list.add(new MerchantOffer(new ItemCost(Items.IRON_INGOT, 8), Optional.empty(), new ItemStack(Items.EMERALD, 2), 8, 2, 0.05F));
        list.add(new MerchantOffer(new ItemCost(Items.SLIME_BALL, 6), Optional.empty(), new ItemStack(Items.EMERALD, 1), 10, 2, 0.05F));
        return list;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.WANDERING_TRADER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.WANDERING_TRADER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.WANDERING_TRADER_DEATH;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Settled", settled);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        settled = tag.getBoolean("Settled");
    }
}
