package io.github.dirtyredz.evileyeclient.inventory.crafting;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.dirtyredz.evileyeclient.config.ClientConfig;
import io.github.dirtyredz.evileyeclient.inventory.crafting.CraftingKeys.CraftingKey;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.ScreenEvent;
import org.lwjgl.glfw.GLFW;

import java.util.function.BiPredicate;

/**
 * Turns crafting key presses and result right-clicks into requests to Evil Eye Tweaks on the server, which
 * performs every move. Without Tweaks (or on a server without it) there is no sender or it declines,
 * nothing is requested and the input stays with vanilla and other mods.
 */
public final class CraftingControls {
    private static volatile BiPredicate<String, Integer> sender;

    private CraftingControls() {
    }

    /** Receives Evil Eye Tweaks' crafting sender (inter-mod hand-off, see {@code TweaksBridge}). */
    public static void acceptSender(BiPredicate<String, Integer> tweaksSender) {
        sender = tweaksSender;
    }

    public static void onKeyPressed(ScreenEvent.KeyPressed.Pre event) {
        BiPredicate<String, Integer> send = sender;
        if (send == null || !ClientConfig.crafting().hotkeys()
                || !(event.getScreen() instanceof AbstractContainerScreen<?> screen)
                || screen.getFocused() instanceof EditBox || !hasCraftingGrid(screen.getMenu())) {
            return;
        }
        InputConstants.Key pressed = InputConstants.getKey(event.getKeyCode(), event.getScanCode());
        for (CraftingKey key : CraftingKeys.KEYS) {
            if (!key.mapping().isActiveAndMatches(pressed)) {
                continue;
            }
            Slot hovered = screen.getSlotUnderMouse();
            if (key.needsSlot() && (hovered == null || !hovered.hasItem())) {
                return;
            }
            if (send.test(key.action(), key.needsSlot() ? hovered.index : -1)) {
                event.setCanceled(true);
            }
            return;
        }
    }

    public static void onMouseClicked(ScreenEvent.MouseButtonPressed.Pre event) {
        BiPredicate<String, Integer> send = sender;
        if (send == null || event.getButton() != GLFW.GLFW_MOUSE_BUTTON_RIGHT || !ClientConfig.crafting().rightClickCraftsStack()
                || !(event.getScreen() instanceof AbstractContainerScreen<?> screen)) {
            return;
        }
        Slot hovered = screen.getSlotUnderMouse();
        if (!(hovered instanceof ResultSlot) || !hovered.hasItem() || !hasCraftingGrid(screen.getMenu())) {
            return;
        }
        ItemStack carried = screen.getMenu().getCarried();
        if (!carried.isEmpty() && !ItemStack.isSameItemSameComponents(carried, hovered.getItem())) {
            return;
        }
        if (send.test("craft_stack", hovered.index)) {
            event.setCanceled(true);
        }
    }

    /** Same detection as the server: the menu shows a crafting container's slots. */
    static boolean hasCraftingGrid(AbstractContainerMenu menu) {
        for (Slot slot : menu.slots) {
            if (slot.container instanceof CraftingContainer && !(slot instanceof ResultSlot)) {
                return true;
            }
        }
        return false;
    }
}
