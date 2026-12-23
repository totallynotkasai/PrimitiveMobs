package net.daveyx0.primitivemobs.data;

import net.daveyx0.primitivemobs.PrimitiveMobs;
import net.daveyx0.primitivemobs.registry.PMRegistry;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredItem;

public class PMItemModelProvider extends ItemModelProvider {
    public PMItemModelProvider(PackOutput output, ExistingFileHelper helper) {
        super(output, PrimitiveMobs.MOD_ID, helper);
    }

    @Override
    protected void registerModels() {
        item("camouflage_dye", "item/camouflage_dye");
        item("dodo", "item/dodo");
        item("cooked_dodo", "item/cooked_dodo");
        item("dodo_egg", "item/dodoegg");
        item("mimic_orb", "item/mimicorb");
        item("wonder_sap", "item/wonder_sap");
        item("spider_egg", "item/spideregg");
        item("spider_eggshell", "item/spidereggshell");
        item("mysteryegg1", "item/mysteryegg1");
        item("mysteryegg2", "item/mysteryegg2");
        item("mysteryegg3", "item/mysteryegg3");
        handheld("goblin_mace", "item/goblin_mace");

        dyeableArmor("camouflage_helmet", "leather_helmet");
        dyeableArmor("camouflage_chestplate", "leather_chestplate");
        dyeableArmor("camouflage_leggings", "leather_leggings");
        dyeableArmor("camouflage_boots", "leather_boots");

        for (DeferredItem<DeferredSpawnEggItem> egg : PMRegistry.ALL_SPAWN_EGGS) {
            withExistingParent(egg.getId().getPath(), mcLoc("item/template_spawn_egg"));
        }
    }

    private void item(String name, String texture) {
        getBuilder(name)
                .parent(new ModelFile.UncheckedModelFile("item/generated"))
                .texture("layer0", PrimitiveMobs.rl(texture));
    }

    private void handheld(String name, String texture) {
        getBuilder(name)
                .parent(new ModelFile.UncheckedModelFile("item/handheld"))
                .texture("layer0", PrimitiveMobs.rl(texture));
    }

    private void dyeableArmor(String name, String vanillaLeather) {
        getBuilder(name)
                .parent(new ModelFile.UncheckedModelFile("item/generated"))
                .texture("layer0", ResourceLocation.withDefaultNamespace("item/" + vanillaLeather))
                .texture("layer1", ResourceLocation.withDefaultNamespace("item/" + vanillaLeather + "_overlay"));
    }
}
