package net.daveyx0.primitivemobs.entity;

import net.daveyx0.primitivemobs.registry.PMAttachments;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;

import javax.annotation.Nullable;
import java.util.UUID;

/**
 * Shared interface replacing MultiMob's ITameableEntity / CapabilityTameableEntity
 * using NeoForge's persistent Data Attachment ({@link PMAttachments#TAMEABLE_STATE}).
 */
public interface TameablePrimitiveMob {
    default Mob asMob() {
        return (Mob) this;
    }

    default PMAttachments.TameableData getTameData() {
        return asMob().getData(PMAttachments.TAMEABLE_STATE);
    }

    default void setTameData(PMAttachments.TameableData data) {
        asMob().setData(PMAttachments.TAMEABLE_STATE, data);
    }

    default boolean isPrimitiveTamed() {
        return getTameData().tamed();
    }

    default int getFollowState() {
        return getTameData().followState();
    }

    default void setFollowState(int state) {
        setTameData(getTameData().withFollowState(state));
    }

    default void tameFor(Player player) {
        setTameData(getTameData().withOwner(player.getUUID()));
        asMob().setPersistenceRequired();
    }

    default boolean isOwnedBy(LivingEntity entity) {
        return getTameData().getOwnerId().map(id -> id.equals(entity.getUUID())).orElse(false);
    }

    @Nullable
    default LivingEntity getPrimitiveOwner() {
        UUID uuid = getTameData().getOwnerId().orElse(null);
        if (uuid == null) {
            return null;
        }
        Mob mob = asMob();
        Player player = mob.level().getPlayerByUUID(uuid);
        if (player != null) {
            return player;
        }
        if (mob.level() instanceof ServerLevel serverLevel) {
            Entity entity = serverLevel.getEntity(uuid);
            if (entity instanceof LivingEntity living) {
                return living;
            }
        }
        return null;
    }

    default void cycleFollowState(Player player) {
        int next = (getFollowState() + 1) % 3;
        setFollowState(next);
        String key = switch (next) {
            case PMAttachments.TameableData.STATE_SITTING -> "message.primitivemobs.tamed.sitting";
            case PMAttachments.TameableData.STATE_WANDERING -> "message.primitivemobs.tamed.wandering";
            default -> "message.primitivemobs.tamed.following";
        };
        player.displayClientMessage(net.minecraft.network.chat.Component.translatable(key, asMob().getDisplayName()), true);
    }
}
