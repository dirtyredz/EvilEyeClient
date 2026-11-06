package io.github.dirtyredz.evileyeclient.inventory.storagetabs;

import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentLayout.Rect;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentStrip;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Where the storage tabs sit. On the equipment panel they join its own tab strip, flush with the panel's right edge:
 * {@link #inStrip} always fits (the strip is part of the panel and its three icon tabs leave the right side free).
 * On other screens {@link #place} puts one row flush right, first above the panel, otherwise below it, and only
 * whole, inside the screen and clear of the panel and every occupied rectangle (sidebar, effect widgets, action rail,
 * other widgets); when neither fits the tabs are not shown. Pure.
 */
public final class StorageTabLayout {
    /** Tab size in GUI pixels (a 16 px icon plus a 1 px border). */
    public static final int SIZE = 18;
    /** Space between tabs and between the row and the panel. */
    public static final int GAP = 2;

    private StorageTabLayout() {
    }

    /** How a placed tab is drawn: in the equipment panel's tab style (STRIP) or as a faint square (ROW). */
    public enum Style {
        STRIP, ROW
    }

    /** One placed tab: where it goes and how it is drawn. */
    public record Slot(Rect rect, Style style) {
    }

    /** Slots for {@code count} tabs: in the equipment panel's strip when {@code equipmentPanel}, else a free row around the panel. */
    public static Optional<List<Slot>> slots(boolean equipmentPanel, Rect panel, Rect screen, int count, List<Rect> occupied) {
        if (equipmentPanel) {
            return count <= 0 ? Optional.empty() : Optional.of(inStrip(panel, count).stream().map(r -> new Slot(r, Style.STRIP)).toList());
        }
        return place(panel, screen, count, occupied).map(row -> row.stream().map(r -> new Slot(r, Style.ROW)).toList());
    }

    /** The tab rectangles in the equipment panel's tab strip, first tab rightmost; the strip is owned by {@link EquipmentStrip}. */
    public static List<Rect> inStrip(Rect panel, int count) {
        return EquipmentStrip.trailingSlots(panel, count, SIZE, GAP);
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
