package io.github.dirtyredz.evileyeclient.inventory.storagetabs;

import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentLayout.Rect;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Where the storage tabs sit: one row flush with the panel's right edge, first above the panel, otherwise below it.
 * A row is only used whole, inside the screen and clear of the panel and every occupied rectangle (sidebar, effect
 * widgets, action rail, other widgets); when neither fits the tabs are not shown. Pure.
 */
public final class StorageTabLayout {
    /** Tab size in GUI pixels (a 16 px icon plus a 1 px border). */
    public static final int SIZE = 18;
    /** Space between tabs and between the row and the panel. */
    public static final int GAP = 2;

    private StorageTabLayout() {
    }

    /** The tab rectangles for {@code count} tabs, first tab rightmost; empty when no row fits. */
    public static Optional<List<Rect>> place(Rect panel, Rect screen, int count, List<Rect> occupied) {
        if (count <= 0) {
            return Optional.empty();
        }
        int[] rows = {panel.y() - GAP - SIZE, panel.bottom() + GAP};
        for (int y : rows) {
            List<Rect> row = new ArrayList<>(count);
            for (int i = 0; i < count; i++) {
                row.add(new Rect(panel.right() - SIZE - i * (SIZE + GAP), y, SIZE, SIZE));
            }
            if (row.stream().allMatch(tab -> fits(tab, panel, screen, occupied))) {
                return Optional.of(row);
            }
        }
        return Optional.empty();
    }

    private static boolean fits(Rect tab, Rect panel, Rect screen, List<Rect> occupied) {
        return tab.x() >= screen.x() && tab.y() >= screen.y() && tab.right() <= screen.right()
                && tab.bottom() <= screen.bottom() && !tab.intersects(panel)
                && occupied.stream().noneMatch(tab::intersects);
    }
}
