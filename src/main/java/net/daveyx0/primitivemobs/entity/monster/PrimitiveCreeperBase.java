package net.daveyx0.primitivemobs.entity.monster;

import net.daveyx0.primitivemobs.entity.TameablePrimitiveMob;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public abstract class PrimitiveCreeperBase extends Creeper implements TameablePrimitiveMob {
    private static final EntityDataAccessor<Boolean> DATA_BABY =
            SynchedEntityData.defineId(PrimitiveCreeperBase.class, EntityDataSerializers.BOOLEAN);

    protected PrimitiveCreeperBase(EntityType<? extends Creeper> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createBaseAttributes() {
        return Creeper.createAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.30D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_BABY, false);
    }

    @Override
    public boolean isBaby() {
        return this.entityData.get(DATA_BABY);
    }

    @Override
    public void setBaby(boolean baby) {
        this.entityData.set(DATA_BABY, baby);
        this.refreshDimensions();
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return !isPrimitiveTamed() && super.removeWhenFarAway(distanceToClosestPlayer);
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand == InteractionHand.MAIN_HAND && isPrimitiveTamed() && isOwnedBy(player) && player.getItemInHand(hand).isEmpty()) {
            if (!this.level().isClientSide) {
                cycleFollowState(player);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        return super.mobInteract(player, hand);
    }
}
