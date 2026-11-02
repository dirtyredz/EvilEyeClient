package io.github.dirtyredz.evileyeclient.inventory.equipment;

import io.github.dirtyredz.evileyeclient.inventory.equipment.EquipmentLayout.Rect;
import io.github.dirtyredz.evileyeclient.inventory.equipment.EquipmentLayout.Size;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;

/**
 * Draws the panel: original procedural framing in the vanilla palette (no copied textures), slot frames, inert
 * placeholders for cosmetic counterparts a type does not have, headings and the player model. Slot items and their
 * empty-slot icons are drawn by the container screen itself.
 */
final class EquipmentPainter {
    private static final int PANEL = 0xFFC6C6C6;
    private static final int LIGHT = 0xFFFFFFFF;
    private static final int SHADOW = 0xFF555555;
    private static final int OUTLINE = 0xFF000000;
    private static final int SLOT_FILL = 0xFF8B8B8B;
    private static final int SLOT_DARK = 0xFF373737;
    private static final int PLACEHOLDER_FILL = 0xFFA9A9A9;
    private static final int PLACEHOLDER_EDGE = 0xFF8F8F8F;
    private static final int INACTIVE = 0x80202020;
    private static final int TEXT = 0xFF404040;
    private static final int TRACK = 0xFF555555;
    private static final int THUMB = 0xFFDADADA;

    private EquipmentPainter() {
    }

    static void panel(GuiGraphics g, int left, int top, Size size) {
        int right = left + EquipmentLayout.WIDTH;
        int bottom = top + size.height();
        g.fill(left + 1, top, right - 1, bottom, OUTLINE);
        g.fill(left, top + 1, right, bottom - 1, OUTLINE);
        g.fill(left + 1, top + 1, right - 1, bottom - 1, PANEL);
        g.fill(left + 1, top + 1, right - 2, top + 3, LIGHT);
        g.fill(left + 1, top + 1, left + 3, bottom - 2, LIGHT);
        g.fill(left + 2, bottom - 3, right - 1, bottom - 1, SHADOW);
        g.fill(right - 3, top + 2, right - 1, bottom - 1, SHADOW);
        g.fill(left + 1, top + 1, left + 2, top + 2, PANEL);
    }

    /** A sunken slot frame at panel-relative {@code r}. */
    static void slot(GuiGraphics g, int left, int top, Rect r) {
        int x = left + r.x();
        int y = top + r.y();
        g.fill(x, y, x + EquipmentLayout.SLOT, y + EquipmentLayout.SLOT, SLOT_FILL);
        g.fill(x, y, x + EquipmentLayout.SLOT - 1, y + 1, SLOT_DARK);
        g.fill(x, y, x + 1, y + EquipmentLayout.SLOT - 1, SLOT_DARK);
        g.fill(x + 1, y + EquipmentLayout.SLOT - 1, x + EquipmentLayout.SLOT, y + EquipmentLayout.SLOT, LIGHT);
        g.fill(x + EquipmentLayout.SLOT - 1, y + 1, x + EquipmentLayout.SLOT, y + EquipmentLayout.SLOT, LIGHT);
    }

    /** A flat, raised-looking frame that reads as "no slot here". */
    static void placeholder(GuiGraphics g, int left, int top, Rect r) {
        int x = left + r.x();
        int y = top + r.y();
        g.fill(x + 1, y + 1, x + EquipmentLayout.SLOT - 1, y + EquipmentLayout.SLOT - 1, PLACEHOLDER_FILL);
        g.renderOutline(x + 1, y + 1, EquipmentLayout.SLOT - 2, EquipmentLayout.SLOT - 2, PLACEHOLDER_EDGE);
    }

    /** Dims a slot whose curio is currently inactive (Curios's active state). */
    static void inactive(GuiGraphics g, int left, int top, Rect r) {
        int x = left + r.x() + 1;
        int y = top + r.y() + 1;
        g.fill(x, y, x + 16, y + 16, INACTIVE);
    }

    static void heading(GuiGraphics g, Font font, Component text, int x, int y) {
        g.drawString(font, text, x, y, TEXT, false);
    }

    /** The sunken box and the player model following the mouse. */
    static void player(GuiGraphics g, int left, int top, Size size, float mouseX, float mouseY, LivingEntity entity) {
        Rect box = EquipmentLayout.player(size).offset(left, top);
        g.fill(box.x(), box.y(), box.right(), box.bottom(), OUTLINE);
        g.fill(box.x() + 1, box.y() + 1, box.right() - 1, box.bottom() - 1, 0xFF2B2B2B);
        if (entity != null) {
            InventoryScreen.renderEntityInInventoryFollowsMouse(g, box.x() + 1, box.y() + 1, box.right() - 1, box.bottom() - 1,
                    30, 0.0625F, mouseX, mouseY, entity);
        }
    }

    /** A scroll track and thumb in a gutter; nothing when everything fits. */
    static void scrollbar(GuiGraphics g, int left, int top, Rect gutter, int scroll, int rows, int visible) {
        if (rows <= visible) {
            return;
        }
        Rect r = gutter.offset(left, top);
        g.fill(r.x(), r.y(), r.right(), r.bottom(), TRACK);
        int thumbHeight = Math.max(8, r.height() * visible / rows);
        int travel = r.height() - thumbHeight;
        int y = r.y() + (rows - visible == 0 ? 0 : travel * scroll / (rows - visible));
        g.fill(r.x(), y, r.right(), y + thumbHeight, THUMB);
        g.fill(r.x() + 1, y + 1, r.right(), y + thumbHeight, 0xFFA0A0A0);
    }
}
