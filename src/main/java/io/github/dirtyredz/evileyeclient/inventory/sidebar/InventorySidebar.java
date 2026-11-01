package io.github.dirtyredz.evileyeclient.inventory.sidebar;

import io.github.dirtyredz.evileyeclient.config.ClientConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.renderer.Rect2i;
import net.neoforged.neoforge.client.event.ScreenEvent;

import java.util.List;

/**
 * Adds the sidebar buttons to the player inventory (survival and creative), replacing FTB Library's sidebar.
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

    private static List<SidebarLayout.Placed> placements(Screen screen) {
        SidebarSettings settings = ClientConfig.sidebar();
        if (!settings.enabled() || !(screen instanceof InventoryScreen || screen instanceof CreativeModeInventoryScreen)) {
            return List.of();
        }
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        if (connection == null) {
            return List.of();
        }
        List<SidebarButton> visible = settings.buttons().stream()
                .filter(button -> connection.getCommands().getRoot().getChild(button.rootCommand()) != null).toList();
        return SidebarLayout.place(visible, settings.columns(), settings.corner(), screen.width, screen.height);
    }
}
