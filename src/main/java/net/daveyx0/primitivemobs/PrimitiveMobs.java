package net.daveyx0.primitivemobs;

import net.daveyx0.primitivemobs.config.PMConfig;
import net.daveyx0.primitivemobs.network.PMNetworking;
import net.daveyx0.primitivemobs.registry.PMAttachments;
import net.daveyx0.primitivemobs.registry.PMDataComponents;
import net.daveyx0.primitivemobs.registry.PMRegistry;
import net.daveyx0.primitivemobs.registry.PMSounds;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(PrimitiveMobs.MOD_ID)
public final class PrimitiveMobs {
    public static final String MOD_ID = "primitivemobs";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public PrimitiveMobs(IEventBus modBus, ModContainer container) {
        PMDataComponents.DATA_COMPONENTS.register(modBus);
        PMAttachments.ATTACHMENT_TYPES.register(modBus);
        PMSounds.SOUND_EVENTS.register(modBus);
        PMRegistry.ARMOR_MATERIALS.register(modBus);
        PMRegistry.ENTITY_TYPES.register(modBus);
        PMRegistry.ITEMS.register(modBus);
        PMRegistry.CREATIVE_TABS.register(modBus);
        PMRegistry.RECIPE_SERIALIZERS.register(modBus);
        PMRegistry.BIOME_MODIFIER_SERIALIZERS.register(modBus);

        container.registerConfig(ModConfig.Type.COMMON, PMConfig.COMMON_SPEC);
        container.registerConfig(ModConfig.Type.CLIENT, PMConfig.CLIENT_SPEC);

        modBus.addListener(PMNetworking::registerPayloads);
        modBus.addListener(PMRegistry::registerAttributes);
        modBus.addListener(PMRegistry::registerSpawnPlacements);

        LOGGER.info("Primitive Mobs (NeoForge 1.21.1 standalone port) initialized.");
    }

    public static ResourceLocation rl(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
