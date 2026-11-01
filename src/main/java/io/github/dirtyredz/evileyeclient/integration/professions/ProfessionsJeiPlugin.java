package io.github.dirtyredz.evileyeclient.integration.professions;

import io.github.dirtyredz.evileyeclient.EvilEyeClient;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Adds a "Professions" JEI category (also shown inside EMI through its JEI bridge). Discovered by JEI's annotation
 * scan only when JEI is installed; nothing else references this class.
 */
@JeiPlugin
public final class ProfessionsJeiPlugin implements IModPlugin {
    public static final RecipeType<ProfessionRecipe> TYPE =
            RecipeType.create(EvilEyeClient.MOD_ID, "professions", ProfessionRecipe.class);

    @Override
    public ResourceLocation getPluginUid() {
        return EvilEyeClient.id("professions");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new ProfessionCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(new ItemStack(Items.EMERALD), TYPE);
        registration.addRecipeCatalyst(new ItemStack(Items.VILLAGER_SPAWN_EGG), TYPE);
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(TYPE, ProfessionRecipes.build());
    }
}
