package io.github.dirtyredz.evileyeclient.inventory.recipebook;

import io.github.dirtyredz.evileyeclient.config.ClientConfig;
import io.github.dirtyredz.evileyeclient.inventory.recipebook.mixin.ImageButtonAccessor;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeUpdateListener;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.inventory.Slot;
import net.neoforged.neoforge.client.event.ScreenEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * Hides the vanilla recipe-book button on crafting screens (crafting table and inventory); EMI and JEI
 * replace the recipe book. If the book is open when the screen opens, the button stays that time so the
 * player can close it.
 */
public final class RecipeBookButton {
    private RecipeBookButton() {
    }

    public static void onScreenInit(ScreenEvent.Init.Post event) {
        if (!ClientConfig.recipeBook().hideButton()
                || !(event.getScreen() instanceof AbstractContainerScreen<?> screen)
                || !(screen instanceof RecipeUpdateListener listener)
                || listener.getRecipeBookComponent().isVisible()
                || !hasCraftingGrid(screen.getMenu())) {
            return;
        }
        List<GuiEventListener> buttons = new ArrayList<>();
        for (GuiEventListener child : event.getListenersList()) {
            if (child instanceof ImageButton button
                    && ((ImageButtonAccessor) button).evileye$sprites() == RecipeBookComponent.RECIPE_BUTTON_SPRITES) {
                buttons.add(child);
            }
        }
        buttons.forEach(event::removeListener);
    }

    /** True when the menu shows a crafting container's slots (crafting table and inventory). */
    private static boolean hasCraftingGrid(AbstractContainerMenu menu) {
        for (Slot slot : menu.slots) {
            if (slot.container instanceof CraftingContainer && !(slot instanceof ResultSlot)) {
                return true;
            }
        }
        return false;
    }
}
