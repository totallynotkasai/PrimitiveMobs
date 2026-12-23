package net.daveyx0.primitivemobs.client;

import net.daveyx0.primitivemobs.PrimitiveMobs;
import net.daveyx0.primitivemobs.client.hud.BrainSlimeHudLayer;
import net.daveyx0.primitivemobs.client.model.*;
import net.daveyx0.primitivemobs.client.renderer.*;
import net.daveyx0.primitivemobs.entity.monster.BabySpiderEntity;
import net.daveyx0.primitivemobs.entity.monster.MotherSpiderEntity;
import net.daveyx0.primitivemobs.entity.monster.SkeletonWarriorEntity;
import net.daveyx0.primitivemobs.entity.monster.TrollagerEntity;
import net.daveyx0.primitivemobs.entity.monster.VoidEyeEntity;
import net.daveyx0.primitivemobs.entity.npc.LostMinerEntity;
import net.daveyx0.primitivemobs.entity.npc.SheepmanEntity;
import net.daveyx0.primitivemobs.entity.npc.TravelingMerchantEntity;
import net.daveyx0.primitivemobs.item.CamouflageArmorItem;
import net.daveyx0.primitivemobs.item.WonderSapItem;
import net.daveyx0.primitivemobs.network.PMNetworking;
import net.daveyx0.primitivemobs.registry.PMRegistry;
import net.daveyx0.primitivemobs.util.PMClientHooks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.SkeletonModel;
import net.minecraft.client.model.SpiderModel;
import net.minecraft.client.model.VillagerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;

@Mod(value = PrimitiveMobs.MOD_ID, dist = Dist.CLIENT)
public final class PMClientSetup {
    public PMClientSetup(IEventBus modBus, ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        modBus.addListener(this::onClientSetup);
        modBus.addListener(this::registerLayerDefinitions);
        modBus.addListener(this::registerRenderers);
        modBus.addListener(this::registerItemColors);
        modBus.addListener(this::registerGuiLayers);
        NeoForge.EVENT_BUS.addListener(this::onClientTick);
    }

    private void onClientSetup(FMLClientSetupEvent event) {
        PMClientHooks.shiftDownCheck = Screen::hasShiftDown;
    }

