package net.daveyx0.primitivemobs.network;

import net.daveyx0.primitivemobs.PrimitiveMobs;
import net.daveyx0.primitivemobs.entity.monster.BabySpiderEntity;
import net.daveyx0.primitivemobs.entity.monster.VoidEyeEntity;
import net.daveyx0.primitivemobs.item.CamouflageArmorItem;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class PMNetworking {
    private static final String PROTOCOL_VERSION = "1";

    private PMNetworking() {}

    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(PrimitiveMobs.MOD_ID).versioned(PROTOCOL_VERSION);

        registrar.playToServer(SpiderJumpPayload.TYPE, SpiderJumpPayload.STREAM_CODEC, SpiderJumpPayload::handle);
        registrar.playToServer(CamouflageColorPayload.TYPE, CamouflageColorPayload.STREAM_CODEC, CamouflageColorPayload::handle);
        registrar.playToServer(VoidEyeSeenPayload.TYPE, VoidEyeSeenPayload.STREAM_CODEC, VoidEyeSeenPayload::handle);
    }

    public record SpiderJumpPayload() implements CustomPacketPayload {
        public static final Type<SpiderJumpPayload> TYPE = new Type<>(PrimitiveMobs.rl("spider_jump"));
        public static final StreamCodec<RegistryFriendlyByteBuf, SpiderJumpPayload> STREAM_CODEC =
                StreamCodec.unit(new SpiderJumpPayload());

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }

        public static void handle(SpiderJumpPayload payload, IPayloadContext context) {
            context.enqueueWork(() -> {
                Player player = context.player();
                if (player != null && player.getVehicle() instanceof BabySpiderEntity spider && spider.isOwnedBy(player)) {
                    spider.triggerRiderJump();
                }
            });
        }
    }

    public record CamouflageColorPayload(int slotOrdinal, int rgb) implements CustomPacketPayload {
        public static final Type<CamouflageColorPayload> TYPE = new Type<>(PrimitiveMobs.rl("camouflage_color"));
        public static final StreamCodec<RegistryFriendlyByteBuf, CamouflageColorPayload> STREAM_CODEC =
                StreamCodec.composite(
                        ByteBufCodecs.VAR_INT, CamouflageColorPayload::slotOrdinal,
                        ByteBufCodecs.INT, CamouflageColorPayload::rgb,
                        CamouflageColorPayload::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }

        public static void handle(CamouflageColorPayload payload, IPayloadContext context) {
            context.enqueueWork(() -> {
                Player player = context.player();
                if (player == null) {
                    return;
                }
                EquipmentSlot[] slots = EquipmentSlot.values();
                if (payload.slotOrdinal < 0 || payload.slotOrdinal >= slots.length) {
                    return;
                }
                EquipmentSlot slot = slots[payload.slotOrdinal];
                if (!slot.isArmor()) {
                    return;
                }
                ItemStack stack = player.getItemBySlot(slot);
                if (stack.getItem() instanceof CamouflageArmorItem && CamouflageArmorItem.isCamouflageEnabled(stack)) {
                    CamouflageArmorItem.setColor(stack, payload.rgb & 0xFFFFFF, null);
                }
            });
        }
    }

    public record VoidEyeSeenPayload(int entityId, boolean seen) implements CustomPacketPayload {
        public static final Type<VoidEyeSeenPayload> TYPE = new Type<>(PrimitiveMobs.rl("void_eye_seen"));
        public static final StreamCodec<RegistryFriendlyByteBuf, VoidEyeSeenPayload> STREAM_CODEC =
                StreamCodec.composite(
                        ByteBufCodecs.VAR_INT, VoidEyeSeenPayload::entityId,
                        ByteBufCodecs.BOOL, VoidEyeSeenPayload::seen,
                        VoidEyeSeenPayload::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }

        public static void handle(VoidEyeSeenPayload payload, IPayloadContext context) {
            context.enqueueWork(() -> {
                Player player = context.player();
                if (player == null) {
                    return;
                }
                Entity entity = player.level().getEntity(payload.entityId);
                if (entity instanceof VoidEyeEntity voidEye && player.distanceToSqr(voidEye) < 4096.0D) {
                    voidEye.setSeenByPlayer(payload.seen);
                }
            });
        }
    }
}
