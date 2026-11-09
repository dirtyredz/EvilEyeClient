package io.github.dirtyredz.evileyeclient.integration.emi;

import dev.emi.emi.api.recipe.EmiPlayerInventory;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.handler.EmiCraftContext;
import dev.emi.emi.api.recipe.handler.EmiRecipeHandler;
import dev.emi.emi.api.recipe.handler.StandardRecipeHandler;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.Widget;
import io.github.dirtyredz.evileyeclient.integration.tweaks.RecipeFillTweaksBridge;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * EMI's fill for a recipe Evil Eye Tweaks owns on the open crafting menu: ingredients may also come from the carried
 * backpack and Ender Pouch. The "+" (destination {@code NONE}) sends exactly one request to Tweaks, which plans and
 * moves everything on the server. Exactly one protocol runs per click: an emptied preview is handed to the original
 * handler at click time. Crafting straight to the cursor or inventory keeps the original handler. Installed by {@code EmiRecipeFillerMixin} in place of the handler EMI selected (its own or
 * the JEI bridge's), so plugin registration order does not matter. Never extends {@code StandardRecipeHandler}: its
 * {@code craft} would move items itself.
 */
public final class CarriedRecipeFillHandler<T extends AbstractContainerMenu> implements EmiRecipeHandler<T> {
    private final EmiRecipeHandler<T> original;
    private final ResourceLocation recipeId;

    private CarriedRecipeFillHandler(EmiRecipeHandler<T> original, ResourceLocation recipeId) {
        this.original = original;
        this.recipeId = recipeId;
    }

    /** The handler EMI should use for {@code recipe} on {@code screen}: this one when Tweaks owns the fill, else {@code selected}. */
    public static <T extends AbstractContainerMenu> EmiRecipeHandler<T> select(EmiRecipe recipe, AbstractContainerScreen<T> screen,
                                                                                EmiRecipeHandler<T> selected) {
        if (screen == null || selected instanceof CarriedRecipeFillHandler<?>) return selected;
        ResourceLocation id = RecipeFillRecipes.backingId(recipe);
        AbstractContainerMenu menu = screen.getMenu();
        String label = recipe == null ? "null recipe" : String.valueOf(recipe.getId());
        String original = selected == null ? "none" : selected.getClass().getSimpleName();
        if (id == null) {
            RecipeFillDiagnostics.verdict(menu, menu.containerId, label, "kept " + original + " (no backing crafting recipe id)");
            return selected;
        }
        int batches = RecipeFillTweaksBridge.batches(id);
        boolean pending = RecipeFillTweaksBridge.pending();
        if (RecipeFillRouting.delegatedEmpty(batches, pending, selected != null)) {
            RecipeFillDiagnostics.verdict(menu, menu.containerId, id.toString(), "delegated to " + original + " (Tweaks supports it but has 0 batches)");
            return selected;
        }
        if (batches < 0) {
            RecipeFillDiagnostics.verdict(menu, menu.containerId, id.toString(), "kept " + original + " (Tweaks does not own it, preview " + batches + ")");
            return selected;
        }
        RecipeFillDiagnostics.verdict(menu, menu.containerId, id.toString(), "Tweaks fill over " + original + ", " + batches + " batches");
        return new CarriedRecipeFillHandler<>(selected, id);
    }

    @Override
    public EmiPlayerInventory getInventory(AbstractContainerScreen<T> screen) {
        List<EmiStack> stacks = new ArrayList<>();
        if (original != null) {
            stacks.addAll(original.getInventory(screen).inventory.values());
        } else {
            for (Slot slot : screen.getMenu().slots) stacks.add(EmiStack.of(slot.getItem()));
        }
        for (ItemStack carried : RecipeFillTweaksBridge.carried(screen.getMenu())) stacks.add(EmiStack.of(carried));
        return new EmiPlayerInventory(stacks);
    }

    @Override
    public boolean supportsRecipe(EmiRecipe recipe) {
        return true;
    }

    @Override
    public boolean alwaysDisplaySupport(EmiRecipe recipe) {
        return original != null && original.alwaysDisplaySupport(recipe);
    }

    @Override
    public boolean canCraft(EmiRecipe recipe, EmiCraftContext<T> context) {
        if (RecipeFillRouting.delegates(context.getDestination() == EmiCraftContext.Destination.NONE)) {
            return original != null && original.canCraft(recipe, originalContext(context));
        }
        int batches = RecipeFillTweaksBridge.batches(recipeId);
        boolean pending = RecipeFillTweaksBridge.pending();
        if (!RecipeFillRouting.owned(batches, pending, original != null)) {
            return original != null && original.canCraft(recipe, originalContext(context));
        }
        return RecipeFillRouting.canFill(batches, pending);
    }

    @Override
    public boolean craft(EmiRecipe recipe, EmiCraftContext<T> context) {
        if (RecipeFillRouting.delegates(context.getDestination() == EmiCraftContext.Destination.NONE)) {
            return original != null && original.craft(recipe, originalContext(context));
        }
        // Route re-read at click time: a stale positive preview that is now empty goes to the original handler instead.
        // Exactly one protocol per click; a pending or refused send never falls through to another transfer path.
        if (!RecipeFillRouting.owned(RecipeFillTweaksBridge.batches(recipeId), RecipeFillTweaksBridge.pending(), original != null)) {
            return original != null && original.craft(recipe, originalContext(context));
        }
        return RecipeFillTweaksBridge.send(recipeId, Math.max(1, context.getAmount()));
    }

    @Override
    public List<ClientTooltipComponent> getTooltip(EmiRecipe recipe, EmiCraftContext<T> context) {
        String key = null;
        if (RecipeFillTweaksBridge.pending()) {
            key = "pending";
        } else if (RecipeFillTweaksBridge.batches(recipeId) == 0) {
            key = "missing";
        } else if (RecipeFillTweaksBridge.refusal() != null) {
            key = RecipeFillTweaksBridge.refusal();
        }
        if (key == null) return List.of();
        return List.of(ClientTooltipComponent.create(Component.translatable("evileye_client.recipe_fill." + key).getVisualOrderText()));
    }

    @Override
    public void render(EmiRecipe recipe, EmiCraftContext<T> context, List<Widget> widgets, GuiGraphics draw) {
        StandardRecipeHandler.renderMissing(recipe, context.getInventory(), widgets, draw);
    }

    private EmiCraftContext<T> originalContext(EmiCraftContext<T> context) {
        return new EmiCraftContext<>(context.getScreen(), original.getInventory(context.getScreen()), context.getType(),
                context.getDestination(), context.getAmount());
    }
}