    private void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(ChameleonModel.LAYER, ChameleonModel::createBodyLayer);
        event.registerLayerDefinition(DodoModel.LAYER, DodoModel::createBodyLayer);
        event.registerLayerDefinition(MimicModel.LAYER, MimicModel::createBodyLayer);
        event.registerLayerDefinition(FilchLizardModel.LAYER, FilchLizardModel::createBodyLayer);
        event.registerLayerDefinition(BlazingJuggernautModel.LAYER, BlazingJuggernautModel::createBodyLayer);
        event.registerLayerDefinition(FlameSpewerModel.LAYER, FlameSpewerModel::createBodyLayer);
        event.registerLayerDefinition(GoblinModel.LAYER, GoblinModel::createBodyLayer);
        event.registerLayerDefinition(GroveSpriteModel.LAYER, GroveSpriteModel::createBodyLayer);
        event.registerLayerDefinition(HarpyModel.LAYER, HarpyModel::createBodyLayer);
        event.registerLayerDefinition(LilyLurkerModel.LAYER, LilyLurkerModel::createBodyLayer);
        event.registerLayerDefinition(TrollagerModel.LAYER, TrollagerModel::createBodyLayer);
        event.registerLayerDefinition(VoidEyeModel.LAYER, VoidEyeModel::createBodyLayer);
    }

    private void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(PMRegistry.CHAMELEON.get(), ChameleonRenderer::new);
        event.registerEntityRenderer(PMRegistry.TREASURE_SLIME.get(), TreasureSlimeRenderer::new);
        event.registerEntityRenderer(PMRegistry.BRAIN_SLIME.get(), BrainSlimeRenderer::new);
        event.registerEntityRenderer(PMRegistry.HAUNTED_TOOL.get(), HauntedToolRenderer::new);
        event.registerEntityRenderer(PMRegistry.BEWITCHED_TOME.get(), BewitchedTomeRenderer::new);

        event.registerEntityRenderer(PMRegistry.FESTIVE_CREEPER.get(),
                ctx -> new PrimitiveCreeperRenderer<>(ctx, PrimitiveMobs.rl("textures/entity/festivecreeper/festivecreeper.png")));
        event.registerEntityRenderer(PMRegistry.ROCKET_CREEPER.get(),
                ctx -> new PrimitiveCreeperRenderer<>(ctx, PrimitiveMobs.rl("textures/entity/rocketcreeper/rocketcreeper.png")));
        event.registerEntityRenderer(PMRegistry.SUPPORT_CREEPER.get(),
                ctx -> new PrimitiveCreeperRenderer<>(ctx, PrimitiveMobs.rl("textures/entity/supportcreeper/supportcreeper.png")));

        event.registerEntityRenderer(PMRegistry.SKELETON_WARRIOR.get(),
                ctx -> simple(ctx, new SkeletonModel<>(ctx.bakeLayer(ModelLayers.SKELETON)), 0.5F,
                        PrimitiveMobs.rl("textures/entity/skeletonwarrior/skeletonwarrior.png")));
        event.registerEntityRenderer(PMRegistry.MOTHER_SPIDER.get(),
                ctx -> simple(ctx, new SpiderModel<>(ctx.bakeLayer(ModelLayers.SPIDER)), 0.8F,
                        PrimitiveMobs.rl("textures/entity/spiderfamily/motherspider.png")));
        event.registerEntityRenderer(PMRegistry.BABY_SPIDER.get(),
                ctx -> simple(ctx, new SpiderModel<>(ctx.bakeLayer(ModelLayers.SPIDER)), 0.4F,
                        PrimitiveMobs.rl("textures/entity/spiderfamily/babyspider.png")));

        event.registerEntityRenderer(PMRegistry.DODO.get(),
                ctx -> simple(ctx, new DodoModel(ctx.bakeLayer(DodoModel.LAYER)), 0.4F,
                        PrimitiveMobs.rl("textures/entity/rareanimals/dodo.png")));
        event.registerEntityRenderer(PMRegistry.MIMIC.get(),
                ctx -> simple(ctx, new MimicModel(ctx.bakeLayer(MimicModel.LAYER)), 0.5F,
                        PrimitiveMobs.rl("textures/entity/mimic/chest.png")));
        event.registerEntityRenderer(PMRegistry.FILCH_LIZARD.get(),
                ctx -> simple(ctx, new FilchLizardModel(ctx.bakeLayer(FilchLizardModel.LAYER)), 0.35F,
                        PrimitiveMobs.rl("textures/entity/filchlizard/filchlizard.png")));
        event.registerEntityRenderer(PMRegistry.GROVE_SPRITE.get(),
                ctx -> simple(ctx, new GroveSpriteModel(ctx.bakeLayer(GroveSpriteModel.LAYER)), 0.35F,
                        PrimitiveMobs.rl("textures/entity/grovesprite/grovebase.png")));
        event.registerEntityRenderer(PMRegistry.BLAZING_JUGGERNAUT.get(),
                ctx -> simple(ctx, new BlazingJuggernautModel(ctx.bakeLayer(BlazingJuggernautModel.LAYER)), 0.6F,
                        PrimitiveMobs.rl("textures/entity/blazingjuggernaut/blazingjuggernaut.png")));
        event.registerEntityRenderer(PMRegistry.FLAME_SPEWER.get(),
                ctx -> simple(ctx, new FlameSpewerModel(ctx.bakeLayer(FlameSpewerModel.LAYER)), 0.6F,
                        PrimitiveMobs.rl("textures/entity/flamespewer/flamespewer.png")));
        event.registerEntityRenderer(PMRegistry.GOBLIN.get(),
                ctx -> simple(ctx, new GoblinModel(ctx.bakeLayer(GoblinModel.LAYER)), 0.45F,
                        PrimitiveMobs.rl("textures/entity/goblin/goblin.png")));
        event.registerEntityRenderer(PMRegistry.HARPY.get(),
                ctx -> simple(ctx, new HarpyModel(ctx.bakeLayer(HarpyModel.LAYER)), 0.45F,
                        PrimitiveMobs.rl("textures/entity/harpy/harpy.png")));
        event.registerEntityRenderer(PMRegistry.LILY_LURKER.get(),
                ctx -> simple(ctx, new LilyLurkerModel(ctx.bakeLayer(LilyLurkerModel.LAYER)), 0.45F,
                        PrimitiveMobs.rl("textures/entity/lilylurker/lilylurker.png")));

        event.registerEntityRenderer(PMRegistry.TROLLAGER.get(), ctx -> new MobRenderer<TrollagerEntity, TrollagerModel>(
                ctx, new TrollagerModel(ctx.bakeLayer(TrollagerModel.LAYER)), 1.0F) {
            private static final ResourceLocation NORMAL = PrimitiveMobs.rl("textures/entity/troll/troll.png");
            private static final ResourceLocation STONE = PrimitiveMobs.rl("textures/entity/troll/troll_stoned.png");
            @Override
            public ResourceLocation getTextureLocation(TrollagerEntity entity) {
                return entity.isStone() ? STONE : NORMAL;
            }
        });

        event.registerEntityRenderer(PMRegistry.VOID_EYE.get(), ctx -> new MobRenderer<VoidEyeEntity, VoidEyeModel>(
                ctx, new VoidEyeModel(ctx.bakeLayer(VoidEyeModel.LAYER)), 0.4F) {
            private static final ResourceLocation NORMAL = PrimitiveMobs.rl("textures/entity/voideye/voideye.png");
            private static final ResourceLocation SEEN = PrimitiveMobs.rl("textures/entity/voideye/voideye_seen.png");
            @Override
            public ResourceLocation getTextureLocation(VoidEyeEntity entity) {
                return entity.isSeenByPlayer() ? SEEN : NORMAL;
            }
        });

        event.registerEntityRenderer(PMRegistry.LOST_MINER.get(), ctx -> new MobRenderer<LostMinerEntity, VillagerModel<LostMinerEntity>>(
                ctx, new VillagerModel<>(ctx.bakeLayer(ModelLayers.VILLAGER)), 0.5F) {
            private static final ResourceLocation TEX = PrimitiveMobs.rl("textures/entity/villager/lostminer.png");
            @Override
            public ResourceLocation getTextureLocation(LostMinerEntity entity) { return TEX; }
        });
        event.registerEntityRenderer(PMRegistry.TRAVELING_MERCHANT.get(), ctx -> new MobRenderer<TravelingMerchantEntity, VillagerModel<TravelingMerchantEntity>>(
                ctx, new VillagerModel<>(ctx.bakeLayer(ModelLayers.VILLAGER)), 0.5F) {
            private static final ResourceLocation TEX = PrimitiveMobs.rl("textures/entity/villager/travelingmerchant.png");
            @Override
            public ResourceLocation getTextureLocation(TravelingMerchantEntity entity) { return TEX; }
        });
        event.registerEntityRenderer(PMRegistry.SHEEPMAN.get(), ctx -> new MobRenderer<SheepmanEntity, VillagerModel<SheepmanEntity>>(
                ctx, new VillagerModel<>(ctx.bakeLayer(ModelLayers.VILLAGER)), 0.5F) {
            private static final ResourceLocation NORMAL = PrimitiveMobs.rl("textures/entity/villager/sheepman.png");
            private static final ResourceLocation SMITH = PrimitiveMobs.rl("textures/entity/villager/sheepmansmith.png");
            @Override
            public ResourceLocation getTextureLocation(SheepmanEntity entity) {
                return entity.getProfession() == 2 ? SMITH : NORMAL;
            }
        });

        // Non-living & projectiles
        event.registerEntityRenderer(PMRegistry.PRIMITIVE_TNT.get(), PrimitiveTntRenderer::new);
        event.registerEntityRenderer(PMRegistry.THROWN_BLOCK.get(), ThrownBlockRenderer::new);
        event.registerEntityRenderer(PMRegistry.FLAME_SPIT.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(PMRegistry.PRIMITIVE_EGG.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(PMRegistry.SPIDER_EGG_ENTITY.get(), ThrownItemRenderer::new);
    }

    private static <T extends net.minecraft.world.entity.Mob, M extends EntityModel<T>> MobRenderer<T, M> simple(
            net.minecraft.client.renderer.entity.EntityRendererProvider.Context ctx, M model, float shadow, ResourceLocation texture) {
        return new MobRenderer<>(ctx, model, shadow) {
            @Override
            public ResourceLocation getTextureLocation(T entity) {
                return texture;
            }
        };
    }

    private void registerItemColors(RegisterColorHandlersEvent.Item event) {
        event.register((stack, tintIndex) -> tintIndex == 0 ? FastColor.ARGB32.opaque(CamouflageArmorItem.getColor(stack)) : -1,
                PMRegistry.CAMOUFLAGE_HELMET.get(),
                PMRegistry.CAMOUFLAGE_CHESTPLATE.get(),
                PMRegistry.CAMOUFLAGE_LEGGINGS.get(),
                PMRegistry.CAMOUFLAGE_BOOTS.get());
        event.register((stack, tintIndex) -> tintIndex == 0 ? FastColor.ARGB32.opaque(WonderSapItem.getColor(stack)) : -1,
                PMRegistry.WONDER_SAP.get());
    }

    private void registerGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.CAMERA_OVERLAYS, PrimitiveMobs.rl("brain_slime_overlay"), new BrainSlimeHudLayer());
    }

    private void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && mc.options.keyJump.isDown() && mc.player.getVehicle() instanceof BabySpiderEntity) {
            PacketDistributor.sendToServer(new PMNetworking.SpiderJumpPayload());
        }
    }
}
