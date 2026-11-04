package io.github.dirtyredz.evileyeclient.inventory.sidebar;

import io.github.dirtyredz.evileyeclient.hud.ScreenCorner;
import java.util.List;

/**
 * The inventory sidebar. Defaults are the pack's FTB Library layout ({@code ftblibrary-client.snbt}): top-left,
 * gamemode, day, night and rain. Since 0.6.1, trash belongs only to the action rail.
 *
 * @param enabled whether the buttons show at all
 * @param corner  screen corner the grid starts from
 * @param columns buttons per row
 * @param buttons buttons in order, row by row; hidden ones close up
 */
public record SidebarSettings(boolean enabled, ScreenCorner corner, int columns, List<SidebarButton> buttons) {
    public static final SidebarSettings DEFAULT = new SidebarSettings(true, ScreenCorner.TOP_LEFT, 4,
            List.of(SidebarButton.GAMEMODE, SidebarButton.DAY, SidebarButton.NIGHT, SidebarButton.RAIN));

    public SidebarSettings {
        columns = Math.max(1, columns);
        buttons = List.copyOf(buttons);
    }
}
