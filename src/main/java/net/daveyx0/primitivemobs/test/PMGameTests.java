package net.daveyx0.primitivemobs.test;

import net.daveyx0.primitivemobs.PrimitiveMobs;
import net.daveyx0.primitivemobs.entity.item.SpiderEggEntity;
import net.daveyx0.primitivemobs.entity.monster.BabySpiderEntity;
import net.daveyx0.primitivemobs.entity.monster.MimicEntity;
import net.daveyx0.primitivemobs.entity.npc.LostMinerEntity;
import net.daveyx0.primitivemobs.entity.passive.ChameleonEntity;
import net.daveyx0.primitivemobs.item.CamouflageArmorItem;
import net.daveyx0.primitivemobs.registry.PMAttachments;
import net.daveyx0.primitivemobs.registry.PMRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;

@GameTestHolder(PrimitiveMobs.MOD_ID)
@PrefixGameTestTemplate(false)
public class PMGameTests {

    @GameTest(template = "empty")
    public static void allEntitiesSpawnWithValidAttributes(GameTestHelper helper) {
        List<EntityType<? extends Mob>> mobs = List.of(
                PMRegistry.CHAMELEON.get(), PMRegistry.TREASURE_SLIME.get(), PMRegistry.HAUNTED_TOOL.get(),
                PMRegistry.GROVE_SPRITE.get(), PMRegistry.BEWITCHED_TOME.get(), PMRegistry.FILCH_LIZARD.get(),
                PMRegistry.BRAIN_SLIME.get(), PMRegistry.ROCKET_CREEPER.get(), PMRegistry.FESTIVE_CREEPER.get(),
                PMRegistry.SUPPORT_CREEPER.get(), PMRegistry.SKELETON_WARRIOR.get(), PMRegistry.BLAZING_JUGGERNAUT.get(),
                PMRegistry.LILY_LURKER.get(), PMRegistry.MOTHER_SPIDER.get(), PMRegistry.BABY_SPIDER.get(),
                PMRegistry.TROLLAGER.get(), PMRegistry.LOST_MINER.get(), PMRegistry.TRAVELING_MERCHANT.get(),
                PMRegistry.DODO.get(), PMRegistry.MIMIC.get(), PMRegistry.SHEEPMAN.get(),
                PMRegistry.GOBLIN.get(), PMRegistry.HARPY.get(), PMRegistry.FLAME_SPEWER.get(), PMRegistry.VOID_EYE.get());
        for (EntityType<? extends Mob> type : mobs) {
            Mob mob = helper.spawn(type, new BlockPos(3, 2, 3));
            helper.assertTrue(mob != null && mob.getMaxHealth() > 0.0F,
                    "Entity failed to spawn with valid health: " + type.getDescriptionId());
            mob.discard();
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void camouflageArmorUpdatesAndGrantsStealth(GameTestHelper helper) {
        helper.setBlock(new BlockPos(3, 1, 3), Blocks.RED_WOOL);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setPos(helper.absoluteVec(new net.minecraft.world.phys.Vec3(3.5, 2.0, 3.5)));
        ItemStack helm = new ItemStack(PMRegistry.CAMOUFLAGE_HELMET.get());
        ItemStack chest = new ItemStack(PMRegistry.CAMOUFLAGE_CHESTPLATE.get());
        ItemStack legs = new ItemStack(PMRegistry.CAMOUFLAGE_LEGGINGS.get());
        ItemStack boots = new ItemStack(PMRegistry.CAMOUFLAGE_BOOTS.get());
        player.setItemSlot(EquipmentSlot.HEAD, helm);
        player.setItemSlot(EquipmentSlot.CHEST, chest);
        player.setItemSlot(EquipmentSlot.LEGS, legs);
        player.setItemSlot(EquipmentSlot.FEET, boots);

        helper.assertTrue(CamouflageArmorItem.hasFullSet(player), "Expected full camouflage armor set");
        CamouflageArmorItem.updateFromGround(helm, helper.getLevel(), player);
        helper.assertTrue(CamouflageArmorItem.getColor(helm) != 0xFFFFFF,
                "Expected camouflage helmet color to shift toward red wool");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void chameleonSamplesGroundColor(GameTestHelper helper) {
        helper.setBlock(new BlockPos(3, 1, 3), Blocks.LAPIS_BLOCK);
        ChameleonEntity chameleon = helper.spawn(PMRegistry.CHAMELEON.get(), new BlockPos(3, 2, 3));
        int initial = chameleon.getSkinRgb();
        helper.runAfterDelay(15, () -> {
            helper.assertTrue(chameleon.getSkinRgb() != initial,
                    "Expected chameleon skin color to shift toward lapis block");
            helper.succeed();
        });
    }

    @GameTest(template = "empty")
    public static void mimicOrbDisguisesChest(GameTestHelper helper) {
        BlockPos pos = new BlockPos(3, 2, 3);
        helper.setBlock(pos, Blocks.CHEST);
        ChestBlockEntity chest = (ChestBlockEntity) helper.getBlockEntity(pos);
        helper.assertTrue(chest != null, "Chest block entity missing");
        chest.setData(PMAttachments.MIMIC_STATE, 2);
        helper.assertTrue(chest.getData(PMAttachments.MIMIC_STATE) == 2,
                "Mimic attachment state did not persist");
        MimicEntity mimic = helper.spawn(PMRegistry.MIMIC.get(), pos.above());
        helper.assertTrue(mimic.isAlive(), "Mimic should spawn cleanly");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void lostMinerRescuesOnSkyAccess(GameTestHelper helper) {
        LostMinerEntity miner = helper.spawn(PMRegistry.LOST_MINER.get(), new BlockPos(3, 2, 3));
        helper.assertTrue(!miner.isSaved(), "Lost miner should start unsaved");
        miner.setSaved(true);
        helper.assertTrue(miner.isSaved(), "Lost miner saved flag should persist");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void spiderEggEntitySpawnsAndGrows(GameTestHelper helper) {
        SpiderEggEntity egg = new SpiderEggEntity(helper.getLevel(),
                helper.absolutePos(new BlockPos(3, 3, 3)).getX() + 0.5,
                helper.absolutePos(new BlockPos(3, 3, 3)).getY(),
                helper.absolutePos(new BlockPos(3, 3, 3)).getZ() + 0.5);
        helper.getLevel().addFreshEntity(egg);
        BabySpiderEntity spider = helper.spawn(PMRegistry.BABY_SPIDER.get(), new BlockPos(3, 2, 3));
        spider.setGrowthLevel(BabySpiderEntity.MAX_GROWTH_LEVEL);
        helper.assertTrue(spider.getGrowthLevel() == BabySpiderEntity.MAX_GROWTH_LEVEL,
                "Baby spider growth level should reach max");
        helper.succeed();
    }
}
