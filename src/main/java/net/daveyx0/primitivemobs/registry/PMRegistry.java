package net.daveyx0.primitivemobs.registry;

import com.mojang.serialization.MapCodec;
import net.daveyx0.primitivemobs.PrimitiveMobs;
import net.daveyx0.primitivemobs.config.PMConfig;
import net.daveyx0.primitivemobs.entity.item.FlameSpitEntity;
import net.daveyx0.primitivemobs.entity.item.PrimitiveThrowableEggEntity;
import net.daveyx0.primitivemobs.entity.item.PrimitiveTntEntity;
import net.daveyx0.primitivemobs.entity.item.SpiderEggEntity;
import net.daveyx0.primitivemobs.entity.item.ThrownBlockEntity;
import net.daveyx0.primitivemobs.entity.monster.*;
import net.daveyx0.primitivemobs.entity.npc.LostMinerEntity;
import net.daveyx0.primitivemobs.entity.npc.SheepmanEntity;
import net.daveyx0.primitivemobs.entity.npc.TravelingMerchantEntity;
import net.daveyx0.primitivemobs.entity.passive.ChameleonEntity;
import net.daveyx0.primitivemobs.entity.passive.DodoEntity;
import net.daveyx0.primitivemobs.entity.passive.FilchLizardEntity;
import net.daveyx0.primitivemobs.entity.passive.GroveSpriteEntity;
import net.daveyx0.primitivemobs.item.*;
import net.daveyx0.primitivemobs.world.ConfigurableAddSpawnsBiomeModifier;
import net.minecraft.Util;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.common.SimpleTier;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.EnumMap;
import java.util.List;

