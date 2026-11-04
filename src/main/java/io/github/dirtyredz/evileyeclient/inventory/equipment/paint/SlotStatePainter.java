package io.github.dirtyredz.evileyeclient.inventory.equipment.paint;

import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentLayout;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentLayout.Rect;
import net.minecraft.client.gui.GuiGraphics;

/**
 * Paints the two states a slot cell can be in beyond a normal slot: an inert placeholder (a cosmetic counterpart
 * the curio type does not have) and the dim overlay for an inactive curio. Slot items and empty-slot icons are drawn
 * by the container screen itself.
 */
public final class SlotStatePainter {
    private static final int PLACEHOLDER_FILL = 0xFFA9A9A9;
    private static final int PLACEHOLDER_EDGE = 0xFF8F8F8F;
    private static final int INACTIVE = 0x80202020;

    private SlotStatePainter() {
    }

    /** A flat, raised-looking frame that reads as "no slot here". */
    public static void placeholder(GuiGraphics g, int left, int top, Rect r) {
        int x = left + r.x();
        int y = top + r.y();
        g.fill(x + 1, y + 1, x + EquipmentLayout.SLOT - 1, y + EquipmentLayout.SLOT - 1, PLACEHOLDER_FILL);
        g.renderOutline(x + 1, y + 1, EquipmentLayout.SLOT - 2, EquipmentLayout.SLOT - 2, PLACEHOLDER_EDGE);
    }

    /** Dims a slot whose curio is currently inactive (Curios's active state). */
    public static void inactive(GuiGraphics g, int left, int top, Rect r) {
        int x = left + r.x() + 1;
        int y = top + r.y() + 1;
        g.fill(x, y, x + 16, y + 16, INACTIVE);
    }
}
