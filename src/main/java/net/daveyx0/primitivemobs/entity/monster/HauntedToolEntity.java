package net.daveyx0.primitivemobs.entity.monster;

import net.daveyx0.primitivemobs.PrimitiveMobs;
import net.daveyx0.primitivemobs.config.PMConfig;
import net.daveyx0.primitivemobs.util.EntityUtil;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

import javax.annotation.Nullable;

public class HauntedToolEntity extends Monster {
    public static final ResourceLocation SPAWN_LOOT = PrimitiveMobs.rl("entities/special/haunted_tool");

    public float floatPhase;

    public HauntedToolEntity(EntityType<? extends HauntedToolEntity> type, Level level) {
        super(type, level);
        this.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.FOLLOW_RANGE, 40.0D)
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.ATTACK_DAMAGE, 4.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.28D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.3D, false));
        this.goalSelector.addGoal(3, new MoveTowardsRestrictionGoal(this, 1.0D));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                        MobSpawnType spawnType, @Nullable SpawnGroupData groupData) {
        ItemStack tool = EntityUtil.rollSingleLootItem(this, SPAWN_LOOT, new ItemStack(Items.WOODEN_SWORD));
        this.setItemSlot(EquipmentSlot.MAINHAND, tool);
        double maxHp = 16.0D;
        double attack = 3.5D;
        if (tool.getItem() instanceof TieredItem tiered) {
            maxHp = Math.min(60.0D, 12.0D + tiered.getTier().getUses() / 40.0D);
            attack = 3.0D + tiered.getTier().getAttackDamageBonus();
        }
        this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(maxHp);
        this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(attack);
        this.setHealth((float) maxHp);
        return super.finalizeSpawn(level, difficulty, spawnType, groupData);
    }

    @Override
    public void tick() {
        super.tick();
        floatPhase += 0.15F;
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        ItemStack held = this.getMainHandItem();
        if (!held.isEmpty()) {
            ItemStack drop = held.copy();
            if (!PMConfig.HAUNTED_TOOL_FULL_DURABILITY.get() && drop.isDamageableItem()) {
                drop.setDamageValue(this.random.nextInt(Math.max(1, drop.getMaxDamage() / 2)));
            }
            this.spawnAtLocation(drop);
        }
    }
}
