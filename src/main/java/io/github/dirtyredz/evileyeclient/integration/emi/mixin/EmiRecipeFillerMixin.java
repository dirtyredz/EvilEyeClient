package io.github.dirtyredz.evileyeclient.integration.emi.mixin;

import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.handler.EmiRecipeHandler;
import io.github.dirtyredz.evileyeclient.integration.emi.CarriedRecipeFillHandler;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * EMI 1.1.24 picks a fill handler in {@code EmiRecipeFiller.getFirstValidHandler}: the first registered handler for the
 * menu type that supports the recipe (EMI's own crafting handlers register first), then the JEI bridge's. Every fill
 * path (the "+" button, its tooltip and highlight, the craft keybinds) asks it. At its return this hands the choice to
 * {@link CarriedRecipeFillHandler#select}, which takes over only recipes Evil Eye Tweaks owns on the open menu and keeps
 * the selected handler as its delegate.
 */
@Mixin(targets = "dev.emi.emi.registry.EmiRecipeFiller", remap = false)
public abstract class EmiRecipeFillerMixin {
    @SuppressWarnings({"rawtypes", "unchecked"})
    @Inject(method = "getFirstValidHandler", at = @At("RETURN"), cancellable = true)
    private static void evileye$carriedRecipeFill(EmiRecipe recipe, AbstractContainerScreen screen, CallbackInfoReturnable<EmiRecipeHandler> cir) {
        EmiRecipeHandler selected = cir.getReturnValue();
        EmiRecipeHandler chosen = CarriedRecipeFillHandler.select(recipe, screen, selected);
        if (chosen != selected) cir.setReturnValue(chosen);
    }
}
