package net.daveyx0.primitivemobs.event;

import net.daveyx0.primitivemobs.PrimitiveMobs;
import net.daveyx0.primitivemobs.entity.monster.GoblinEntity;
import net.daveyx0.primitivemobs.entity.monster.HauntedToolEntity;
import net.daveyx0.primitivemobs.entity.monster.MimicEntity;
import net.daveyx0.primitivemobs.entity.monster.SkeletonWarriorEntity;
import net.daveyx0.primitivemobs.entity.npc.SheepmanEntity;
import net.daveyx0.primitivemobs.item.CamouflageArmorItem;
import net.daveyx0.primitivemobs.registry.PMAttachments;
import net.daveyx0.primitivemobs.registry.PMRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.monster.AbstractIllager;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootTable;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

@EventBusSubscriber(modid = PrimitiveMobs.MOD_ID)
public final class PMEvents {
    public static final ResourceKey<LootTable> MIMIC_TREASURE_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE, PrimitiveMobs.rl("chests/mimic_treasure"));
    public static final ResourceKey<LootTable> MIMIC_TRAP_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE, PrimitiveMobs.rl("chests/mimic_trap"));

    private PMEvents() {}

    @SubscribeEvent
    public static void onRightClickChest(PlayerInteractEvent.RightClickBlock event) {
        Level level = event.getLevel();
        if (level.isClientSide) {
            return;
        }
        BlockPos pos = event.getPos();
        BlockEntity be = level.getBlockEntity(pos);
        if (!(be instanceof ChestBlockEntity chest)) {
            return;
        }
        Player player = event.getEntity();
        ItemStack held = event.getItemStack();
        int mimicState = chest.getData(PMAttachments.MIMIC_STATE);

        if (mimicState != 0) {
            BlockState chestState = level.getBlockState(pos);
            int roll = level.random.nextInt(3);
            if (roll == 0 || mimicState == 2) {
                MimicEntity mimic = PMRegistry.MIMIC.get().create(level);
                if (mimic != null) {
                    mimic.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 180.0F, 0.0F);
                    mimic.setChestState(chestState);
                    if (mimicState != 2 && level.random.nextInt(10) == 0) {
                        mimic.setToExplode();
                    }
                    level.addFreshEntity(mimic);
                    level.removeBlock(pos, false);
                    spawnCloud(level, pos);
                    event.setCanceled(true);
                    event.setCancellationResult(InteractionResult.SUCCESS);
                }
            } else if (roll == 1 && level instanceof ServerLevel serverLevel) {
                spawnMimicTrap(serverLevel, pos);
                chest.setLootTable(MIMIC_TRAP_LOOT, level.random.nextLong());
                chest.setData(PMAttachments.MIMIC_STATE, 0);
                spawnCloud(level, pos);
                event.setCanceled(true);
                event.setCancellationResult(InteractionResult.SUCCESS);
            } else {
                chest.setLootTable(MIMIC_TREASURE_LOOT, level.random.nextLong());
                chest.setData(PMAttachments.MIMIC_STATE, 0);
            }
        } else if (held.is(PMRegistry.MIMIC_ORB.get()) && chest.isEmpty()) {
            chest.setData(PMAttachments.MIMIC_STATE, 2);
            held.consume(1, player);
            spawnCloud(level, pos);
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
        }
    }

    private static void spawnMimicTrap(ServerLevel level, BlockPos pos) {
        int option = level.random.nextInt(3);
        if (option == 0) {
            SkeletonWarriorEntity skeleton = PMRegistry.SKELETON_WARRIOR.get().create(level);
            if (skeleton != null) {
                skeleton.moveTo(pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D, 180.0F, 0.0F);
                skeleton.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.TRIGGERED, null);
                level.addFreshEntity(skeleton);
            }
        } else if (option == 1) {
            for (int i = 0; i < 3; i++) {
                Bat bat = EntityType.BAT.create(level);
                if (bat != null) {
                    bat.moveTo(pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D, 180.0F, 0.0F);
                    level.addFreshEntity(bat);
                }
            }
        } else {
            HauntedToolEntity tool = PMRegistry.HAUNTED_TOOL.get().create(level);
            if (tool != null) {
                tool.moveTo(pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D, 180.0F, 0.0F);
                tool.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.TRIGGERED, null);
                level.addFreshEntity(tool);
            }
        }
    }

    private static void spawnCloud(Level level, BlockPos pos) {
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.CLOUD,
                    pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D,
                    10, 0.25D, 0.25D, 0.25D, 0.02D);
        }
    }

    @SubscribeEvent
    public static void onLivingVisibility(LivingEvent.LivingVisibilityEvent event) {
        if (event.getEntity() instanceof Player player && CamouflageArmorItem.hasFullSet(player)) {
            event.modifyVisibility(0.35D);
        }
    }

    @SubscribeEvent
    public static void onChangeTarget(LivingChangeTargetEvent event) {
        LivingEntity entity = event.getEntity();
        LivingEntity newTarget = event.getNewAboutToBeSetTarget();
        if (newTarget == null) {
            return;
        }
        if (newTarget instanceof SheepmanEntity
                && (entity instanceof Zombie || entity instanceof AbstractIllager || entity instanceof GoblinEntity)) {
            event.setCanceled(true);
            return;
        }
        if (newTarget instanceof Player player
                && CamouflageArmorItem.hasFullSet(player)
                && entity.getLastHurtByMob() != player
                && entity.distanceToSqr(player) > 36.0D) {
            event.setCanceled(true);
        }
    }
}
