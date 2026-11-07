package io.github.dirtyredz.evileyeclient.integration.emi;

import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.VanillaEmiRecipeCategories;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeHolder;

/** Resolves the real recipe an EMI crafting recipe stands for (EMI's own and JEI-bridged alike). */
final class RecipeFillRecipes {
    private RecipeFillRecipes() {
    }

    /** The backing recipe id of a crafting-category recipe, or null (synthetic, generated or another category). */
    static ResourceLocation backingId(EmiRecipe recipe) {
        if (recipe == null) return null;
        RecipeHolder<?> holder;
        try {
            holder = recipe.getBackingRecipe();
        } catch (RuntimeException ex) {
            return null;
        }
        return RecipeFillRouting.authority(recipe.getCategory() == VanillaEmiRecipeCategories.CRAFTING, holder == null ? null : holder.id());
    }
}
