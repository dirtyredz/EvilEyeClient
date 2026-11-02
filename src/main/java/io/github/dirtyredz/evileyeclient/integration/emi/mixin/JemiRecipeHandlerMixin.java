package io.github.dirtyredz.evileyeclient.integration.emi.mixin;

import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.Bounds;
import dev.emi.emi.api.widget.SlotWidget;
import dev.emi.emi.jemi.JemiUtil;
import dev.emi.emi.jemi.impl.JemiRecipeLayoutBuilder;
import dev.emi.emi.jemi.impl.JemiRecipeSlotBuilder;
import java.util.List;
import java.util.Optional;
import mezz.jei.api.gui.builder.IIngredientAcceptor;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.recipe.RecipeIngredientRole;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * EMI 1.1.24's JEI bridge builds the slot view that JEI's recipe-transfer handlers paint their
 * missing-ingredient highlights on. {@code JemiRecipeHandler.addIngredients} finds each slot's position by
 * comparing the recipe's ingredient with each widget's ingredient using {@code ==}, but the two come from
 * separate builds of the category's layout, so the match never succeeds and every slot is placed at 0,0. Any
 * highlight (for example Ender IO's alloy smelter, whose inputs go through JEI's basic transfer handler) is
 * then drawn in the recipe's top-left corner, stacked on top of each other, instead of on the missing slots.
 * This replaces the lookup with an equality match that gives each widget to one ingredient only.
 */
@Mixin(targets = "dev.emi.emi.jemi.JemiRecipeHandler", remap = false)
public abstract class JemiRecipeHandlerMixin {
    @SuppressWarnings({"rawtypes", "unchecked"})
    @Inject(method = "addIngredients", at = @At("HEAD"), cancellable = true)
    private static void evileye$matchSlotsByEquality(JemiRecipeLayoutBuilder builder, List<SlotWidget> widgets,
            List<? extends EmiIngredient> stacks, RecipeIngredientRole role, CallbackInfo ci) {
        for (EmiIngredient ingredient : stacks) {
            int x = 0;
            int y = 0;
            SlotWidget match = findUnclaimed(builder, widgets, ingredient);
            if (match != null) {
                Bounds bounds = match.getBounds();
                x = bounds.x();
                y = bounds.y();
            }
            IIngredientAcceptor acceptor = builder.addSlot(role, x, y);
            for (EmiStack stack : ingredient.getEmiStacks()) {
                Optional<ITypedIngredient<?>> typed = JemiUtil.getTyped(stack);
                if (typed.isPresent()) {
                    acceptor.addIngredient(typed.get().getType(), typed.get().getIngredient());
                }
            }
        }
        ci.cancel();
    }

    /** The first widget showing an equal ingredient whose position no earlier slot of this view already took. */
    private static SlotWidget findUnclaimed(JemiRecipeLayoutBuilder builder, List<SlotWidget> widgets, EmiIngredient ingredient) {
        SlotWidget fallback = null;
        for (SlotWidget widget : widgets) {
            EmiIngredient shown = widget.getStack();
            if (shown != ingredient && !shown.equals(ingredient)) {
                continue;
            }
            if (fallback == null) {
                fallback = widget;
            }
            if (!claimed(builder, widget.getBounds())) {
                return widget;
            }
        }
        return fallback;
    }

    private static boolean claimed(JemiRecipeLayoutBuilder builder, Bounds bounds) {
        for (JemiRecipeSlotBuilder slot : builder.slots) {
            if (slot.x == bounds.x() && slot.y == bounds.y()) {
                return true;
            }
        }
        return false;
    }
}
