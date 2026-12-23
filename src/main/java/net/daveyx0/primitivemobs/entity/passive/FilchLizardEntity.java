package net.daveyx0.primitivemobs.entity.passive;

import net.daveyx0.primitivemobs.PrimitiveMobs;
import net.daveyx0.primitivemobs.config.PMConfig;
import net.daveyx0.primitivemobs.entity.ai.GrabItemFromFloorGoal;
import net.daveyx0.primitivemobs.entity.ai.StealFromPlayerGoal;
import net.daveyx0.primitivemobs.util.EntityUtil;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

import javax.annotation.Nullable;
import java.util.function.Predicate;

public class FilchLizardEntity extends PathfinderMob {
    public static final ResourceLocation SPAWN_LOOT = PrimitiveMobs.rl("entities/special/filch_lizard_spawn");

    private static final Predicate<ItemStack> VALUABLES = stack ->
            stack.is(Items.IRON_INGOT) || stack.is(Items.GOLD_INGOT) || stack.is(Items.DIAMOND)
                    || stack.is(Items.EMERALD) || stack.is(Items.GOLD_NUGGET) || stack.is(Items.AMETHYST_SHARD);

    public FilchLizardEntity(EntityType<? extends FilchLizardEntity> type, Level level) {
        super(type, level);
        this.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 8.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.35D));
        this.goalSelector.addGoal(2, new AvoidEntityGoal<>(this, Player.class, 16.0F, 1.1D, 1.4D,
                player -> !this.getMainHandItem().isEmpty()));
        this.goalSelector.addGoal(3, new GrabItemFromFloorGoal(this, 10.0D, 1.2D, InteractionHand.MAIN_HAND, VALUABLES));
        this.goalSelector.addGoal(4, new StealFromPlayerGoal(this, 1.0D, VALUABLES));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                        MobSpawnType spawnType, @Nullable SpawnGroupData groupData) {
        int chance = PMConfig.FILCH_LIZARD_LOOT_CHANCE.get();
        if (chance > 0 && this.random.nextInt(100) < chance) {
            this.setItemSlot(EquipmentSlot.MAINHAND,
                    EntityUtil.rollSingleLootItem(this, SPAWN_LOOT, new ItemStack(Items.IRON_INGOT)));
        }
        return super.finalizeSpawn(level, difficulty, spawnType, groupData);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!this.level().isClientSide && !this.getMainHandItem().isEmpty()) {
            this.spawnAtLocation(this.getMainHandItem().copy());
            this.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        }
        return super.hurt(source, amount);
    }
}
