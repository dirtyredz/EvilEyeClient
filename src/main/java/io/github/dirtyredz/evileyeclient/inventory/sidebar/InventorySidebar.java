package io.github.dirtyredz.evileyeclient.inventory.sidebar;

import io.github.dirtyredz.evileyeclient.config.ClientConfig;
import io.github.dirtyredz.evileyeclient.inventory.equipment.EquipmentView;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.renderer.Rect2i;
import net.neoforged.neoforge.client.event.ScreenEvent;

import java.util.List;

/**
 * Adds the sidebar buttons to the player inventory (survival and creative) and the equipment panel, replacing FTB
 * Library's sidebar.
 * Which buttons show is decided each time the screen is built, from the command tree the server sent this
 * player; the same placement is exposed to recipe viewers so their panels keep clear of it.
 */
public final class InventorySidebar {
    private InventorySidebar() {
    }

    public static void onScreenInit(ScreenEvent.Init.Post event) {
        for (SidebarLayout.Placed placed : placements(event.getScreen())) {
            event.addListener(new SidebarWidget(placed));
        }
    }

    /** Button rectangles on {@code screen} (empty when it has no sidebar), for recipe-viewer exclusion zones. */
    public static List<Rect2i> areas(Screen screen) {
        return placements(screen).stream()
                .map(p -> new Rect2i(p.x(), p.y(), SidebarLayout.SIZE, SidebarLayout.SIZE)).toList();
    }

    /**
     * The button rectangles a sidebar-carrying screen of this size would get, whatever screen is open now: the
     * equipment panel reserves them before it is placed (and before it is even requested).
     */
    public static List<Rect2i> reservations(int width, int height) {
        return placements(width, height).stream()
                .map(p -> new Rect2i(p.x(), p.y(), SidebarLayout.SIZE, SidebarLayout.SIZE)).toList();
    }

    private static List<SidebarLayout.Placed> placements(Screen screen) {
        if (!(screen instanceof InventoryScreen || screen instanceof CreativeModeInventoryScreen || EquipmentView.of(screen) != null)) {
            return List.of();
        }
        return placements(screen.width, screen.height);
    }

    /** Command-filtered placements for a screen of this size (empty when the sidebar is off or not connected). */
    private static List<SidebarLayout.Placed> placements(int width, int height) {
        SidebarSettings settings = ClientConfig.sidebar();
        if (!settings.enabled()) {
            return List.of();
        }
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        if (connection == null) {
            return List.of();
        }
        List<SidebarButton> visible = settings.buttons().stream()
                .filter(button -> button != SidebarButton.TRASH_CAN)
                .filter(button -> connection.getCommands().getRoot().getChild(button.rootCommand()) != null).toList();
        return SidebarLayout.place(visible, settings.columns(), settings.corner(), width, height);
    }
}
