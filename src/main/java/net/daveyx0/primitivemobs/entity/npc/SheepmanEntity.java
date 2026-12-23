package net.daveyx0.primitivemobs.entity.npc;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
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
import net.minecraft.world.level.ServerLevelAccessor;

import javax.annotation.Nullable;

/**
 * Nether Sheepman trader using Gold Ingots as currency inside native MerchantMenu.
 * Variants: 0 = Scavenger, 1 = Alchemist, 2 = Smith.
 */
public class SheepmanEntity extends AbstractPrimitiveMerchant {
    private static final EntityDataAccessor<Integer> DATA_PROFESSION =
            SynchedEntityData.defineId(SheepmanEntity.class, EntityDataSerializers.INT);

    public SheepmanEntity(EntityType<? extends SheepmanEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createMobAttributes()
                .add(Attributes.MAX_HEALTH, 22.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.28D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_PROFESSION, 0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.25D));
        this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.75D));
        this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));
    }

    public int getProfession() {
        return this.entityData.get(DATA_PROFESSION);
    }

    public void setProfession(int profession) {
        this.entityData.set(DATA_PROFESSION, Math.floorMod(profession, 3));
        this.offers = null;
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                        MobSpawnType spawnType, @Nullable SpawnGroupData groupData) {
        setProfession(this.random.nextInt(3));
        return super.finalizeSpawn(level, difficulty, spawnType, groupData);
    }

    @Override
    protected MerchantOffers createInitialOffers() {
        MerchantOffers list = new MerchantOffers();
        switch (getProfession()) {
            case 1 -> { // Alchemist
                list.add(new MerchantOffer(new ItemCost(Items.GOLD_INGOT, 3), new ItemStack(Items.BLAZE_POWDER, 4), 8, 2, 0.05F));
                list.add(new MerchantOffer(new ItemCost(Items.GOLD_INGOT, 4), new ItemStack(Items.GHAST_TEAR, 1), 4, 4, 0.05F));
                list.add(new MerchantOffer(new ItemCost(Items.GOLD_INGOT, 2), new ItemStack(Items.MAGMA_CREAM, 2), 8, 2, 0.05F));
                list.add(new MerchantOffer(new ItemCost(Items.NETHER_WART, 8), new ItemStack(Items.GOLD_INGOT, 1), 10, 1, 0.05F));
            }
            case 2 -> { // Smith
                list.add(new MerchantOffer(new ItemCost(Items.GOLD_INGOT, 6), new ItemStack(Items.GOLDEN_CHESTPLATE, 1), 4, 3, 0.05F));
                list.add(new MerchantOffer(new ItemCost(Items.GOLD_INGOT, 4), new ItemStack(Items.GOLDEN_SWORD, 1), 4, 3, 0.05F));
                list.add(new MerchantOffer(new ItemCost(Items.GOLD_INGOT, 5), new ItemStack(Items.FIRE_CHARGE, 6), 8, 2, 0.05F));
                list.add(new MerchantOffer(new ItemCost(Items.QUARTZ, 12), new ItemStack(Items.GOLD_INGOT, 2), 10, 2, 0.05F));
            }
            default -> { // Scavenger
                list.add(new MerchantOffer(new ItemCost(Items.GOLD_INGOT, 2), new ItemStack(Items.GLOWSTONE_DUST, 8), 8, 2, 0.05F));
                list.add(new MerchantOffer(new ItemCost(Items.GOLD_INGOT, 3), new ItemStack(Items.ENDER_PEARL, 2), 6, 3, 0.05F));
                list.add(new MerchantOffer(new ItemCost(Items.GOLD_INGOT, 1), new ItemStack(Items.BLACKSTONE, 16), 12, 1, 0.05F));
                list.add(new MerchantOffer(new ItemCost(Items.SOUL_SAND, 16), new ItemStack(Items.GOLD_INGOT, 1), 12, 1, 0.05F));
            }
        }
        return list;
    }

    @Override
    public SoundEvent getNotifyTradeSound() {
        return SoundEvents.SHEEP_AMBIENT;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.SHEEP_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.SHEEP_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.SHEEP_DEATH;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("SheepmanProfession", getProfession());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("SheepmanProfession")) {
            setProfession(tag.getInt("SheepmanProfession"));
        }
    }
}
