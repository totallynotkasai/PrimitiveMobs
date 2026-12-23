package net.daveyx0.primitivemobs.entity.passive;

import net.daveyx0.primitivemobs.config.PMConfig;
import net.daveyx0.primitivemobs.item.WonderSapItem;
import net.daveyx0.primitivemobs.registry.PMRegistry;
import net.daveyx0.primitivemobs.registry.PMSounds;
import net.daveyx0.primitivemobs.util.ColorUtil;
import net.daveyx0.primitivemobs.util.EntityUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;

public class GroveSpriteEntity extends PathfinderMob {
    private static final EntityDataAccessor<BlockState> DATA_LOG_STATE =
            SynchedEntityData.defineId(GroveSpriteEntity.class, EntityDataSerializers.BLOCK_STATE);
    private static final EntityDataAccessor<Integer> DATA_LEAF_RGB =
            SynchedEntityData.defineId(GroveSpriteEntity.class, EntityDataSerializers.INT);

    private int plantCooldown = 1000;

    public GroveSpriteEntity(EntityType<? extends GroveSpriteEntity> type, Level level) {
        super(type, level);
        this.setDropChance(EquipmentSlot.MAINHAND, 1.0F);
        this.setDropChance(EquipmentSlot.OFFHAND, 1.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 14.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.ATTACK_DAMAGE, 3.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_LOG_STATE, Blocks.OAK_LOG.defaultBlockState());
        builder.define(DATA_LEAF_RGB, 0x62A72F);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0D, false));
        this.goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    public BlockState getLogState() {
        return this.entityData.get(DATA_LOG_STATE);
    }

    public void setLogState(BlockState state) {
        this.entityData.set(DATA_LOG_STATE, state);
    }

    public int getLeafRgb() {
        return this.entityData.get(DATA_LEAF_RGB);
    }

    public void setLeafRgb(int rgb) {
        this.entityData.set(DATA_LEAF_RGB, rgb & 0xFFFFFF);
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                        MobSpawnType spawnType, @Nullable SpawnGroupData groupData) {
        EntityUtil.TreeMatch tree = EntityUtil.searchNearbyTree(this, 12);
        if (tree != null) {
            setLogState(tree.logState());
            setLeafRgb(ColorUtil.sampleMapColor(level.getLevel(), tree.leafPos(), tree.leafState()));
        }
        ItemStack sap = new ItemStack(PMRegistry.WONDER_SAP.get());
        WonderSapItem.setLogBlock(sap, getLogState().getBlock(), getLeafRgb());
        this.setItemSlot(EquipmentSlot.OFFHAND, sap);
        this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.OAK_SAPLING));
        return super.finalizeSpawn(level, difficulty, spawnType, groupData);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide && PMConfig.GROVE_SPRITES_PLANT.get() && --plantCooldown <= 0) {
            ItemStack main = this.getMainHandItem();
            if (main.getItem() instanceof BlockItem blockItem && blockItem.getBlock().defaultBlockState().is(BlockTags.SAPLINGS)) {
                BlockPos pos = this.blockPosition();
                BlockPos below = pos.below();
                if (this.level().getBlockState(pos).isAir()
                        && (this.level().getBlockState(below).is(BlockTags.DIRT))) {
                    this.level().setBlockAndUpdate(pos, blockItem.getBlock().defaultBlockState());
                }
            }
            plantCooldown = 1000 + this.random.nextInt(1000);
        }
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (hand == InteractionHand.MAIN_HAND && stack.is(Items.BONE_MEAL)) {
            if (!this.level().isClientSide) {
                ItemStack sap = new ItemStack(PMRegistry.WONDER_SAP.get());
                WonderSapItem.setLogBlock(sap, getLogState().getBlock(), getLeafRgb());
                this.spawnAtLocation(sap);
                stack.consume(1, player);
                this.playSound(PMSounds.GROVE_SPRITE_THANKS.get(), 1.0F, 1.0F);
                this.level().broadcastEntityEvent(this, (byte) 7);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        return super.mobInteract(player, hand);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return PMSounds.GROVE_SPRITE_IDLE.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return PMSounds.GROVE_SPRITE_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return PMSounds.GROVE_SPRITE_DEATH.get();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.put("LogState", NbtUtils.writeBlockState(getLogState()));
        tag.putInt("LeafRgb", getLeafRgb());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("LogState")) {
            setLogState(NbtUtils.readBlockState(this.level().holderLookup(Registries.BLOCK), tag.getCompound("LogState")));
        }
        if (tag.contains("LeafRgb")) {
            setLeafRgb(tag.getInt("LeafRgb"));
        }
    }
}