public final class PMRegistry {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, PrimitiveMobs.MOD_ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(PrimitiveMobs.MOD_ID);
    public static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS = DeferredRegister.create(Registries.ARMOR_MATERIAL, PrimitiveMobs.MOD_ID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, PrimitiveMobs.MOD_ID);
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, PrimitiveMobs.MOD_ID);
    public static final DeferredRegister<MapCodec<? extends BiomeModifier>> BIOME_MODIFIER_SERIALIZERS =
            DeferredRegister.create(NeoForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, PrimitiveMobs.MOD_ID);

    // Biome modifier serializer
    public static final DeferredHolder<MapCodec<? extends BiomeModifier>, MapCodec<ConfigurableAddSpawnsBiomeModifier>> CONFIGURABLE_ADD_SPAWNS =
            BIOME_MODIFIER_SERIALIZERS.register("configurable_add_spawns", () -> ConfigurableAddSpawnsBiomeModifier.CODEC);

    // Custom recipe serializers
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<CamouflageToggleRecipe>> CAMOUFLAGE_TOGGLE_SERIALIZER =
            RECIPE_SERIALIZERS.register("camouflage_toggle", () -> new SimpleCraftingRecipeSerializer<>(CamouflageToggleRecipe::new));
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<WonderSapRecipe>> WONDER_SAP_SERIALIZER =
            RECIPE_SERIALIZERS.register("wonder_sap_convert", () -> new SimpleCraftingRecipeSerializer<>(WonderSapRecipe::new));

    // Armor material & Tool tier
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> CAMOUFLAGE_MATERIAL =
            ARMOR_MATERIALS.register("camouflage", () -> new ArmorMaterial(
                    Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
                        map.put(ArmorItem.Type.BOOTS, 1);
                        map.put(ArmorItem.Type.LEGGINGS, 2);
                        map.put(ArmorItem.Type.CHESTPLATE, 3);
                        map.put(ArmorItem.Type.HELMET, 1);
                        map.put(ArmorItem.Type.BODY, 3);
                    }),
                    15,
                    SoundEvents.ARMOR_EQUIP_LEATHER,
                    () -> Ingredient.of(PMRegistry.CAMOUFLAGE_DYE.get()),
                    List.of(new ArmorMaterial.Layer(net.minecraft.resources.ResourceLocation.withDefaultNamespace("leather"), "", true)),
                    0.0F,
                    0.0F));

    public static final Tier GOBLIN_METAL_TIER = new SimpleTier(
            BlockTags.INCORRECT_FOR_IRON_TOOL, 400, 6.0F, 2.5F, 10, () -> Ingredient.of(Items.IRON_INGOT));

    // === Living Entities (25) ===
    public static final DeferredHolder<EntityType<?>, EntityType<ChameleonEntity>> CHAMELEON =
            entity("chameleon", ChameleonEntity::new, MobCategory.CREATURE, b -> b.sized(0.7F, 0.5F));
    public static final DeferredHolder<EntityType<?>, EntityType<TreasureSlimeEntity>> TREASURE_SLIME =
            entity("treasure_slime", TreasureSlimeEntity::new, MobCategory.MONSTER, b -> b.sized(1.0F, 1.0F));
    public static final DeferredHolder<EntityType<?>, EntityType<HauntedToolEntity>> HAUNTED_TOOL =
            entity("haunted_tool", HauntedToolEntity::new, MobCategory.MONSTER, b -> b.sized(0.6F, 1.0F));
    public static final DeferredHolder<EntityType<?>, EntityType<GroveSpriteEntity>> GROVE_SPRITE =
            entity("grovesprite", GroveSpriteEntity::new, MobCategory.CREATURE, b -> b.sized(0.5F, 1.0F));
    public static final DeferredHolder<EntityType<?>, EntityType<BewitchedTomeEntity>> BEWITCHED_TOME =
            entity("bewitched_tome", BewitchedTomeEntity::new, MobCategory.MONSTER, b -> b.sized(0.5F, 1.0F));
    public static final DeferredHolder<EntityType<?>, EntityType<FilchLizardEntity>> FILCH_LIZARD =
            entity("filch_lizard", FilchLizardEntity::new, MobCategory.CREATURE, b -> b.sized(0.6F, 0.5F));
    public static final DeferredHolder<EntityType<?>, EntityType<BrainSlimeEntity>> BRAIN_SLIME =
            entity("brain_slime", BrainSlimeEntity::new, MobCategory.MONSTER, b -> b.sized(0.8F, 0.8F));
    public static final DeferredHolder<EntityType<?>, EntityType<RocketCreeperEntity>> ROCKET_CREEPER =
            entity("rocket_creeper", RocketCreeperEntity::new, MobCategory.MONSTER, b -> b.sized(0.6F, 1.7F));
    public static final DeferredHolder<EntityType<?>, EntityType<FestiveCreeperEntity>> FESTIVE_CREEPER =
            entity("festive_creeper", FestiveCreeperEntity::new, MobCategory.MONSTER, b -> b.sized(0.6F, 1.7F));
    public static final DeferredHolder<EntityType<?>, EntityType<SupportCreeperEntity>> SUPPORT_CREEPER =
            entity("support_creeper", SupportCreeperEntity::new, MobCategory.MONSTER, b -> b.sized(0.6F, 1.7F));
    public static final DeferredHolder<EntityType<?>, EntityType<SkeletonWarriorEntity>> SKELETON_WARRIOR =
            entity("skeleton_warrior", SkeletonWarriorEntity::new, MobCategory.MONSTER, b -> b.sized(0.6F, 1.99F));
    public static final DeferredHolder<EntityType<?>, EntityType<BlazingJuggernautEntity>> BLAZING_JUGGERNAUT =
            entity("blazing_juggernaut", BlazingJuggernautEntity::new, MobCategory.MONSTER, b -> b.sized(0.9F, 1.95F).fireImmune());
    public static final DeferredHolder<EntityType<?>, EntityType<LilyLurkerEntity>> LILY_LURKER =
            entity("lily_lurker", LilyLurkerEntity::new, MobCategory.MONSTER, b -> b.sized(0.95F, 0.65F));
    public static final DeferredHolder<EntityType<?>, EntityType<MotherSpiderEntity>> MOTHER_SPIDER =
            entity("mother_spider", MotherSpiderEntity::new, MobCategory.MONSTER, b -> b.sized(1.4F, 0.9F));
    public static final DeferredHolder<EntityType<?>, EntityType<BabySpiderEntity>> BABY_SPIDER =
            entity("baby_spider", BabySpiderEntity::new, MobCategory.MONSTER, b -> b.sized(0.6F, 0.45F));
    public static final DeferredHolder<EntityType<?>, EntityType<TrollagerEntity>> TROLLAGER =
            entity("trollager", TrollagerEntity::new, MobCategory.MONSTER, b -> b.sized(1.8F, 2.9F));
    public static final DeferredHolder<EntityType<?>, EntityType<LostMinerEntity>> LOST_MINER =
            entity("lost_miner", LostMinerEntity::new, MobCategory.CREATURE, b -> b.sized(0.6F, 1.95F));
    public static final DeferredHolder<EntityType<?>, EntityType<TravelingMerchantEntity>> TRAVELING_MERCHANT =
            entity("traveling_merchant", TravelingMerchantEntity::new, MobCategory.CREATURE, b -> b.sized(0.6F, 1.95F));
    public static final DeferredHolder<EntityType<?>, EntityType<DodoEntity>> DODO =
            entity("dodo", DodoEntity::new, MobCategory.CREATURE, b -> b.sized(0.75F, 0.75F));
    public static final DeferredHolder<EntityType<?>, EntityType<MimicEntity>> MIMIC =
            entity("mimic", MimicEntity::new, MobCategory.MONSTER, b -> b.sized(0.9F, 0.9F));
    public static final DeferredHolder<EntityType<?>, EntityType<SheepmanEntity>> SHEEPMAN =
            entity("sheepman", SheepmanEntity::new, MobCategory.CREATURE, b -> b.sized(0.6F, 1.95F).fireImmune());
    public static final DeferredHolder<EntityType<?>, EntityType<GoblinEntity>> GOBLIN =
            entity("goblin", GoblinEntity::new, MobCategory.MONSTER, b -> b.sized(0.6F, 1.2F));
    public static final DeferredHolder<EntityType<?>, EntityType<HarpyEntity>> HARPY =
            entity("harpy", HarpyEntity::new, MobCategory.MONSTER, b -> b.sized(0.8F, 1.0F));
    public static final DeferredHolder<EntityType<?>, EntityType<FlameSpewerEntity>> FLAME_SPEWER =
            entity("flame_spewer", FlameSpewerEntity::new, MobCategory.MONSTER, b -> b.sized(1.0F, 1.25F).fireImmune());
    public static final DeferredHolder<EntityType<?>, EntityType<VoidEyeEntity>> VOID_EYE =
            entity("void_eye", VoidEyeEntity::new, MobCategory.MONSTER, b -> b.sized(0.6F, 0.6F));

    // === Non-Living / Projectiles (5) ===
    public static final DeferredHolder<EntityType<?>, EntityType<PrimitiveTntEntity>> PRIMITIVE_TNT =
            entity("primitive_tnt_primed", PrimitiveTntEntity::new, MobCategory.MISC, b -> b.sized(0.98F, 0.98F).fireImmune().clientTrackingRange(10).updateInterval(10));
    public static final DeferredHolder<EntityType<?>, EntityType<FlameSpitEntity>> FLAME_SPIT =
            entity("flame_spit", FlameSpitEntity::new, MobCategory.MISC, b -> b.sized(0.3125F, 0.3125F).clientTrackingRange(4).updateInterval(10));
    public static final DeferredHolder<EntityType<?>, EntityType<ThrownBlockEntity>> THROWN_BLOCK =
            entity("thrown_block", ThrownBlockEntity::new, MobCategory.MISC, b -> b.sized(0.98F, 0.98F).clientTrackingRange(10).updateInterval(5));
    public static final DeferredHolder<EntityType<?>, EntityType<PrimitiveThrowableEggEntity>> PRIMITIVE_EGG =
            entity("primitive_egg", PrimitiveThrowableEggEntity::new, MobCategory.MISC, b -> b.sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(10));
    public static final DeferredHolder<EntityType<?>, EntityType<SpiderEggEntity>> SPIDER_EGG_ENTITY =
            entity("spider_egg", SpiderEggEntity::new, MobCategory.MISC, b -> b.sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(10));

    // === Items (16 core items) ===
    public static final DeferredItem<Item> CAMOUFLAGE_DYE = ITEMS.registerSimpleItem("camouflage_dye");
    public static final DeferredItem<CamouflageArmorItem> CAMOUFLAGE_HELMET = ITEMS.registerItem("camouflage_helmet",
            p -> new CamouflageArmorItem(CAMOUFLAGE_MATERIAL, ArmorItem.Type.HELMET, p.durability(ArmorItem.Type.HELMET.getDurability(10))));
    public static final DeferredItem<CamouflageArmorItem> CAMOUFLAGE_CHESTPLATE = ITEMS.registerItem("camouflage_chestplate",
            p -> new CamouflageArmorItem(CAMOUFLAGE_MATERIAL, ArmorItem.Type.CHESTPLATE, p.durability(ArmorItem.Type.CHESTPLATE.getDurability(10))));
    public static final DeferredItem<CamouflageArmorItem> CAMOUFLAGE_LEGGINGS = ITEMS.registerItem("camouflage_leggings",
            p -> new CamouflageArmorItem(CAMOUFLAGE_MATERIAL, ArmorItem.Type.LEGGINGS, p.durability(ArmorItem.Type.LEGGINGS.getDurability(10))));
    public static final DeferredItem<CamouflageArmorItem> CAMOUFLAGE_BOOTS = ITEMS.registerItem("camouflage_boots",
            p -> new CamouflageArmorItem(CAMOUFLAGE_MATERIAL, ArmorItem.Type.BOOTS, p.durability(ArmorItem.Type.BOOTS.getDurability(10))));

    public static final DeferredItem<Item> RAW_DODO = ITEMS.registerSimpleItem("dodo",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.6F)
                    .effect(() -> new net.minecraft.world.effect.MobEffectInstance(MobEffects.HUNGER, 600, 0), 0.3F).build()));
    public static final DeferredItem<Item> COOKED_DODO = ITEMS.registerSimpleItem("cooked_dodo",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(8).saturationModifier(1.2F).build()));

    public static final DeferredItem<PrimitiveEggItem> DODO_EGG = ITEMS.registerItem("dodo_egg",
            p -> new PrimitiveEggItem(p, DODO, 8, false, false, null));
    public static final DeferredItem<PrimitiveEggItem> SPIDER_EGG = ITEMS.registerItem("spider_egg",
            p -> new PrimitiveEggItem(p, BABY_SPIDER, 1, false, true, "tooltip.primitivemobs.spider_egg"));
    public static final DeferredItem<PrimitiveEggItem> MYSTERY_EGG_1 = ITEMS.registerItem("mysteryegg1",
            p -> new PrimitiveEggItem(p, FESTIVE_CREEPER, 1, true, false, "tooltip.primitivemobs.mystery_egg"));
    public static final DeferredItem<PrimitiveEggItem> MYSTERY_EGG_2 = ITEMS.registerItem("mysteryegg2",
            p -> new PrimitiveEggItem(p, SUPPORT_CREEPER, 1, true, false, "tooltip.primitivemobs.mystery_egg"));
    public static final DeferredItem<PrimitiveEggItem> MYSTERY_EGG_3 = ITEMS.registerItem("mysteryegg3",
            p -> new PrimitiveEggItem(p, ROCKET_CREEPER, 1, true, false, "tooltip.primitivemobs.mystery_egg"));

    public static final DeferredItem<MimicOrbItem> MIMIC_ORB = ITEMS.registerItem("mimic_orb", MimicOrbItem::new);
    public static final DeferredItem<GoblinMaceItem> GOBLIN_MACE = ITEMS.registerItem("goblin_mace",
            p -> new GoblinMaceItem(GOBLIN_METAL_TIER, p.attributes(SwordItem.createAttributes(GOBLIN_METAL_TIER, 3, -3.0F))));
    public static final DeferredItem<WonderSapItem> WONDER_SAP = ITEMS.registerItem("wonder_sap", WonderSapItem::new);
    public static final DeferredItem<SpiderEggShellItem> SPIDER_EGGSHELL = ITEMS.registerItem("spider_eggshell", SpiderEggShellItem::new);

    // === Spawn Eggs (25) ===
    public static final DeferredItem<DeferredSpawnEggItem> BABY_SPIDER_EGG = egg("baby_spider", BABY_SPIDER, 0xB59468, 0xA80E0E);
    public static final DeferredItem<DeferredSpawnEggItem> BEWITCHED_TOME_EGG = egg("bewitched_tome", BEWITCHED_TOME, 0xB77A35, 0xD0D0D0);
    public static final DeferredItem<DeferredSpawnEggItem> BLAZING_JUGGERNAUT_EGG = egg("blazing_juggernaut", BLAZING_JUGGERNAUT, 0x30181C, 0xB0A938);
    public static final DeferredItem<DeferredSpawnEggItem> BRAIN_SLIME_EGG = egg("brain_slime", BRAIN_SLIME, 0xC696B0, 0xD1A5BD);
    public static final DeferredItem<DeferredSpawnEggItem> CHAMELEON_EGG = egg("chameleon", CHAMELEON, 0x048C00, 0x025600);
    public static final DeferredItem<DeferredSpawnEggItem> DODO_SPAWN_EGG = egg("dodo", DODO, 0x725643, 0xBCA18C);
    public static final DeferredItem<DeferredSpawnEggItem> FESTIVE_CREEPER_EGG = egg("festive_creeper", FESTIVE_CREEPER, 0xBC3608, 0x000000);
    public static final DeferredItem<DeferredSpawnEggItem> FILCH_LIZARD_EGG = egg("filch_lizard", FILCH_LIZARD, 0xC2B694, 0xD1CDC0);
    public static final DeferredItem<DeferredSpawnEggItem> FLAME_SPEWER_EGG = egg("flame_spewer", FLAME_SPEWER, 0x86462E, 0x8D6E66);
    public static final DeferredItem<DeferredSpawnEggItem> GOBLIN_EGG = egg("goblin", GOBLIN, 0x8B976D, 0x524137);
    public static final DeferredItem<DeferredSpawnEggItem> GROVE_SPRITE_EGG = egg("grovesprite", GROVE_SPRITE, 0x5B4E3D, 0x62A72F);
    public static final DeferredItem<DeferredSpawnEggItem> HARPY_EGG = egg("harpy", HARPY, 0x3D3454, 0xA4936B);
    public static final DeferredItem<DeferredSpawnEggItem> HAUNTED_TOOL_EGG = egg("haunted_tool", HAUNTED_TOOL, 0x493615, 0x684E1E);
    public static final DeferredItem<DeferredSpawnEggItem> LILY_LURKER_EGG = egg("lily_lurker", LILY_LURKER, 0x593D29, 0x3D3C1C);
    public static final DeferredItem<DeferredSpawnEggItem> LOST_MINER_EGG = egg("lost_miner", LOST_MINER, 0x6C3626, 0xBD8B72);
    public static final DeferredItem<DeferredSpawnEggItem> MIMIC_EGG = egg("mimic", MIMIC, 0xAB792D, 0x2A251D);
    public static final DeferredItem<DeferredSpawnEggItem> MOTHER_SPIDER_EGG = egg("mother_spider", MOTHER_SPIDER, 0x250522, 0xA80E0E);
    public static final DeferredItem<DeferredSpawnEggItem> ROCKET_CREEPER_EGG = egg("rocket_creeper", ROCKET_CREEPER, 0x4CA9D0, 0x000000);
    public static final DeferredItem<DeferredSpawnEggItem> SHEEPMAN_EGG = egg("sheepman", SHEEPMAN, 0x262626, 0xB39680);
    public static final DeferredItem<DeferredSpawnEggItem> SKELETON_WARRIOR_EGG = egg("skeleton_warrior", SKELETON_WARRIOR, 0xABA188, 0x6C5239);
    public static final DeferredItem<DeferredSpawnEggItem> SUPPORT_CREEPER_EGG = egg("support_creeper", SUPPORT_CREEPER, 0xDBBD2F, 0x000000);
    public static final DeferredItem<DeferredSpawnEggItem> TRAVELING_MERCHANT_EGG = egg("traveling_merchant", TRAVELING_MERCHANT, 0x606051, 0xBD8B72);
    public static final DeferredItem<DeferredSpawnEggItem> TREASURE_SLIME_EGG = egg("treasure_slime", TREASURE_SLIME, 0xFFF399, 0xFFE332);
    public static final DeferredItem<DeferredSpawnEggItem> TROLLAGER_EGG = egg("trollager", TROLLAGER, 0x56845D, 0x35251F);
    public static final DeferredItem<DeferredSpawnEggItem> VOID_EYE_EGG = egg("void_eye", VOID_EYE, 0x0C0D12, 0x8ECD79);

    public static final List<DeferredItem<DeferredSpawnEggItem>> ALL_SPAWN_EGGS = List.of(
            BABY_SPIDER_EGG, BEWITCHED_TOME_EGG, BLAZING_JUGGERNAUT_EGG, BRAIN_SLIME_EGG, CHAMELEON_EGG,
            DODO_SPAWN_EGG, FESTIVE_CREEPER_EGG, FILCH_LIZARD_EGG, FLAME_SPEWER_EGG, GOBLIN_EGG,
            GROVE_SPRITE_EGG, HARPY_EGG, HAUNTED_TOOL_EGG, LILY_LURKER_EGG, LOST_MINER_EGG,
            MIMIC_EGG, MOTHER_SPIDER_EGG, ROCKET_CREEPER_EGG, SHEEPMAN_EGG, SKELETON_WARRIOR_EGG,
            SUPPORT_CREEPER_EGG, TRAVELING_MERCHANT_EGG, TREASURE_SLIME_EGG, TROLLAGER_EGG, VOID_EYE_EGG
    );

    // Creative Mode Tab
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN_TAB =
            CREATIVE_TABS.register("main", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.primitivemobs.main"))
                    .icon(() -> new ItemStack(CAMOUFLAGE_DYE.get()))
                    .displayItems((params, output) -> {
                        // Tools & Armor
                        output.accept(GOBLIN_MACE.get());
                        output.accept(CAMOUFLAGE_HELMET.get());
                        output.accept(CAMOUFLAGE_CHESTPLATE.get());
                        output.accept(CAMOUFLAGE_LEGGINGS.get());
                        output.accept(CAMOUFLAGE_BOOTS.get());
                        // Drops, Foods & Eggs
                        output.accept(CAMOUFLAGE_DYE.get());
                        output.accept(WONDER_SAP.get());
                        output.accept(RAW_DODO.get());
                        output.accept(COOKED_DODO.get());
                        output.accept(DODO_EGG.get());
                        output.accept(SPIDER_EGG.get());
                        output.accept(SPIDER_EGGSHELL.get());
                        output.accept(MYSTERY_EGG_1.get());
                        output.accept(MYSTERY_EGG_2.get());
                        output.accept(MYSTERY_EGG_3.get());
                        // Utility
                        output.accept(MIMIC_ORB.get());
                        // Spawn Eggs (alphabetical)
                        for (DeferredItem<DeferredSpawnEggItem> egg : ALL_SPAWN_EGGS) {
                            output.accept(egg.get());
                        }
                    })
                    .build());

    private PMRegistry() {}

    private static <T extends net.minecraft.world.entity.Entity> DeferredHolder<EntityType<?>, EntityType<T>> entity(
            String name, EntityType.EntityFactory<T> factory, MobCategory category,
            java.util.function.UnaryOperator<EntityType.Builder<T>> configurer) {
        return ENTITY_TYPES.register(name, () -> configurer.apply(EntityType.Builder.of(factory, category))
                .build(PrimitiveMobs.rl(name).toString()));
    }

    private static DeferredItem<DeferredSpawnEggItem> egg(String name, DeferredHolder<EntityType<?>, ? extends EntityType<? extends net.minecraft.world.entity.Mob>> type, int bg, int fg) {
        return ITEMS.registerItem(name + "_spawn_egg", p -> new DeferredSpawnEggItem(type, bg, fg, p));
    }

    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(CHAMELEON.get(), ChameleonEntity.createAttributes().build());
        event.put(TREASURE_SLIME.get(), TreasureSlimeEntity.createAttributes().build());
        event.put(HAUNTED_TOOL.get(), HauntedToolEntity.createAttributes().build());
        event.put(GROVE_SPRITE.get(), GroveSpriteEntity.createAttributes().build());
        event.put(BEWITCHED_TOME.get(), BewitchedTomeEntity.createAttributes().build());
        event.put(FILCH_LIZARD.get(), FilchLizardEntity.createAttributes().build());
        event.put(BRAIN_SLIME.get(), BrainSlimeEntity.createAttributes().build());
        event.put(ROCKET_CREEPER.get(), RocketCreeperEntity.createAttributes().build());
        event.put(FESTIVE_CREEPER.get(), FestiveCreeperEntity.createAttributes().build());
        event.put(SUPPORT_CREEPER.get(), SupportCreeperEntity.createAttributes().build());
        event.put(SKELETON_WARRIOR.get(), SkeletonWarriorEntity.createAttributes().build());
        event.put(BLAZING_JUGGERNAUT.get(), BlazingJuggernautEntity.createAttributes().build());
        event.put(LILY_LURKER.get(), LilyLurkerEntity.createAttributes().build());
        event.put(MOTHER_SPIDER.get(), MotherSpiderEntity.createAttributes().build());
        event.put(BABY_SPIDER.get(), BabySpiderEntity.createAttributes().build());
        event.put(TROLLAGER.get(), TrollagerEntity.createAttributes().build());
        event.put(LOST_MINER.get(), LostMinerEntity.createAttributes().build());
        event.put(TRAVELING_MERCHANT.get(), TravelingMerchantEntity.createAttributes().build());
        event.put(DODO.get(), DodoEntity.createAttributes().build());
        event.put(MIMIC.get(), MimicEntity.createAttributes().build());
        event.put(SHEEPMAN.get(), SheepmanEntity.createAttributes().build());
        event.put(GOBLIN.get(), GoblinEntity.createAttributes().build());
        event.put(HARPY.get(), HarpyEntity.createAttributes().build());
        event.put(FLAME_SPEWER.get(), FlameSpewerEntity.createAttributes().build());
        event.put(VOID_EYE.get(), VoidEyeEntity.createAttributes().build());
    }

    public static void registerSpawnPlacements(RegisterSpawnPlacementsEvent event) {
        event.register(CHAMELEON.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (t, l, r, p, rand) -> PMConfig.isMobEnabled("chameleon") && l.getRawBrightness(p, 0) > 8, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(GROVE_SPRITE.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (t, l, r, p, rand) -> PMConfig.isMobEnabled("grovesprite") && l.getRawBrightness(p, 0) > 8, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(DODO.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (t, l, r, p, rand) -> PMConfig.isMobEnabled("dodo") && l.getBlockState(p.below()).is(net.minecraft.world.level.block.Blocks.MYCELIUM), RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(FILCH_LIZARD.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (t, l, r, p, rand) -> PMConfig.isMobEnabled("filch_lizard") && l.getRawBrightness(p, 0) > 8, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(TRAVELING_MERCHANT.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (t, l, r, p, rand) -> PMConfig.isMobEnabled("traveling_merchant") && l.getRawBrightness(p, 0) > 8, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(LOST_MINER.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (t, l, r, p, rand) -> PMConfig.isMobEnabled("lost_miner") && p.getY() >= -64 && p.getY() <= 48 && !l.canSeeSky(p), RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(SHEEPMAN.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (t, l, r, p, rand) -> PMConfig.isMobEnabled("sheepman"), RegisterSpawnPlacementsEvent.Operation.REPLACE);

        event.register(FESTIVE_CREEPER.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (t, l, r, p, rand) -> PMConfig.isMobEnabled("festive_creeper") && Monster.checkMonsterSpawnRules(t, l, r, p, rand), RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ROCKET_CREEPER.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (t, l, r, p, rand) -> PMConfig.isMobEnabled("rocket_creeper") && p.getY() >= 50 && Monster.checkMonsterSpawnRules(t, l, r, p, rand), RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(SUPPORT_CREEPER.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (t, l, r, p, rand) -> PMConfig.isMobEnabled("support_creeper") && Monster.checkMonsterSpawnRules(t, l, r, p, rand), RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(SKELETON_WARRIOR.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (t, l, r, p, rand) -> PMConfig.isMobEnabled("skeleton_warrior") && Monster.checkMonsterSpawnRules(t, l, r, p, rand), RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(TREASURE_SLIME.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (t, l, r, p, rand) -> PMConfig.isMobEnabled("treasure_slime")
                        && l.getDifficulty() != net.minecraft.world.Difficulty.PEACEFUL
                        && Monster.isDarkEnoughToSpawn(l, p, rand), RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(BRAIN_SLIME.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (t, l, r, p, rand) -> PMConfig.isMobEnabled("brain_slime") && l.getBlockState(p.below()).is(net.minecraft.world.level.block.Blocks.SAND), RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(MOTHER_SPIDER.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (t, l, r, p, rand) -> PMConfig.isMobEnabled("mother_spider") && Monster.checkMonsterSpawnRules(t, l, r, p, rand), RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(HAUNTED_TOOL.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (t, l, r, p, rand) -> PMConfig.isMobEnabled("haunted_tool") && Monster.checkMonsterSpawnRules(t, l, r, p, rand), RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(BEWITCHED_TOME.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (t, l, r, p, rand) -> PMConfig.isMobEnabled("bewitched_tome") && Monster.checkMonsterSpawnRules(t, l, r, p, rand), RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(TROLLAGER.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (t, l, r, p, rand) -> PMConfig.isMobEnabled("trollager") && p.getY() >= -64 && p.getY() <= 0 && Monster.checkMonsterSpawnRules(t, l, r, p, rand), RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(GOBLIN.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (t, l, r, p, rand) -> PMConfig.isMobEnabled("goblin") && p.getY() >= -64 && p.getY() <= 40 && Monster.checkMonsterSpawnRules(t, l, r, p, rand), RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(HARPY.get(), SpawnPlacementTypes.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (t, l, r, p, rand) -> PMConfig.isMobEnabled("harpy") && p.getY() >= 96 && Monster.checkAnyLightMonsterSpawnRules(t, l, r, p, rand), RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(BLAZING_JUGGERNAUT.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (t, l, r, p, rand) -> PMConfig.isMobEnabled("blazing_juggernaut") && Monster.checkAnyLightMonsterSpawnRules(t, l, r, p, rand), RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(FLAME_SPEWER.get(), SpawnPlacementTypes.IN_LAVA, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (t, l, r, p, rand) -> PMConfig.isMobEnabled("flame_spewer"), RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(LILY_LURKER.get(), SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (t, l, r, p, rand) -> PMConfig.isMobEnabled("lily_lurker") && p.getY() >= 50, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(VOID_EYE.get(), SpawnPlacementTypes.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (t, l, r, p, rand) -> PMConfig.isMobEnabled("void_eye") && Monster.checkAnyLightMonsterSpawnRules(t, l, r, p, rand), RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(MIMIC.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (t, l, r, p, rand) -> PMConfig.isMobEnabled("mimic") && PMConfig.MIMIC_SPAWN_IN_CAVES.get() && p.getY() <= 40 && Monster.checkMonsterSpawnRules(t, l, r, p, rand), RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }
}
