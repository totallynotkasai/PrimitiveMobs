package net.daveyx0.primitivemobs.registry;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.daveyx0.primitivemobs.PrimitiveMobs;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.Optional;
import java.util.UUID;

public final class PMAttachments {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, PrimitiveMobs.MOD_ID);

    /**
     * Replaces legacy tileEntity.getTileData().getInteger("Mimic"):
     * 0 = normal/disarmed chest, 1 = natural cave mimic chest, 2 = player Mimic Orb chest (always transforms).
     */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> MIMIC_STATE =
            ATTACHMENT_TYPES.register("mimic_state", () ->
                    AttachmentType.builder(() -> 0)
                            .serialize(Codec.INT)
                            .build());

    /**
     * Replaces MultiMob's CapabilityTameableEntity / ITameableEntity for mobs that cannot extend TamableAnimal
     * (e.g., Treasure Slime, Baby Spider).
     * followState: 0 = wandering, 1 = sitting, 2 = following.
     */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<TameableData>> TAMEABLE_STATE =
            ATTACHMENT_TYPES.register("tameable_state", () ->
                    AttachmentType.builder(() -> TameableData.DEFAULT)
                            .serialize(TameableData.CODEC)
                            .build());

    private PMAttachments() {}

    public record TameableData(boolean tamed, Optional<String> ownerUuid, int followState) {
        public static final int STATE_WANDERING = 0;
        public static final int STATE_SITTING = 1;
        public static final int STATE_FOLLOWING = 2;

        public static final TameableData DEFAULT = new TameableData(false, Optional.empty(), STATE_FOLLOWING);

        public static final Codec<TameableData> CODEC = RecordCodecBuilder.create(instance ->
                instance.group(
                        Codec.BOOL.optionalFieldOf("tamed", false).forGetter(TameableData::tamed),
                        Codec.STRING.optionalFieldOf("owner_uuid").forGetter(TameableData::ownerUuid),
                        Codec.INT.optionalFieldOf("follow_state", STATE_FOLLOWING).forGetter(TameableData::followState)
                ).apply(instance, TameableData::new));

        public Optional<UUID> getOwnerId() {
            return ownerUuid.flatMap(s -> {
                try {
                    return Optional.of(UUID.fromString(s));
                } catch (IllegalArgumentException ignored) {
                    return Optional.empty();
                }
            });
        }

        public TameableData withOwner(UUID uuid) {
            return new TameableData(true, Optional.of(uuid.toString()), followState);
        }

        public TameableData withFollowState(int newState) {
            return new TameableData(tamed, ownerUuid, newState);
        }
    }
}
