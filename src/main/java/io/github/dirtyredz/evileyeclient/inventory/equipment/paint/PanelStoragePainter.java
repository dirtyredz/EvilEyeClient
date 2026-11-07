package io.github.dirtyredz.evileyeclient.inventory.equipment.paint;

import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentLayout.Rect;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentStorageLayout;
import io.github.dirtyredz.evileyeclient.inventory.equipment.slotgrid.SlotGroup;
import io.github.dirtyredz.evileyeclient.inventory.equipment.slotgrid.SlotGroupPainter;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;

import java.util.ArrayList;
import java.util.List;

/**
 * What every storage screen of the panel paints inside the frame (the Ender, Trash and Backpack tabs): the player model
 * on the left, the storage heading and its visible rows, the inventory heading and blocks, and the storage scrollbar.
 * Screen-specific art (the locked source slot, the Backpack dock) is drawn by the screen with {@link #groups}.
 */
public final class PanelStoragePainter {
    private PanelStoragePainter() {
    }

    /** The player model in the left column, following the mouse. */
    public static void doll(GuiGraphics g, int left, int top, int mouseX, int mouseY, LivingEntity player) {
        InventoryScreen.renderEntityInInventoryFollowsMouse(g, left + 32, top + 54, left + 96, top + 126, 30, 0.0625F,
                mouseX, mouseY, player);
    }

    /** Headings, storage rows, inventory and hotbar blocks and the scrollbar of a storage tab. */
    public static void storage(GuiGraphics g, Font font, PanelTheme theme, int left, int top, EquipmentStorageLayout layout,
                               int scroll, int capacity, Component title) {
        EquipmentPanelPainter.heading(g, font, theme, title, left, top, EquipmentStorageLayout.GRID_X, 38);
        List<SlotGroup> groups = new ArrayList<>(storageGroups(layout, scroll, capacity));
        groups.add(new SlotGroup(EquipmentStorageLayout.GRID_X, layout.height() - 82, 9, 3, 0));
        groups.add(new SlotGroup(EquipmentStorageLayout.GRID_X, layout.height() - 24, 9, 1, 0));
        groups(g, left, top, groups);
        Rect track = layout.scrollbar();
        if (track != null) {
            EquipmentPanelPainter.scrollbar(g, theme, track.offset(left, top), layout.thumb(scroll).offset(left, top));
        }
        EquipmentPanelPainter.heading(g, font, theme, Component.translatable("container.inventory"), left, top,
                EquipmentStorageLayout.GRID_X, layout.height() - 94);
    }

    /** Cells first, then outlines, so the outlines sit on top of the corner cells. */
    public static void groups(GuiGraphics g, int left, int top, List<SlotGroup> groups) {
        for (SlotGroup group : groups) {
            SlotGroupPainter.cells(g, left, top, group);
        }
        for (SlotGroup group : groups) {
            SlotGroupPainter.outline(g, left, top, group);
        }
    }

    /** The visible storage rows as slot groups: full rows as one block, a partial last row as its own. */
    static List<SlotGroup> storageGroups(EquipmentStorageLayout layout, int scroll, int capacity) {
        List<SlotGroup> groups = new ArrayList<>();
        int firstRow = layout.clampScroll(scroll);
        int rows = Math.min(layout.visibleRows(), layout.totalRows() - firstRow);
        int lastRowSlots = capacity - (firstRow + rows - 1) * EquipmentStorageLayout.COLUMNS;
        boolean partial = lastRowSlots < EquipmentStorageLayout.COLUMNS;
        int fullRows = partial ? rows - 1 : rows;
        if (fullRows > 0) {
            groups.add(new SlotGroup(EquipmentStorageLayout.GRID_X, EquipmentStorageLayout.GRID_Y, EquipmentStorageLayout.COLUMNS, fullRows, 0));
        }
        if (partial && lastRowSlots > 0) {
            groups.add(new SlotGroup(EquipmentStorageLayout.GRID_X, EquipmentStorageLayout.GRID_Y + fullRows * EquipmentStorageLayout.SLOT,
                    lastRowSlots, 1, fullRows & 1));
        }
        return groups;
    }
}
