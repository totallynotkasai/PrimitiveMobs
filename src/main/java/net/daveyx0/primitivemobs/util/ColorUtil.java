package net.daveyx0.primitivemobs.util;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;

public final class ColorUtil {
    public static final int DEFAULT_WHITE = 0xFFFFFF;

    private ColorUtil() {}

    public static int packRgb(int r, int g, int b) {
        return (Mth.clamp(r, 0, 255) << 16) | (Mth.clamp(g, 0, 255) << 8) | Mth.clamp(b, 0, 255);
    }

    public static int red(int rgb) {
        return (rgb >> 16) & 0xFF;
    }

    public static int green(int rgb) {
        return (rgb >> 8) & 0xFF;
    }

    public static int blue(int rgb) {
        return rgb & 0xFF;
    }

    public static int stepToward(int currentRgb, int targetRgb, int stepPerChannel) {
        int r = moveToward(red(currentRgb), red(targetRgb), stepPerChannel);
        int g = moveToward(green(currentRgb), green(targetRgb), stepPerChannel);
        int b = moveToward(blue(currentRgb), blue(targetRgb), stepPerChannel);
        return packRgb(r, g, b);
    }

    public static int lerp(int fromRgb, int toRgb, float t) {
        float clamped = Mth.clamp(t, 0.0F, 1.0F);
        int r = Mth.floor(Mth.lerp(clamped, red(fromRgb), red(toRgb)));
        int g = Mth.floor(Mth.lerp(clamped, green(fromRgb), green(toRgb)));
        int b = Mth.floor(Mth.lerp(clamped, blue(fromRgb), blue(toRgb)));
        return packRgb(r, g, b);
    }

    private static int moveToward(int current, int target, int step) {
        if (current < target) {
            return Math.min(current + step, target);
        } else if (current > target) {
            return Math.max(current - step, target);
        }
        return current;
    }

    public static BlockPos findBlockPosBelow(Entity entity) {
        BlockPos pos = BlockPos.containing(entity.getX(), entity.getBoundingBox().minY - 0.05D, entity.getZ());
        Level level = entity.level();
        if (level.getBlockState(pos).isAir()) {
            pos = pos.below();
        }
        return pos;
    }

    /**
     * Server-safe baseline color sampling using the block's MapColor.
     * Clients may optionally refine biome-tinted grass/leaves via ClientColorSampler.
     */
    public static int sampleMapColor(Level level, BlockPos pos, BlockState state) {
        if (state.isAir()) {
            return DEFAULT_WHITE;
        }
        MapColor mapColor = state.getMapColor(level, pos);
        if (mapColor == null || mapColor == MapColor.NONE || mapColor.col == 0) {
            return DEFAULT_WHITE;
        }
        return mapColor.col & 0xFFFFFF;
    }
}
