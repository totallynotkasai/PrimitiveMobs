package net.daveyx0.primitivemobs.data;

import net.daveyx0.primitivemobs.PrimitiveMobs;
import net.daveyx0.primitivemobs.registry.PMRegistry;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.advancements.critereon.KilledTrigger;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.data.AdvancementProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

public class PMAdvancementProvider extends AdvancementProvider {
    public PMAdvancementProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries, ExistingFileHelper helper) {
        super(output, registries, helper, List.of(new Generator()));
    }

    private static class Generator implements AdvancementGenerator {
        @Override
        public void generate(HolderLookup.Provider registries, Consumer<AdvancementHolder> saver, ExistingFileHelper helper) {
            AdvancementHolder root = Advancement.Builder.advancement()
                    .display(PMRegistry.CAMOUFLAGE_DYE.get(),
                            Component.translatable("advancements.primitivemobs.root.title"),
                            Component.translatable("advancements.primitivemobs.root.description"),
                            ResourceLocation.withDefaultNamespace("textures/block/moss_block.png"),
                            AdvancementType.TASK, false, false, false)
                    .addCriterion("obtain_dye", InventoryChangeTrigger.TriggerInstance.hasItems(PMRegistry.CAMOUFLAGE_DYE.get()))
                    .save(saver, PrimitiveMobs.rl("root").toString());

            AdvancementHolder camoDye = Advancement.Builder.advancement().parent(root)
                    .display(PMRegistry.CAMOUFLAGE_DYE.get(),
                            Component.translatable("advancements.primitivemobs.camouflage_dye.title"),
                            Component.translatable("advancements.primitivemobs.camouflage_dye.description"),
                            null, AdvancementType.TASK, true, true, false)
                    .addCriterion("has_dye", InventoryChangeTrigger.TriggerInstance.hasItems(PMRegistry.CAMOUFLAGE_DYE.get()))
                    .save(saver, PrimitiveMobs.rl("camouflage_dye").toString());

            Advancement.Builder.advancement().parent(camoDye)
                    .display(PMRegistry.CAMOUFLAGE_CHESTPLATE.get(),
                            Component.translatable("advancements.primitivemobs.camouflage_armor.title"),
                            Component.translatable("advancements.primitivemobs.camouflage_armor.description"),
                            null, AdvancementType.GOAL, true, true, false)
                    .addCriterion("has_armor", InventoryChangeTrigger.TriggerInstance.hasItems(PMRegistry.CAMOUFLAGE_CHESTPLATE.get()))
                    .save(saver, PrimitiveMobs.rl("camouflage_armor").toString());

            Advancement.Builder.advancement().parent(root)
                    .display(PMRegistry.SPIDER_EGG.get(),
                            Component.translatable("advancements.primitivemobs.spider_egg.title"),
                            Component.translatable("advancements.primitivemobs.spider_egg.description"),
                            null, AdvancementType.TASK, true, true, false)
                    .addCriterion("has_spider_egg", InventoryChangeTrigger.TriggerInstance.hasItems(PMRegistry.SPIDER_EGG.get()))
                    .save(saver, PrimitiveMobs.rl("spider_egg").toString());

            Advancement.Builder.advancement().parent(root)
                    .display(PMRegistry.MIMIC_ORB.get(),
                            Component.translatable("advancements.primitivemobs.mimic_orb.title"),
                            Component.translatable("advancements.primitivemobs.mimic_orb.description"),
                            null, AdvancementType.CHALLENGE, true, true, false)
                    .addCriterion("kill_mimic", KilledTrigger.TriggerInstance.playerKilledEntity(
                            EntityPredicate.Builder.entity().of(PMRegistry.MIMIC.get())))
                    .save(saver, PrimitiveMobs.rl("mimic_orb").toString());

            Advancement.Builder.advancement().parent(root)
                    .display(PMRegistry.GOBLIN_MACE.get(),
                            Component.translatable("advancements.primitivemobs.goblin_mace.title"),
                            Component.translatable("advancements.primitivemobs.goblin_mace.description"),
                            null, AdvancementType.TASK, true, true, false)
                    .addCriterion("has_mace", InventoryChangeTrigger.TriggerInstance.hasItems(PMRegistry.GOBLIN_MACE.get()))
                    .save(saver, PrimitiveMobs.rl("goblin_mace").toString());

            Advancement.Builder.advancement().parent(root)
                    .display(PMRegistry.WONDER_SAP.get(),
                            Component.translatable("advancements.primitivemobs.wonder_sap.title"),
                            Component.translatable("advancements.primitivemobs.wonder_sap.description"),
                            null, AdvancementType.TASK, true, true, false)
                    .addCriterion("has_sap", InventoryChangeTrigger.TriggerInstance.hasItems(PMRegistry.WONDER_SAP.get()))
                    .save(saver, PrimitiveMobs.rl("wonder_sap").toString());
        }
    }
}
