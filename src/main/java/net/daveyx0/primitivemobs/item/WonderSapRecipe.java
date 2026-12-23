package net.daveyx0.primitivemobs.item;

import net.daveyx0.primitivemobs.registry.PMRegistry;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

/**
 * Converts a Grove Sprite Wonder Sap item into 4 logs of its stored wood type.
 */
public class WonderSapRecipe extends CustomRecipe {
    public WonderSapRecipe(CraftingBookCategory category) {
        super(category);
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        ItemStack sap = ItemStack.EMPTY;
        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.isEmpty()) {
                continue;
            }
            if (!(stack.getItem() instanceof WonderSapItem) || !sap.isEmpty()) {
                return false;
            }
            sap = stack;
        }
        return !sap.isEmpty() && !WonderSapItem.getLogStack(sap, 4).isEmpty();
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.getItem() instanceof WonderSapItem) {
                return WonderSapItem.getLogStack(stack, 4);
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 1;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return PMRegistry.WONDER_SAP_SERIALIZER.get();
    }
}
