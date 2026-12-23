package net.daveyx0.primitivemobs.entity.monster;

import net.daveyx0.primitivemobs.entity.ai.BackOffFromEntityGoal;
import net.daveyx0.primitivemobs.entity.item.PrimitiveTntEntity;
import net.minecraft.sounds.SoundEvents;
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
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.animal.Ocelot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class FestiveCreeperEntity extends PrimitiveCreeperBase {
    public FestiveCreeperEntity(EntityType<? extends FestiveCreeperEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PrimitiveCreeperBase.createBaseAttributes().add(Attributes.MOVEMENT_SPEED, 0.35D);
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new ThrowTntGoal(this));
        this.goalSelector.addGoal(3, new BackOffFromEntityGoal(this, 7.5D, true));
        this.goalSelector.addGoal(4, new AvoidEntityGoal<>(this, Ocelot.class, 6.0F, 1.0D, 1.2D));
        this.goalSelector.addGoal(4, new AvoidEntityGoal<>(this, Cat.class, 6.0F, 1.0D, 1.2D));
        this.goalSelector.addGoal(5, new MeleeAttackGoal(this, 1.0D, false));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.targetSelector.addGoal(2, new HurtByTargetGoal(this));
    }

    private static class ThrowTntGoal extends Goal {
        private final FestiveCreeperEntity creeper;
        private LivingEntity target;
        private int cooldown;

        ThrowTntGoal(FestiveCreeperEntity creeper) {
            this.creeper = creeper;
        }

        @Override
        public boolean canUse() {
            LivingEntity candidate = creeper.getTarget();
            if (candidate == null || !candidate.isAlive() || creeper.isPrimitiveTamed()) {
                return false;
            }
            double distSq = creeper.distanceToSqr(candidate);
            if (distSq > 4.0D && distSq < 144.0D && creeper.getSensing().hasLineOfSight(candidate)) {
                this.target = candidate;
                return true;
            }
            return false;
        }

        @Override
        public boolean canContinueToUse() {
            return canUse();
        }

        @Override
        public void stop() {
            target = null;
            cooldown = 0;
        }

        @Override
        public void tick() {
            if (target == null) {
                return;
            }
            creeper.getLookControl().setLookAt(target, 30.0F, 30.0F);
            if (--cooldown <= 0) {
                float power = creeper.isPowered() ? 3.0F : 1.5F;
                if (!creeper.level().isClientSide) {
                    PrimitiveTntEntity tnt = new PrimitiveTntEntity(
                            creeper.level(), creeper.getX(), creeper.getY() + 0.5D, creeper.getZ(),
                            creeper, power, 35);
                    tnt.setDeltaMovement(
                            (target.getX() - creeper.getX()) / 18.0D,
                            (target.getY() - creeper.getY()) / 18.0D + 0.45D,
                            (target.getZ() - creeper.getZ()) / 18.0D);
                    creeper.level().addFreshEntity(tnt);
                }
                creeper.playSound(SoundEvents.TNT_PRIMED, 1.0F, creeper.getVoicePitch());
                cooldown = 60;
            }
        }
    }
}
