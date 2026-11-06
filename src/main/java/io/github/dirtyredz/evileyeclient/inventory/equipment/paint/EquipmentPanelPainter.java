package io.github.dirtyredz.evileyeclient.inventory.equipment.paint;

import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentLayout.Rect;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentTab;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/** The panel's own chrome: the framed background under the tabs, and the labels drawn over it. */
public final class EquipmentPanelPainter {
    private static final int HEADING = 0xffb1eee1;

    private EquipmentPanelPainter() {
    }

    /** Fills the panel and draws its border, leaving the selected tab's join in the top edge open. */
    public static void frame(GuiGraphics g, int left, int top, int width, int height, EquipmentTab tab) {
        int frameTop = top + EquipmentTab.FRAME_TOP;
        g.fill(left, frameTop, left + width, top + height, EquipmentPanelStyle.PANEL);
        Rect selected = tab.bounds(width);
        g.fill(left, frameTop, left + selected.x() + 1, frameTop + 1, EquipmentPanelStyle.BORDER);
        g.fill(left + selected.right() - 1, frameTop, left + width, frameTop + 1, EquipmentPanelStyle.BORDER);
        g.fill(left, frameTop, left + 1, top + height, EquipmentPanelStyle.BORDER);
        g.fill(left + width - 1, frameTop, left + width, top + height, EquipmentPanelStyle.BORDER);
        g.fill(left, top + height - 1, left + width, top + height, EquipmentPanelStyle.BORDER);
    }

    /** The heading above the curio grid. */
    public static void curioHeading(GuiGraphics g, Font font, int left, int top, EquipmentTab tab) {
        g.drawString(font, tab == EquipmentTab.COSMETICS ? "Cosmetic curios" : "Equipped curios", left + 104, top + 38, HEADING, false);
    }

    /** The page counter (when there are several pages) and, off the info tab, the inventory heading. */
    public static void footer(GuiGraphics g, Font font, int left, int top, int width, int height, EquipmentTab tab,
                              int page, int pageCount, int pageControlY) {
        if (pageCount > 1) {
            g.drawCenteredString(font, (page + 1) + " / " + pageCount, left + width - 51, top + pageControlY + 5, 0xffffffff);
        }
        if (tab != EquipmentTab.INFO) {
            g.drawString(font, "Inventory", left + 112, top + height - 94, HEADING, false);
        }
    }
}
