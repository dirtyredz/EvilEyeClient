package io.github.dirtyredz.evileyeclient.inventory.equipment.layout.backpack;

import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentLayout.Rect;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentStorageLayout;

/**
 * Independent scrolling regions for native settings categories and authoritative ghost slots. Pure. The panel is as tall
 * as the storage tabs' (the screen less {@link EquipmentStorageLayout#verticalMargin}), so it never reaches the HUD hotbar or
 * the recipe viewer's bottom bar. The settings menu has no player slots, so no inventory or hotbar is shown here.
 */
public record BackpackSettingsLayout(int width, int height, int dockWidth, int capacity) {
    public static BackpackSettingsLayout of(int screenWidth, int screenHeight, int tabWidth, int capacity) {
        int width = Math.max(340, Math.min(screenWidth - 8, Math.max(340, tabWidth + 184)));
        int height = Math.max(EquipmentStorageLayout.MIN_HEIGHT, screenHeight - 2 * EquipmentStorageLayout.verticalMargin(screenHeight));
        return new BackpackSettingsLayout(width, height,
                Math.clamp(tabWidth + 8, 100, width - 44), Math.max(0, capacity));
    }

    public Rect dock() { return new Rect(8, 32, dockWidth, height - 104); }
    public int columns() { return Math.max(1, (width - dockWidth - 24) / 18); }
    public int rows() { return Math.max(1, (height - 116) / 18); }
    public Rect grid() { return new Rect(dockWidth + 16, 44, columns() * 18, rows() * 18); }
    public Rect templates() { return new Rect(8, height - 64, 212, 54); }
    public int maxGridScroll() { return Math.max(0, (capacity + columns() - 1) / columns() - rows()); }
    public int clampGridScroll(int value) { return Math.clamp(value, 0, maxGridScroll()); }
    public int clampDockScroll(int value, int contentHeight) {
        return Math.clamp(value, 0, Math.max(0, contentHeight - dock().height()));
    }
    public Rect cell(int index, int scroll) {
        int row = index / columns() - clampGridScroll(scroll);
        return index < 0 || index >= capacity || row < 0 || row >= rows() ? null
                : new Rect(grid().x() + index % columns() * 18, grid().y() + row * 18, 18, 18);
    }
}
