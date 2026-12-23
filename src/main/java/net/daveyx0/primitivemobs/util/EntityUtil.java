package net.daveyx0.primitivemobs.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Standalone replacement for Daveyx0/MultiMob's EntityUtil helpers.
 */
public final class EntityUtil {
    private EntityUtil() {}

    public static ItemStack rollSingleLootItem(Entity entity, ResourceLocation tableId, ItemStack fallback) {
        if (!(entity.level() instanceof ServerLevel serverLevel)) {
            return fallback;
        }
        ResourceKey<LootTable> key = ResourceKey.create(Registries.LOOT_TABLE, tableId);
        LootTable table = serverLevel.getServer().reloadableRegistries().getLootTable(key);
        LootParams params = new LootParams.Builder(serverLevel)
                .withParameter(LootContextParams.ORIGIN, entity.position())
                .withParameter(LootContextParams.THIS_ENTITY, entity)
                .create(LootContextParamSets.GIFT);
        List<ItemStack> items = table.getRandomItems(params);
        for (ItemStack stack : items) {
            if (!stack.isEmpty()) {
                return stack;
            }
        }
        return fallback;
    }

    public static float distanceToWaterSurface(LivingEntity entity) {
        Level level = entity.level();
        BlockPos start = entity.blockPosition();
        if (!level.getFluidState(start).is(FluidTags.WATER)) {
            return -1.0F;
        }
        for (int dy = 1; dy < 64; dy++) {
            BlockPos check = start.above(dy);
            if (!level.getFluidState(check).is(FluidTags.WATER)) {
                return dy;
            }
        }
        return -1.0F;
    }

    @Nullable
    public static TreeMatch searchNearbyTree(Entity entity, int radius) {
        Level level = entity.level();
        AABB box = entity.getBoundingBox().inflate(radius);
        BlockPos min = BlockPos.containing(box.minX, box.minY, box.minZ);
        BlockPos max = BlockPos.containing(box.maxX, box.maxY, box.maxZ);

        for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
            BlockState state = level.getBlockState(pos);
            if (state.is(BlockTags.LOGS)) {
                for (int dy = 1; dy <= 24; dy++) {
                    BlockPos leafPos = pos.above(dy);
                    BlockState leafState = level.getBlockState(leafPos);
                    if (leafState.is(BlockTags.LEAVES)) {
                        return new TreeMatch(state, leafState, leafPos.immutable());
                    }
                }
            }
        }
        return null;
    }

    public record TreeMatch(BlockState logState, BlockState leafState, BlockPos leafPos) {}
}
