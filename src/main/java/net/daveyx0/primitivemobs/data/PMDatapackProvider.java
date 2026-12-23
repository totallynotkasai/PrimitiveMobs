package net.daveyx0.primitivemobs.data;

import net.daveyx0.primitivemobs.PrimitiveMobs;
import net.daveyx0.primitivemobs.registry.PMRegistry;
import net.daveyx0.primitivemobs.world.ConfigurableAddSpawnsBiomeModifier;
import net.daveyx0.primitivemobs.world.PMBiomeTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.neoforged.neoforge.common.data.DatapackBuiltinEntriesProvider;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

public class PMDatapackProvider extends DatapackBuiltinEntriesProvider {
    private static final RegistrySetBuilder BUILDER = new RegistrySetBuilder()
            .add(NeoForgeRegistries.Keys.BIOME_MODIFIERS, ctx -> {
                var biomes = ctx.lookup(Registries.BIOME);
                add(ctx, biomes, "chameleon", PMBiomeTags.SPAWNS_CHAMELEON, MobCategory.CREATURE, PMRegistry.CHAMELEON.get(), 12, 1, 3);
                add(ctx, biomes, "grovesprite", PMBiomeTags.SPAWNS_GROVE_SPRITE, MobCategory.CREATURE, PMRegistry.GROVE_SPRITE.get(), 10, 1, 2);
                add(ctx, biomes, "dodo", PMBiomeTags.SPAWNS_DODO, MobCategory.CREATURE, PMRegistry.DODO.get(), 12, 1, 2);
                add(ctx, biomes, "filch_lizard", PMBiomeTags.SPAWNS_FILCH_LIZARD, MobCategory.CREATURE, PMRegistry.FILCH_LIZARD.get(), 6, 1, 2);
                add(ctx, biomes, "traveling_merchant", PMBiomeTags.SPAWNS_OVERWORLD_PASSIVE, MobCategory.CREATURE, PMRegistry.TRAVELING_MERCHANT.get(), 2, 1, 1);
                add(ctx, biomes, "lost_miner", PMBiomeTags.SPAWNS_OVERWORLD_PASSIVE, MobCategory.CREATURE, PMRegistry.LOST_MINER.get(), 2, 1, 1);
                add(ctx, biomes, "sheepman", PMBiomeTags.SPAWNS_SHEEPMAN, MobCategory.CREATURE, PMRegistry.SHEEPMAN.get(), 10, 1, 2);

                add(ctx, biomes, "brain_slime", PMBiomeTags.SPAWNS_BRAIN_SLIME, MobCategory.MONSTER, PMRegistry.BRAIN_SLIME.get(), 20, 1, 2);
                add(ctx, biomes, "lily_lurker", PMBiomeTags.SPAWNS_LILY_LURKER, MobCategory.MONSTER, PMRegistry.LILY_LURKER.get(), 16, 1, 2);
                add(ctx, biomes, "harpy", PMBiomeTags.SPAWNS_HARPY, MobCategory.MONSTER, PMRegistry.HARPY.get(), 14, 1, 3);
                add(ctx, biomes, "blazing_juggernaut", PMBiomeTags.SPAWNS_BLAZING_JUGGERNAUT, MobCategory.MONSTER, PMRegistry.BLAZING_JUGGERNAUT.get(), 8, 1, 2);
                add(ctx, biomes, "flame_spewer", PMBiomeTags.SPAWNS_FLAME_SPEWER, MobCategory.MONSTER, PMRegistry.FLAME_SPEWER.get(), 12, 1, 2);
                add(ctx, biomes, "void_eye", PMBiomeTags.SPAWNS_VOID_EYE, MobCategory.MONSTER, PMRegistry.VOID_EYE.get(), 6, 1, 1);

                add(ctx, biomes, "festive_creeper", PMBiomeTags.SPAWNS_OVERWORLD_MONSTERS, MobCategory.MONSTER, PMRegistry.FESTIVE_CREEPER.get(), 8, 1, 2);
                add(ctx, biomes, "rocket_creeper", PMBiomeTags.SPAWNS_OVERWORLD_MONSTERS, MobCategory.MONSTER, PMRegistry.ROCKET_CREEPER.get(), 18, 1, 2);
                add(ctx, biomes, "support_creeper", PMBiomeTags.SPAWNS_OVERWORLD_MONSTERS, MobCategory.MONSTER, PMRegistry.SUPPORT_CREEPER.get(), 12, 1, 2);
                add(ctx, biomes, "skeleton_warrior", PMBiomeTags.SPAWNS_OVERWORLD_MONSTERS, MobCategory.MONSTER, PMRegistry.SKELETON_WARRIOR.get(), 35, 1, 3);
                add(ctx, biomes, "treasure_slime", PMBiomeTags.SPAWNS_OVERWORLD_MONSTERS, MobCategory.MONSTER, PMRegistry.TREASURE_SLIME.get(), 10, 1, 1);
                add(ctx, biomes, "mother_spider", PMBiomeTags.SPAWNS_OVERWORLD_MONSTERS, MobCategory.MONSTER, PMRegistry.MOTHER_SPIDER.get(), 16, 1, 1);
                add(ctx, biomes, "haunted_tool", PMBiomeTags.SPAWNS_OVERWORLD_MONSTERS, MobCategory.MONSTER, PMRegistry.HAUNTED_TOOL.get(), 20, 1, 1);
                add(ctx, biomes, "bewitched_tome", PMBiomeTags.SPAWNS_OVERWORLD_MONSTERS, MobCategory.MONSTER, PMRegistry.BEWITCHED_TOME.get(), 10, 1, 1);
                add(ctx, biomes, "trollager", PMBiomeTags.SPAWNS_OVERWORLD_MONSTERS, MobCategory.MONSTER, PMRegistry.TROLLAGER.get(), 8, 1, 1);
                add(ctx, biomes, "goblin", PMBiomeTags.SPAWNS_OVERWORLD_MONSTERS, MobCategory.MONSTER, PMRegistry.GOBLIN.get(), 18, 1, 3);
                add(ctx, biomes, "mimic", PMBiomeTags.SPAWNS_OVERWORLD_MONSTERS, MobCategory.MONSTER, PMRegistry.MIMIC.get(), 4, 1, 1);
            });

    public PMDatapackProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, BUILDER, Set.of(PrimitiveMobs.MOD_ID));
    }

    private static void add(net.minecraft.data.worldgen.BootstrapContext<BiomeModifier> ctx,
                            net.minecraft.core.HolderGetter<Biome> biomes,
                            String key, TagKey<Biome> tag, MobCategory category,
                            EntityType<?> entity, int weight, int min, int max) {
        ctx.register(ResourceKey.create(NeoForgeRegistries.Keys.BIOME_MODIFIERS, PrimitiveMobs.rl("spawn_" + key)),
                new ConfigurableAddSpawnsBiomeModifier(key, biomes.getOrThrow(tag), category,
                        List.of(new MobSpawnSettings.SpawnerData(entity, weight, min, max))));
    }
}
