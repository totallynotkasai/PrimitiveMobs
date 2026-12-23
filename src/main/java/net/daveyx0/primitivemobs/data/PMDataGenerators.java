package net.daveyx0.primitivemobs.data;

import net.daveyx0.primitivemobs.PrimitiveMobs;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;

import java.util.concurrent.CompletableFuture;

@EventBusSubscriber(modid = PrimitiveMobs.MOD_ID)
public final class PMDataGenerators {
    private PMDataGenerators() {}

    @SubscribeEvent
    public static void gatherData(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput output = generator.getPackOutput();
        ExistingFileHelper helper = event.getExistingFileHelper();
        CompletableFuture<HolderLookup.Provider> lookup = event.getLookupProvider();

        generator.addProvider(event.includeClient(), new PMItemModelProvider(output, helper));
        generator.addProvider(event.includeServer(), new PMBiomeTagsProvider(output, lookup, helper));
        generator.addProvider(event.includeServer(), new PMDatapackProvider(output, lookup));
        generator.addProvider(event.includeServer(), new PMLootTableProvider(output, lookup));
        generator.addProvider(event.includeServer(), new PMRecipeProvider(output, lookup));
        generator.addProvider(event.includeServer(), new PMAdvancementProvider(output, lookup, helper));
    }
}
