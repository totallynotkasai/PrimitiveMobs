package net.daveyx0.primitivemobs.entity.monster;

import net.daveyx0.primitivemobs.registry.PMAttachments;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.SwellGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.animal.Ocelot;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import java.util.List;

public class SupportCreeperEntity extends PrimitiveCreeperBase {
    private boolean enteredAggressiveMode;

    public SupportCreeperEntity(EntityType<? extends SupportCreeperEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PrimitiveCreeperBase.createBaseAttributes().add(Attributes.MOVEMENT_SPEED, 0.25D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new BuffMobGoal(this));
        this.goalSelector.addGoal(3, new AvoidEntityGoal<>(this, Player.class, 6.0F, 1.0D, 1.2D));
        this.goalSelector.addGoal(3, new AvoidEntityGoal<>(this, Ocelot.class, 6.0F, 1.0D, 1.2D));
        this.goalSelector.addGoal(3, new AvoidEntityGoal<>(this, Cat.class, 6.0F, 1.0D, 1.2D));
        this.goalSelector.addGoal(4, new MeleeAttackGoal(this, 1.0D, false));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
    }

    @Override
    public void tick() {
        if (!enteredAggressiveMode && !this.level().isClientSide && this.getHealth() < this.getMaxHealth() * 0.5F && !isPrimitiveTamed()) {
            enteredAggressiveMode = true;
            this.goalSelector.addGoal(2, new SwellGoal(this));
            this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true));
        }
        super.tick();
    }

    private static class BuffMobGoal extends Goal {
        private final SupportCreeperEntity creeper;
        private LivingEntity idol;

        BuffMobGoal(SupportCreeperEntity creeper) {
            this.creeper = creeper;
        }

        @Override
        public boolean canUse() {
            if (creeper.isPrimitiveTamed() && creeper.getFollowState() == PMAttachments.TameableData.STATE_SITTING) {
                return false;
            }
            idol = findTarget();
            return idol != null;
        }

        @Override
        public boolean canContinueToUse() {
            return idol != null && idol.isAlive() && creeper.distanceToSqr(idol) <= 625.0D;
        }

        @Override
        public void stop() {
            idol = null;
        }

        private LivingEntity findTarget() {
            if (creeper.isPrimitiveTamed()) {
                LivingEntity owner = creeper.getPrimitiveOwner();
                if (owner != null && owner.isAlive() && creeper.distanceToSqr(owner) < 256.0D) {
                    return owner;
                }
                return null;
            }
            List<Monster> nearby = creeper.level().getEntitiesOfClass(Monster.class,
                    creeper.getBoundingBox().inflate(10.0D, 4.0D, 10.0D),
                    m -> m != creeper && !(m instanceof SupportCreeperEntity));
            Monster best = null;
            double bestDist = Double.MAX_VALUE;
            for (Monster m : nearby) {
                double d = creeper.distanceToSqr(m);
                if (d < bestDist) {
                    bestDist = d;
                    best = m;
                }
            }
            return best;
        }

        @Override
        public void tick() {
            if (idol == null) {
                return;
            }
            int amplifier = creeper.isPowered() ? 1 : 0;
            if (creeper.distanceTo(idol) > 2.5D) {
                creeper.getNavigation().moveTo(idol, 1.0D);
            }
            if (!creeper.level().isClientSide) {
                if (idol instanceof Creeper otherCreeper) {
                    if (!otherCreeper.isPowered()) {
                        net.minecraft.nbt.CompoundTag tag = new net.minecraft.nbt.CompoundTag();
                        otherCreeper.saveWithoutId(tag);
                        tag.putBoolean("powered", true);
                        otherCreeper.load(tag);
                    }
                    otherCreeper.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 80, amplifier, true, true));
                    creeper.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 80, amplifier, true, true));
                } else {
                    idol.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 80, amplifier, true, true));
                    idol.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 80, amplifier, true, true));
                    idol.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 80, amplifier, true, true));
                }
                creeper.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 80, amplifier, true, true));
            }
        }
    }
}
