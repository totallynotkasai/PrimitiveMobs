package net.daveyx0.primitivemobs.config;

import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.HashMap;
import java.util.Map;

public final class PMConfig {
    private static final Map<String, ModConfigSpec.BooleanValue> MOB_TOGGLES = new HashMap<>();

    public static final ModConfigSpec COMMON_SPEC;
    public static final ModConfigSpec CLIENT_SPEC;

    // Mob toggles
    public static final ModConfigSpec.BooleanValue ENABLE_CHAMELEON;
    public static final ModConfigSpec.BooleanValue ENABLE_TREASURE_SLIME;
    public static final ModConfigSpec.BooleanValue ENABLE_HAUNTED_TOOL;
    public static final ModConfigSpec.BooleanValue ENABLE_GROVE_SPRITE;
    public static final ModConfigSpec.BooleanValue ENABLE_BEWITCHED_TOME;
    public static final ModConfigSpec.BooleanValue ENABLE_FILCH_LIZARD;
    public static final ModConfigSpec.BooleanValue ENABLE_BRAIN_SLIME;
    public static final ModConfigSpec.BooleanValue ENABLE_ROCKET_CREEPER;
    public static final ModConfigSpec.BooleanValue ENABLE_FESTIVE_CREEPER;
    public static final ModConfigSpec.BooleanValue ENABLE_SUPPORT_CREEPER;
    public static final ModConfigSpec.BooleanValue ENABLE_SKELETON_WARRIOR;
    public static final ModConfigSpec.BooleanValue ENABLE_BLAZING_JUGGERNAUT;
    public static final ModConfigSpec.BooleanValue ENABLE_LILY_LURKER;
    public static final ModConfigSpec.BooleanValue ENABLE_SPIDER_FAMILY;
    public static final ModConfigSpec.BooleanValue ENABLE_TROLLAGER;
    public static final ModConfigSpec.BooleanValue ENABLE_LOST_MINER;
    public static final ModConfigSpec.BooleanValue ENABLE_TRAVELING_MERCHANT;
    public static final ModConfigSpec.BooleanValue ENABLE_DODO;
    public static final ModConfigSpec.BooleanValue ENABLE_MIMIC;
    public static final ModConfigSpec.BooleanValue ENABLE_SHEEPMAN;
    public static final ModConfigSpec.BooleanValue ENABLE_GOBLIN;
    public static final ModConfigSpec.BooleanValue ENABLE_HARPY;
    public static final ModConfigSpec.BooleanValue ENABLE_FLAME_SPEWER;
    public static final ModConfigSpec.BooleanValue ENABLE_VOID_EYE;

    // Mob-specific mechanics
    public static final ModConfigSpec.BooleanValue FESTIVE_CREEPER_DESTRUCTION;
    public static final ModConfigSpec.IntValue MAX_SPIDER_FAMILY_SIZE;
    public static final ModConfigSpec.BooleanValue LOST_MINER_SOUNDS;
    public static final ModConfigSpec.IntValue LOST_MINER_EMERALD_MIN;
    public static final ModConfigSpec.IntValue LOST_MINER_EMERALD_BONUS;
    public static final ModConfigSpec.BooleanValue TROLLAGER_DESTRUCTION;
    public static final ModConfigSpec.IntValue TAMEABLE_SLIME_CHANCE;
    public static final ModConfigSpec.IntValue FILCH_LIZARD_LOOT_CHANCE;
    public static final ModConfigSpec.BooleanValue GOBLIN_ITEM_THEFT;
    public static final ModConfigSpec.BooleanValue MERCHANT_CAN_SETTLE;
    public static final ModConfigSpec.BooleanValue DODO_MYCELIUM;
    public static final ModConfigSpec.BooleanValue ROCKET_CREEPER_ALWAYS_JUMP;
    public static final ModConfigSpec.BooleanValue HAUNTED_TOOL_FULL_DURABILITY;
    public static final ModConfigSpec.BooleanValue GROVE_SPRITES_PLANT;
    public static final ModConfigSpec.BooleanValue MIMIC_SPAWN_IN_CAVES;
    public static final ModConfigSpec.IntValue MIMIC_SPAWN_RARITY;

