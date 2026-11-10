package io.github.dirtyredz.evileyeclient.inventory.equipment.layout;

import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentLayout.Rect;

/**
 * Geometry of the Ender storage tab, relative to the panel: a 9-column storage grid level with the inventory below it
 * (x {@value #GRID_X}), growing a row at a time until the screen (less {@value #VERTICAL_MARGIN} px above and below) is full and scrolling whole rows after that; the
 * inventory and hotbar keep the equipment panel's positions ({@code h-82}, {@code h-24}) so switching tabs never moves
 * them. Pure.
 */
public record EquipmentStorageLayout(int width, int height, int visibleRows, int totalRows) {
    public static final int WIDTH = 340;
    public static final int MIN_HEIGHT = 236;
    public static final int COLUMNS = 9;
    public static final int SLOT = 18;
    public static final int GRID_X = 112;
    public static final int GRID_Y = 54;
    /** Inventory heading, three inventory rows and the hotbar: the bottom {@value} pixels. */
    public static final int INVENTORY_BLOCK = 94;
    private static final int GAP = 6;
    private static final int SCREEN_MARGIN = 4;
    /**
     * Clear space kept above and below the panel when the screen allows it: the vanilla hotbar and the recipe viewer's
     * bottom bar (search field, buttons) occupy the bottom ~24 scaled pixels, so a taller panel would draw its hotbar
     * row under them.
     */
    public static final int VERTICAL_MARGIN = 28;

    public static EquipmentStorageLayout of(int screenWidth, int screenHeight, int capacity) {
        int totalRows = Math.max(1, (Math.max(capacity, 0) + COLUMNS - 1) / COLUMNS);
        int room = screenHeight - 2 * verticalMargin(screenHeight) - GRID_Y - GAP - INVENTORY_BLOCK;
        int rows = Math.max(1, Math.min(totalRows, room / SLOT));
        int height = Math.max(MIN_HEIGHT, GRID_Y + rows * SLOT + GAP + INVENTORY_BLOCK);
        return new EquipmentStorageLayout(WIDTH, height, rows, totalRows);
    }

    /**
     * The margin kept above and below the centred panel: {@value #VERTICAL_MARGIN}, shrinking toward the bare screen
     * margin only when the screen is too short to give the panel its minimum height (the panel never gets smaller).
     */
    public static int verticalMargin(int screenHeight) {
        return Math.clamp((screenHeight - MIN_HEIGHT) / 2, SCREEN_MARGIN, VERTICAL_MARGIN);
    }

    /** True when the panel fits the screen with its margins (otherwise the tab cannot be shown). */
    public boolean fits(int screenWidth, int screenHeight) {
        return width + 2 * SCREEN_MARGIN <= screenWidth && height + 2 * SCREEN_MARGIN <= screenHeight;
    }

    public int maxScroll() {
        return totalRows - visibleRows;
    }

    public int clampScroll(int scroll) {
        return Math.clamp(scroll, 0, maxScroll());
    }

    /** Storage slot {@code index} at scroll offset {@code scroll} (whole rows), or null when scrolled out of view. */
    public Rect cell(int index, int scroll) {
        int row = index / COLUMNS - clampScroll(scroll);
        if (index < 0 || row < 0 || row >= visibleRows) {
            return null;
        }
        return new Rect(GRID_X + index % COLUMNS * SLOT, GRID_Y + row * SLOT, SLOT, SLOT);
    }

    /** The visible storage grid (every visible row, full width). */
    public Rect grid() {
        return new Rect(GRID_X, GRID_Y, COLUMNS * SLOT, visibleRows * SLOT);
    }

    /** Main inventory slot {@code i} (0..26, row-major), where the equipment panel puts it. */
    public Rect inventory(int i) {
        return new Rect(GRID_X + i % COLUMNS * SLOT, height - 82 + i / COLUMNS * SLOT, SLOT, SLOT);
    }

    public Rect hotbar(int column) {
        return new Rect(GRID_X + column * SLOT, height - 24, SLOT, SLOT);
    }

    /** X where the grid and its scrollbar end (the scrollbar's room is kept whether or not it shows). */
    public int contentRight() {
        return GRID_X + COLUMNS * SLOT + 4 + 6;
    }

    /** The scrollbar track beside the grid, or null when every row is visible. */
    public Rect scrollbar() {
        return maxScroll() <= 0 ? null : new Rect(GRID_X + COLUMNS * SLOT + 4, GRID_Y, 6, visibleRows * SLOT);
    }

    /** The scrollbar thumb for {@code scroll}, or null without a scrollbar. */
    public Rect thumb(int scroll) {
        Rect track = scrollbar();
        if (track == null) {
            return null;
        }
        int size = Math.max(8, track.height() * visibleRows / totalRows);
        int y = track.y() + (track.height() - size) * clampScroll(scroll) / maxScroll();
        return new Rect(track.x(), y, track.width(), size);
    }
}
