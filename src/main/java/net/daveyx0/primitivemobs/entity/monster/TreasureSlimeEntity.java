package net.daveyx0.primitivemobs.entity.monster;

import net.daveyx0.primitivemobs.PrimitiveMobs;
import net.daveyx0.primitivemobs.config.PMConfig;
import net.daveyx0.primitivemobs.entity.TameablePrimitiveMob;
import net.daveyx0.primitivemobs.util.ColorUtil;
import net.daveyx0.primitivemobs.util.EntityUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

import javax.annotation.Nullable;

public class TreasureSlimeEntity extends Slime implements TameablePrimitiveMob {
    public static final ResourceLocation SPAWN_LOOT = PrimitiveMobs.rl("entities/special/treasure_slime");

    private static final EntityDataAccessor<ItemStack> DATA_HELD_ITEM =
            SynchedEntityData.defineId(TreasureSlimeEntity.class, EntityDataSerializers.ITEM_STACK);
    private static final EntityDataAccessor<Integer> DATA_TINT =
            SynchedEntityData.defineId(TreasureSlimeEntity.class, EntityDataSerializers.INT);

    public TreasureSlimeEntity(EntityType<? extends TreasureSlimeEntity> type, Level level) {
        super(type, level);
        this.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Slime.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 16.0D)
                .add(Attributes.ATTACK_DAMAGE, 3.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.4D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_HELD_ITEM, ItemStack.EMPTY);
        builder.define(DATA_TINT, ColorUtil.DEFAULT_WHITE);
    }

    public ItemStack getDisplayItem() {
        return this.entityData.get(DATA_HELD_ITEM);
    }

    public void setDisplayItem(ItemStack stack) {
        ItemStack copy = stack.isEmpty() ? ItemStack.EMPTY : stack.copyWithCount(1);
        this.entityData.set(DATA_HELD_ITEM, copy);
        this.setItemSlot(EquipmentSlot.MAINHAND, copy);
    }

    public int getTintColor() {
        return this.entityData.get(DATA_TINT);
    }

    public void setTintColor(int rgb) {
        this.entityData.set(DATA_TINT, rgb & 0xFFFFFF);
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                        MobSpawnType spawnType, @Nullable SpawnGroupData groupData) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, spawnType, groupData);
        int tameChance = PMConfig.TAMEABLE_SLIME_CHANCE.get();
        if (!isPrimitiveTamed() && (tameChance <= 0 || this.random.nextInt(100) >= tameChance)) {
            ItemStack rolled = EntityUtil.rollSingleLootItem(this, SPAWN_LOOT, new ItemStack(Items.SLIME_BALL));
            setDisplayItem(rolled);
            setTintColor(deriveColorFromItem(rolled));
        } else {
            setTintColor(0xFFF399);
        }
        return data;
    }

    private int deriveColorFromItem(ItemStack stack) {
        if (stack.is(Items.GOLD_INGOT) || stack.is(Items.GOLD_NUGGET)) return 0xFFE34A;
        if (stack.is(Items.DIAMOND)) return 0x5CE1E6;
        if (stack.is(Items.EMERALD)) return 0x3BD66B;
        if (stack.is(Items.IRON_INGOT)) return 0xD8D8D8;
        if (stack.is(Items.REDSTONE)) return 0xE03A2E;
        if (stack.is(Items.LAPIS_LAZULI)) return 0x3D6FE0;
        if (stack.is(Items.AMETHYST_SHARD)) return 0xB372F2;
        if (stack.is(Items.ENDER_PEARL)) return 0x1E8F7A;
        return 0xFFF399;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide && isPrimitiveTamed() && this.random.nextInt(200) == 0) {
            this.level().addParticle(ParticleTypes.HEART,
                    this.getX() + (random.nextDouble() - 0.5D),
                    this.getY() + this.getBbHeight() + 0.2D,
                    this.getZ() + (random.nextDouble() - 0.5D),
                    0.0D, 0.05D, 0.0D);
        }
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (hand != InteractionHand.MAIN_HAND) {
            return super.mobInteract(player, hand);
        }
        if (isPrimitiveTamed() && isOwnedBy(player)) {
            if (stack.isEmpty()) {
                if (!this.level().isClientSide) {
                    cycleFollowState(player);
                }
                return InteractionResult.sidedSuccess(this.level().isClientSide);
            }
            if (stack.is(Items.SLIME_BALL) || stack.is(Items.SUGAR)) {
                if (!this.level().isClientSide) {
                    this.heal(this.getMaxHealth());
                    stack.consume(1, player);
                    this.level().broadcastEntityEvent(this, (byte) 7);
                }
                return InteractionResult.sidedSuccess(this.level().isClientSide);
            }
            if (!this.level().isClientSide) {
                if (!getDisplayItem().isEmpty()) {
                    this.spawnAtLocation(getDisplayItem().copy());
                }
                setDisplayItem(stack);
                setTintColor(deriveColorFromItem(stack));
                stack.consume(1, player);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        } else if (!isPrimitiveTamed() && getDisplayItem().isEmpty() && stack.is(Items.SLIME_BALL)) {
            if (!this.level().isClientSide) {
                tameFor(player);
                this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(20.0D);
                this.setHealth(20.0F);
                stack.consume(1, player);
                this.level().broadcastEntityEvent(this, (byte) 7);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        return super.mobInteract(player, hand);
    }

    @Override
    protected void dropCustomDeathLoot(net.minecraft.server.level.ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        if (this.getSize() <= 1 && !getDisplayItem().isEmpty()) {
            this.spawnAtLocation(getDisplayItem().copy());
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (isPrimitiveTamed() && (source.is(DamageTypes.IN_WALL) || source.is(DamageTypes.FALL) || source.is(DamageTypes.DROWN))) {
            return false;
        }
        return super.hurt(source, amount);
    }

    @Override
    public boolean isDealsDamage() {
        return !isPrimitiveTamed() && super.isDealsDamage();
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return !isPrimitiveTamed() && super.removeWhenFarAway(distanceToClosestPlayer);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("TintColor", getTintColor());
        if (!getDisplayItem().isEmpty()) {
            tag.put("HeldTreasure", getDisplayItem().save(this.registryAccess()));
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("TintColor")) {
            setTintColor(tag.getInt("TintColor"));
        }
        if (tag.contains("HeldTreasure")) {
            ItemStack.parse(this.registryAccess(), tag.getCompound("HeldTreasure")).ifPresent(this::setDisplayItem);
        }
    }
}
