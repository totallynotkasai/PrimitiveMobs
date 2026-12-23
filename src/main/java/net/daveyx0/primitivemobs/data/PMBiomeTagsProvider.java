package net.daveyx0.primitivemobs.data;

import net.daveyx0.primitivemobs.PrimitiveMobs;
import net.daveyx0.primitivemobs.world.PMBiomeTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.BiomeTagsProvider;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.biome.Biomes;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import java.util.concurrent.CompletableFuture;

public class PMBiomeTagsProvider extends BiomeTagsProvider {
    public PMBiomeTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup, ExistingFileHelper helper) {
        super(output, lookup, PrimitiveMobs.MOD_ID, helper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(PMBiomeTags.SPAWNS_CHAMELEON)
                .addTag(BiomeTags.IS_FOREST)
                .addTag(BiomeTags.IS_JUNGLE);
        tag(PMBiomeTags.SPAWNS_GROVE_SPRITE)
                .addTag(BiomeTags.IS_FOREST);
        tag(PMBiomeTags.SPAWNS_BRAIN_SLIME)
                .addTag(BiomeTags.IS_BEACH);
        tag(PMBiomeTags.SPAWNS_LILY_LURKER)
                .addTag(Tags.Biomes.IS_SWAMP);
        tag(PMBiomeTags.SPAWNS_FILCH_LIZARD)
                .addTag(Tags.Biomes.IS_SANDY)
                .addTag(Tags.Biomes.IS_DESERT);
        tag(PMBiomeTags.SPAWNS_DODO)
                .add(Biomes.MUSHROOM_FIELDS);
        tag(PMBiomeTags.SPAWNS_HARPY)
                .addTag(BiomeTags.IS_MOUNTAIN)
                .addTag(Tags.Biomes.IS_MOUNTAIN_PEAK);
        tag(PMBiomeTags.SPAWNS_SHEEPMAN)
                .add(Biomes.NETHER_WASTES)
                .add(Biomes.CRIMSON_FOREST);
        tag(PMBiomeTags.SPAWNS_BLAZING_JUGGERNAUT)
                .addTag(BiomeTags.IS_NETHER);
        tag(PMBiomeTags.SPAWNS_FLAME_SPEWER)
                .addTag(BiomeTags.IS_NETHER);
        tag(PMBiomeTags.SPAWNS_VOID_EYE)
                .addTag(BiomeTags.IS_END)
                .addTag(BiomeTags.IS_OVERWORLD);
        tag(PMBiomeTags.SPAWNS_OVERWORLD_MONSTERS)
                .addTag(BiomeTags.IS_OVERWORLD);
        tag(PMBiomeTags.SPAWNS_OVERWORLD_PASSIVE)
                .addTag(BiomeTags.IS_OVERWORLD);
    }
}
