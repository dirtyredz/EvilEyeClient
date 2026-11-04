package io.github.dirtyredz.evileyeclient.inventory.sidebar;

import io.github.dirtyredz.evileyeclient.hud.ScreenCorner;

import java.util.ArrayList;
import java.util.List;

/** Where each visible sidebar button sits: a grid filled row by row from a screen corner. Pure. */
public final class SidebarLayout {
    /** Button size in GUI pixels (a 16 px icon plus a 1 px border). */
    public static final int SIZE = 18;
    /** Space between buttons and from the screen edge. */
    public static final int GAP = 2;

    /** One placed button: its top-left corner. */
    public record Placed(SidebarButton button, int x, int y) {
    }

    private SidebarLayout() {
    }

    public static List<Placed> place(List<SidebarButton> visible, int columns, ScreenCorner corner, int screenWidth, int screenHeight) {
        int perRow = Math.max(1, columns);
        List<Placed> out = new ArrayList<>(visible.size());
        for (int i = 0; i < visible.size(); i++) {
            int column = i % perRow;
            int row = i / perRow;
            int offsetX = GAP + column * (SIZE + GAP);
            int offsetY = GAP + row * (SIZE + GAP);
            int x = corner.anchorX(screenWidth, SIZE, offsetX);
            int y = corner.anchorY(screenHeight, SIZE, offsetY);
            out.add(new Placed(visible.get(i), x, y));
        }
        return out;
    }
}
