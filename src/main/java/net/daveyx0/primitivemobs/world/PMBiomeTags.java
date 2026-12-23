package net.daveyx0.primitivemobs.world;

import net.daveyx0.primitivemobs.PrimitiveMobs;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;

public final class PMBiomeTags {
    public static final TagKey<Biome> SPAWNS_CHAMELEON = tag("spawns_chameleon");
    public static final TagKey<Biome> SPAWNS_GROVE_SPRITE = tag("spawns_grove_sprite");
    public static final TagKey<Biome> SPAWNS_BRAIN_SLIME = tag("spawns_brain_slime");
    public static final TagKey<Biome> SPAWNS_LILY_LURKER = tag("spawns_lily_lurker");
    public static final TagKey<Biome> SPAWNS_FILCH_LIZARD = tag("spawns_filch_lizard");
    public static final TagKey<Biome> SPAWNS_DODO = tag("spawns_dodo");
    public static final TagKey<Biome> SPAWNS_HARPY = tag("spawns_harpy");
    public static final TagKey<Biome> SPAWNS_SHEEPMAN = tag("spawns_sheepman");
    public static final TagKey<Biome> SPAWNS_BLAZING_JUGGERNAUT = tag("spawns_blazing_juggernaut");
    public static final TagKey<Biome> SPAWNS_FLAME_SPEWER = tag("spawns_flame_spewer");
    public static final TagKey<Biome> SPAWNS_VOID_EYE = tag("spawns_void_eye");
    public static final TagKey<Biome> SPAWNS_OVERWORLD_MONSTERS = tag("spawns_overworld_monsters");
    public static final TagKey<Biome> SPAWNS_OVERWORLD_PASSIVE = tag("spawns_overworld_passive");

    private PMBiomeTags() {}

    private static TagKey<Biome> tag(String name) {
        return TagKey.create(Registries.BIOME, PrimitiveMobs.rl(name));
    }
}