    // Client HUD & visual settings
    public static final ModConfigSpec.DoubleValue BRAIN_SLIME_OVERLAY_OPACITY;
    public static final ModConfigSpec.BooleanValue BRAIN_SLIME_REDUCED_OBSTRUCTION;
    public static final ModConfigSpec.BooleanValue CAMOUFLAGE_STEALTH_PARTICLES;

    static {
        ModConfigSpec.Builder common = new ModConfigSpec.Builder();
        common.comment("Enable or disable individual Primitive Mobs creatures (controls natural spawns).").push("mobs");

        ENABLE_CHAMELEON = toggle(common, "chameleon", true, "Enable Chameleon");
        ENABLE_TREASURE_SLIME = toggle(common, "treasure_slime", true, "Enable Treasure Slime");
        ENABLE_HAUNTED_TOOL = toggle(common, "haunted_tool", true, "Enable Haunted Tool");
        ENABLE_GROVE_SPRITE = toggle(common, "grovesprite", true, "Enable Grove Sprite");
        ENABLE_BEWITCHED_TOME = toggle(common, "bewitched_tome", true, "Enable Bewitched Tome");
        ENABLE_FILCH_LIZARD = toggle(common, "filch_lizard", true, "Enable Filch Lizard");
        ENABLE_BRAIN_SLIME = toggle(common, "brain_slime", true, "Enable Brain Slime");
        ENABLE_ROCKET_CREEPER = toggle(common, "rocket_creeper", true, "Enable Rocket Creeper");
        ENABLE_FESTIVE_CREEPER = toggle(common, "festive_creeper", true, "Enable Festive Creeper");
        ENABLE_SUPPORT_CREEPER = toggle(common, "support_creeper", true, "Enable Support Creeper");
        ENABLE_SKELETON_WARRIOR = toggle(common, "skeleton_warrior", true, "Enable Skeleton Warrior");
        ENABLE_BLAZING_JUGGERNAUT = toggle(common, "blazing_juggernaut", true, "Enable Blazing Juggernaut");
        ENABLE_LILY_LURKER = toggle(common, "lily_lurker", true, "Enable Lily Lurker");
        ENABLE_SPIDER_FAMILY = toggle(common, "mother_spider", true, "Enable Mother Spider and Baby Spider");
        MOB_TOGGLES.put("baby_spider", ENABLE_SPIDER_FAMILY);
        ENABLE_TROLLAGER = toggle(common, "trollager", true, "Enable Trollager");
        ENABLE_LOST_MINER = toggle(common, "lost_miner", true, "Enable Lost Miner");
        ENABLE_TRAVELING_MERCHANT = toggle(common, "traveling_merchant", true, "Enable Traveling Merchant");
        ENABLE_DODO = toggle(common, "dodo", true, "Enable Dodo");
        ENABLE_MIMIC = toggle(common, "mimic", true, "Enable Mimic");
        ENABLE_SHEEPMAN = toggle(common, "sheepman", true, "Enable Sheepman");
        ENABLE_GOBLIN = toggle(common, "goblin", true, "Enable Goblin");
        ENABLE_HARPY = toggle(common, "harpy", true, "Enable Harpy");
        ENABLE_FLAME_SPEWER = toggle(common, "flame_spewer", true, "Enable Flame Spewer");
        ENABLE_VOID_EYE = toggle(common, "void_eye", true, "Enable Void Eye");

        common.pop();

        common.comment("Mob-specific behavior and balance settings.").push("mechanics");

        FESTIVE_CREEPER_DESTRUCTION = common
                .comment("Allow Festive Creeper thrown TNT to damage terrain (also respects mobGriefing gamerule).")
                .define("festiveCreeperDestruction", true);
        MAX_SPIDER_FAMILY_SIZE = common
                .comment("Maximum number of Baby Spiders that can spawn riding a Mother Spider.")
                .defineInRange("maxSpiderFamilySize", 6, 0, 12);
        LOST_MINER_SOUNDS = common
                .comment("Allow Lost Miners to make villager sounds.")
                .define("lostMinerSounds", true);
        LOST_MINER_EMERALD_MIN = common
                .comment("Minimum number of emeralds awarded for rescuing a Lost Miner.")
                .defineInRange("lostMinerEmeraldMin", 2, 0, 64);
        LOST_MINER_EMERALD_BONUS = common
                .comment("Maximum random bonus emeralds added on top of the minimum reward.")
                .defineInRange("lostMinerEmeraldBonus", 2, 0, 64);
        TROLLAGER_DESTRUCTION = common
                .comment("Allow Trollager smash/boulder attacks to break blocks (also respects mobGriefing gamerule).")
                .define("trollagerDestruction", true);
        TAMEABLE_SLIME_CHANCE = common
                .comment("Percentage chance for a Treasure Slime to spawn as a tameable variant.")
                .defineInRange("tameableSlimeChance", 5, 0, 100);
        FILCH_LIZARD_LOOT_CHANCE = common
                .comment("Percentage chance for a Filch Lizard to spawn holding loot.")
                .defineInRange("filchLizardLootChance", 25, 0, 100);
        GOBLIN_ITEM_THEFT = common
                .comment("Allow Goblins and Filch Lizards to steal items from players.")
                .define("goblinItemTheft", true);
        MERCHANT_CAN_SETTLE = common
                .comment("Allow Traveling Merchants to settle permanently when given an Emerald Block.")
                .define("merchantCanSettle", true);
        DODO_MYCELIUM = common
                .comment("Allow Dodos to slowly convert grass blocks underneath them into mycelium.")
                .define("dodoMycelium", true);
        ROCKET_CREEPER_ALWAYS_JUMP = common
                .comment("Allow Rocket Creepers to launch even under low ceilings.")
                .define("rocketCreeperAlwaysJump", false);
        HAUNTED_TOOL_FULL_DURABILITY = common
                .comment("Drop Haunted Tool weapons/tools at full durability.")
                .define("hauntedToolFullDurability", false);
        GROVE_SPRITES_PLANT = common
                .comment("Allow Grove Sprites to plant saplings they are holding.")
                .define("groveSpritesPlant", true);
        MIMIC_SPAWN_IN_CAVES = common
                .comment("Allow disguised Mimic chests to spawn naturally underground.")
                .define("mimicSpawnInCaves", true);
        MIMIC_SPAWN_RARITY = common
                .comment("Relative rarity for natural Mimic spawns (higher = rarer, 0 = disabled).")
                .defineInRange("mimicSpawnRarity", 25, 0, 200);

        common.pop();
        COMMON_SPEC = common.build();

        ModConfigSpec.Builder client = new ModConfigSpec.Builder();
        client.comment("Client-side HUD and visual preferences.").push("client");

        BRAIN_SLIME_OVERLAY_OPACITY = client
                .comment("Opacity of the Brain Slime vision overlay (0.0 disables the overlay completely).")
                .defineInRange("brainSlimeOverlayOpacity", 0.75D, 0.0D, 1.0D);
        BRAIN_SLIME_REDUCED_OBSTRUCTION = client
                .comment("Use a lighter edge vignette for the Brain Slime overlay to improve readability.")
                .define("brainSlimeReducedObstruction", false);
        CAMOUFLAGE_STEALTH_PARTICLES = client
                .comment("Show subtle green sparkles while wearing a full set of Camouflage Armor.")
                .define("camouflageStealthParticles", true);

        client.pop();
        CLIENT_SPEC = client.build();
    }

    private PMConfig() {}

    private static ModConfigSpec.BooleanValue toggle(ModConfigSpec.Builder builder, String mobKey, boolean defaultValue, String comment) {
        ModConfigSpec.BooleanValue value = builder.comment(comment).define("enable_" + mobKey, defaultValue);
        MOB_TOGGLES.put(mobKey, value);
        return value;
    }

    public static boolean isMobEnabled(String mobKey) {
        ModConfigSpec.BooleanValue value = MOB_TOGGLES.get(mobKey);
        return value == null || value.get();
    }
}
