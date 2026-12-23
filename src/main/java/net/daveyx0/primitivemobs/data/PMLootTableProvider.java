package net.daveyx0.primitivemobs.data;

import net.daveyx0.primitivemobs.entity.monster.HauntedToolEntity;
import net.daveyx0.primitivemobs.entity.monster.TreasureSlimeEntity;
import net.daveyx0.primitivemobs.entity.passive.FilchLizardEntity;
import net.daveyx0.primitivemobs.event.PMEvents;
import net.daveyx0.primitivemobs.registry.PMRegistry;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.EntityLootSubProvider;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;
import java.util.stream.Stream;

public class PMLootTableProvider extends LootTableProvider {
    public PMLootTableProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, Set.of(), List.of(
                new SubProviderEntry(PMEntityLoot::new, LootContextParamSets.ENTITY),
                new SubProviderEntry(PMGiftAndChestLoot::new, LootContextParamSets.GIFT)
        ), registries);
    }

    private static class PMEntityLoot extends EntityLootSubProvider {
        protected PMEntityLoot(HolderLookup.Provider registries) {
            super(FeatureFlags.REGISTRY.allFlags(), registries);
        }

        @Override
        public void generate() {
            add(PMRegistry.CHAMELEON.get(), LootTable.lootTable().withPool(LootPool.lootPool()
                    .setRolls(ConstantValue.exactly(1))
                    .add(LootItem.lootTableItem(PMRegistry.CAMOUFLAGE_DYE.get())
                            .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2.0F))))));
            add(PMRegistry.DODO.get(), LootTable.lootTable().withPool(LootPool.lootPool()
                    .setRolls(ConstantValue.exactly(1))
                    .add(LootItem.lootTableItem(PMRegistry.RAW_DODO.get()))));
            add(PMRegistry.FESTIVE_CREEPER.get(), simpleDrop(Items.GUNPOWDER, 0, 2));
            add(PMRegistry.ROCKET_CREEPER.get(), simpleDrop(Items.GUNPOWDER, 1, 2));
            add(PMRegistry.SUPPORT_CREEPER.get(), simpleDrop(Items.GUNPOWDER, 0, 2));
            add(PMRegistry.BLAZING_JUGGERNAUT.get(), simpleDrop(Items.BLAZE_ROD, 1, 2));
            add(PMRegistry.FLAME_SPEWER.get(), simpleDrop(Items.FIRE_CHARGE, 1, 2));
            add(PMRegistry.LILY_LURKER.get(), simpleDrop(Items.LILY_PAD, 1, 2));
            add(PMRegistry.MOTHER_SPIDER.get(), LootTable.lootTable().withPool(LootPool.lootPool()
                    .setRolls(ConstantValue.exactly(1))
                    .add(LootItem.lootTableItem(PMRegistry.SPIDER_EGG.get()))));
            add(PMRegistry.MIMIC.get(), LootTable.lootTable().withPool(LootPool.lootPool()
                    .setRolls(ConstantValue.exactly(1))
                    .add(LootItem.lootTableItem(Items.CHEST))
                    .add(LootItem.lootTableItem(PMRegistry.MIMIC_ORB.get()).setWeight(1))));
            add(PMRegistry.GOBLIN.get(), LootTable.lootTable().withPool(LootPool.lootPool()
                    .setRolls(ConstantValue.exactly(1))
                    .add(LootItem.lootTableItem(Items.GOLD_NUGGET).apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 3))))
                    .add(LootItem.lootTableItem(PMRegistry.GOBLIN_MACE.get()).setWeight(1))));
            add(PMRegistry.HARPY.get(), simpleDrop(Items.FEATHER, 2, 4));
            add(PMRegistry.VOID_EYE.get(), simpleDrop(Items.ENDER_PEARL, 1, 2));
            add(PMRegistry.TROLLAGER.get(), simpleDrop(Items.COBBLESTONE, 2, 5));
            add(PMRegistry.SKELETON_WARRIOR.get(), simpleDrop(Items.BONE, 1, 2));
            add(PMRegistry.TREASURE_SLIME.get(), simpleDrop(Items.SLIME_BALL, 1, 2));
            add(PMRegistry.BRAIN_SLIME.get(), simpleDrop(Items.SLIME_BALL, 1, 1));
            add(PMRegistry.BABY_SPIDER.get(), simpleDrop(Items.STRING, 0, 1));
            add(PMRegistry.HAUNTED_TOOL.get(), LootTable.lootTable());
            add(PMRegistry.BEWITCHED_TOME.get(), simpleDrop(Items.BOOK, 1, 1));
            add(PMRegistry.GROVE_SPRITE.get(), simpleDrop(PMRegistry.WONDER_SAP.get(), 1, 1));
            add(PMRegistry.FILCH_LIZARD.get(), simpleDrop(Items.LEATHER, 0, 1));
            add(PMRegistry.LOST_MINER.get(), LootTable.lootTable());
            add(PMRegistry.TRAVELING_MERCHANT.get(), LootTable.lootTable());
            add(PMRegistry.SHEEPMAN.get(), LootTable.lootTable());
        }

        private LootTable.Builder simpleDrop(net.minecraft.world.level.ItemLike item, float min, float max) {
            return LootTable.lootTable().withPool(LootPool.lootPool()
                    .setRolls(ConstantValue.exactly(1))
                    .add(LootItem.lootTableItem(item)
                            .apply(SetItemCountFunction.setCount(UniformGenerator.between(min, max)))));
        }

        @Override
        protected Stream<EntityType<?>> getKnownEntityTypes() {
            return Stream.of(
                    PMRegistry.CHAMELEON.get(), PMRegistry.TREASURE_SLIME.get(), PMRegistry.HAUNTED_TOOL.get(),
                    PMRegistry.GROVE_SPRITE.get(), PMRegistry.BEWITCHED_TOME.get(), PMRegistry.FILCH_LIZARD.get(),
                    PMRegistry.BRAIN_SLIME.get(), PMRegistry.ROCKET_CREEPER.get(), PMRegistry.FESTIVE_CREEPER.get(),
                    PMRegistry.SUPPORT_CREEPER.get(), PMRegistry.SKELETON_WARRIOR.get(), PMRegistry.BLAZING_JUGGERNAUT.get(),
                    PMRegistry.LILY_LURKER.get(), PMRegistry.MOTHER_SPIDER.get(), PMRegistry.BABY_SPIDER.get(),
                    PMRegistry.TROLLAGER.get(), PMRegistry.LOST_MINER.get(), PMRegistry.TRAVELING_MERCHANT.get(),
                    PMRegistry.DODO.get(), PMRegistry.MIMIC.get(), PMRegistry.SHEEPMAN.get(),
                    PMRegistry.GOBLIN.get(), PMRegistry.HARPY.get(), PMRegistry.FLAME_SPEWER.get(), PMRegistry.VOID_EYE.get());
        }
    }

    private record PMGiftAndChestLoot(HolderLookup.Provider registries) implements LootTableSubProvider {
        @Override
        public void generate(BiConsumer<ResourceKey<LootTable>, LootTable.Builder> out) {
            out.accept(ResourceKey.create(Registries.LOOT_TABLE, TreasureSlimeEntity.SPAWN_LOOT),
                    LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1))
                            .add(LootItem.lootTableItem(Items.IRON_INGOT).setWeight(8))
                            .add(LootItem.lootTableItem(Items.GOLD_INGOT).setWeight(6))
                            .add(LootItem.lootTableItem(Items.REDSTONE).setWeight(6))
                            .add(LootItem.lootTableItem(Items.LAPIS_LAZULI).setWeight(5))
                            .add(LootItem.lootTableItem(Items.EMERALD).setWeight(3))
                            .add(LootItem.lootTableItem(Items.DIAMOND).setWeight(1))
                            .add(LootItem.lootTableItem(Items.AMETHYST_SHARD).setWeight(4))));

            out.accept(ResourceKey.create(Registries.LOOT_TABLE, HauntedToolEntity.SPAWN_LOOT),
                    LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1))
                            .add(LootItem.lootTableItem(Items.WOODEN_SWORD).setWeight(6))
                            .add(LootItem.lootTableItem(Items.STONE_AXE).setWeight(5))
                            .add(LootItem.lootTableItem(Items.IRON_PICKAXE).setWeight(4))
                            .add(LootItem.lootTableItem(Items.IRON_SWORD).setWeight(4))
                            .add(LootItem.lootTableItem(Items.GOLDEN_AXE).setWeight(2))
                            .add(LootItem.lootTableItem(Items.DIAMOND_PICKAXE).setWeight(1))));

            out.accept(ResourceKey.create(Registries.LOOT_TABLE, FilchLizardEntity.SPAWN_LOOT),
                    LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1))
                            .add(LootItem.lootTableItem(Items.GOLD_NUGGET).setWeight(8))
                            .add(LootItem.lootTableItem(Items.IRON_INGOT).setWeight(6))
                            .add(LootItem.lootTableItem(Items.GOLD_INGOT).setWeight(3))
                            .add(LootItem.lootTableItem(Items.EMERALD).setWeight(2))
                            .add(LootItem.lootTableItem(Items.DIAMOND).setWeight(1))));

            out.accept(PMEvents.MIMIC_TREASURE_LOOT,
                    LootTable.lootTable().withPool(LootPool.lootPool().setRolls(UniformGenerator.between(2, 4))
                            .add(LootItem.lootTableItem(Items.IRON_INGOT).apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 4))).setWeight(8))
                            .add(LootItem.lootTableItem(Items.GOLD_INGOT).apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 3))).setWeight(5))
                            .add(LootItem.lootTableItem(Items.EMERALD).apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 2))).setWeight(3))
                            .add(LootItem.lootTableItem(Items.DIAMOND).setWeight(1))
                            .add(LootItem.lootTableItem(Items.GOLDEN_APPLE).setWeight(2))));

            out.accept(PMEvents.MIMIC_TRAP_LOOT,
                    LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(2))
                            .add(LootItem.lootTableItem(Items.BONE).apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 3))))
                            .add(LootItem.lootTableItem(Items.ROTTEN_FLESH).apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 3))))
                            .add(LootItem.lootTableItem(Items.GUNPOWDER).apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 2))))));
        }
    }
}
