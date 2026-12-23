package net.daveyx0.primitivemobs.item;

import net.daveyx0.primitivemobs.registry.PMDataComponents;
import net.daveyx0.primitivemobs.util.ColorUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.List;

public class WonderSapItem extends Item {
    public WonderSapItem(Properties properties) {
        super(properties.component(DataComponents.DYED_COLOR, new DyedItemColor(ColorUtil.DEFAULT_WHITE, false)));
    }

    public static void setLogBlock(ItemStack stack, Block logBlock, int rgb) {
        stack.set(PMDataComponents.LOG_BLOCK.get(), BuiltInRegistries.BLOCK.getKey(logBlock));
        stack.set(DataComponents.DYED_COLOR, new DyedItemColor(rgb & 0xFFFFFF, false));
    }

    public static ItemStack getLogStack(ItemStack sap, int count) {
        ResourceLocation logId = sap.get(PMDataComponents.LOG_BLOCK.get());
        if (logId != null) {
            Block block = BuiltInRegistries.BLOCK.getOptional(logId).orElse(Blocks.AIR);
            if (block != Blocks.AIR) {
                return new ItemStack(block, count);
            }
        }
        return ItemStack.EMPTY;
    }

    public static int getColor(ItemStack stack) {
        DyedItemColor dyed = stack.get(DataComponents.DYED_COLOR);
        return dyed != null ? dyed.rgb() : ColorUtil.DEFAULT_WHITE;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        ResourceLocation logId = stack.get(PMDataComponents.LOG_BLOCK.get());
        if (logId != null) {
            Block block = BuiltInRegistries.BLOCK.getOptional(logId).orElse(Blocks.AIR);
            if (block != Blocks.AIR) {
                tooltip.add(Component.translatable("tooltip.primitivemobs.wonder_sap.type", block.getName())
                        .withStyle(ChatFormatting.GREEN));
                return;
            }
        }
        tooltip.add(Component.translatable("tooltip.primitivemobs.wonder_sap.unknown")
                .withStyle(ChatFormatting.GRAY));
    }
}
