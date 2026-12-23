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
 * Toggles Camouflage Armor between dynamic block-sampling mode and locked dye mode.
 */
public class CamouflageToggleRecipe extends CustomRecipe {
    public CamouflageToggleRecipe(CraftingBookCategory category) {
        super(category);
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        int found = 0;
        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.isEmpty()) {
                continue;
            }
            if (!(stack.getItem() instanceof CamouflageArmorItem) || found > 0) {
                return false;
            }
            found++;
        }
        return found == 1;
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.getItem() instanceof CamouflageArmorItem) {
                ItemStack result = stack.copyWithCount(1);
                CamouflageArmorItem.setCamouflageEnabled(result, !CamouflageArmorItem.isCamouflageEnabled(stack));
                return result;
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
        return PMRegistry.CAMOUFLAGE_TOGGLE_SERIALIZER.get();
    }
}
