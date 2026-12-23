package net.daveyx0.primitivemobs.data;

import net.daveyx0.primitivemobs.PrimitiveMobs;
import net.daveyx0.primitivemobs.item.CamouflageToggleRecipe;
import net.daveyx0.primitivemobs.item.WonderSapRecipe;
import net.daveyx0.primitivemobs.registry.PMRegistry;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.data.recipes.SpecialRecipeBuilder;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.concurrent.CompletableFuture;

public class PMRecipeProvider extends RecipeProvider {
    public PMRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void buildRecipes(RecipeOutput out) {
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PMRegistry.CAMOUFLAGE_HELMET.get())
                .pattern("DDD")
                .pattern("D D")
                .define('D', PMRegistry.CAMOUFLAGE_DYE.get())
                .unlockedBy("has_dye", has(PMRegistry.CAMOUFLAGE_DYE.get()))
                .save(out);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PMRegistry.CAMOUFLAGE_CHESTPLATE.get())
                .pattern("D D")
                .pattern("DDD")
                .pattern("DDD")
                .define('D', PMRegistry.CAMOUFLAGE_DYE.get())
                .unlockedBy("has_dye", has(PMRegistry.CAMOUFLAGE_DYE.get()))
                .save(out);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PMRegistry.CAMOUFLAGE_LEGGINGS.get())
                .pattern("DDD")
                .pattern("D D")
                .pattern("D D")
                .define('D', PMRegistry.CAMOUFLAGE_DYE.get())
                .unlockedBy("has_dye", has(PMRegistry.CAMOUFLAGE_DYE.get()))
                .save(out);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PMRegistry.CAMOUFLAGE_BOOTS.get())
                .pattern("D D")
                .pattern("D D")
                .define('D', PMRegistry.CAMOUFLAGE_DYE.get())
                .unlockedBy("has_dye", has(PMRegistry.CAMOUFLAGE_DYE.get()))
                .save(out);

        SimpleCookingRecipeBuilder.smelting(Ingredient.of(PMRegistry.RAW_DODO.get()),
                        RecipeCategory.FOOD, PMRegistry.COOKED_DODO.get(), 0.45F, 200)
                .unlockedBy("has_dodo", has(PMRegistry.RAW_DODO.get()))
                .save(out);

        SpecialRecipeBuilder.special(CamouflageToggleRecipe::new).save(out, PrimitiveMobs.rl("camouflage_toggle"));
        SpecialRecipeBuilder.special(WonderSapRecipe::new).save(out, PrimitiveMobs.rl("wonder_sap_convert"));
    }
}
