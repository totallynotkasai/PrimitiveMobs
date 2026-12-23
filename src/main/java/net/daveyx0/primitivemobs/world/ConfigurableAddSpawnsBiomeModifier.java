package net.daveyx0.primitivemobs.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.daveyx0.primitivemobs.config.PMConfig;
import net.daveyx0.primitivemobs.registry.PMRegistry;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.ModifiableBiomeInfo;

import java.util.List;

/**
 * Config-gated AddSpawns biome modifier so toggling a mob off in PMConfig cleanly disables
 * its natural biome spawns without requiring custom datapack overrides.
 */
public record ConfigurableAddSpawnsBiomeModifier(
        String configKey,
        HolderSet<Biome> biomes,
        MobCategory category,
        List<MobSpawnSettings.SpawnerData> spawners
) implements BiomeModifier {

    public static final MapCodec<ConfigurableAddSpawnsBiomeModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.STRING.fieldOf("config_key").forGetter(ConfigurableAddSpawnsBiomeModifier::configKey),
                    Biome.LIST_CODEC.fieldOf("biomes").forGetter(ConfigurableAddSpawnsBiomeModifier::biomes),
                    MobCategory.CODEC.fieldOf("category").forGetter(ConfigurableAddSpawnsBiomeModifier::category),
                    MobSpawnSettings.SpawnerData.CODEC.listOf().fieldOf("spawners").forGetter(ConfigurableAddSpawnsBiomeModifier::spawners)
            ).apply(instance, ConfigurableAddSpawnsBiomeModifier::new));

    @Override
    public void modify(Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
        if (phase == Phase.ADD && biomes.contains(biome) && PMConfig.isMobEnabled(configKey)) {
            for (MobSpawnSettings.SpawnerData spawner : spawners) {
                builder.getMobSpawnSettings().addSpawn(category, spawner);
            }
        }
    }

    @Override
    public MapCodec<? extends BiomeModifier> codec() {
        return PMRegistry.CONFIGURABLE_ADD_SPAWNS.get();
    }
}
