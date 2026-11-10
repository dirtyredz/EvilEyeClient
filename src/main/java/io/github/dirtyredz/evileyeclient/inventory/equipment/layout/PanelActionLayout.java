package io.github.dirtyredz.evileyeclient.inventory.equipment.layout;

import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentLayout.Rect;

/**
 * Where the panel's own actions sit inside its frame, relative to the panel: the trash button in the bottom-right
 * corner (level with the hotbar on every panel screen), and the action rail's column down the right edge above it on
 * the screens that leave that edge free (the storage tabs and the Trash Can). Pure.
 */
public final class PanelActionLayout {
    /** Button size, the action rail's and the sidebar's. */
    public static final int SIZE = 18;
    /** Distance from the frame's bottom edge. */
    public static final int MARGIN = 8;
    /** Distance from the frame's right edge (0.15.9: 5, so the Backpack dock has room beside the scrollbar). */
    public static final int RIGHT_MARGIN = 5;
    private static final int GAP = 4;

    private PanelActionLayout() {
    }

    /** The trash button of a {@code width} x {@code height} panel. */
    public static Rect trash(int width, int height) {
        return new Rect(width - RIGHT_MARGIN - SIZE, height - MARGIN - SIZE, SIZE, SIZE);
    }

    /**
     * The column the action rail may use on a panel whose content leaves the strip right of {@code contentRight} free,
     * from {@code top} down to just above the trash button; null when that strip is narrower than a button.
     */
    public static Rect rail(int width, int height, int top, int contentRight) {
        Rect trash = trash(width, height);
        int x = width - RIGHT_MARGIN - SIZE;
        int bottom = trash.y() - GAP;
        if (x < contentRight + GAP || bottom - top < SIZE) {
            return null;
        }
        return new Rect(x, top, SIZE, bottom - top);
    }
}
