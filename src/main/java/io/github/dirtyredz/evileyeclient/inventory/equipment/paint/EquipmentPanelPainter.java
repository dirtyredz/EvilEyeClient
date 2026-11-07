package io.github.dirtyredz.evileyeclient.inventory.equipment.paint;

import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentLayout.Rect;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentTab;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/** The panel's own chrome in the screen's {@link PanelTheme}: the framed background under the tabs, and its labels. */
public final class EquipmentPanelPainter {
    private static final int NOTE = 0xffc8d3d0;

    private EquipmentPanelPainter() {
    }

    /**
     * Fills the panel and draws its border, leaving the selected tab's join ({@code selected}, panel-relative) open; a
     * null {@code selected} (the trash, which no strip tab stands for) closes the top edge.
     */
    public static void frame(GuiGraphics g, PanelTheme theme, int left, int top, int width, int height, Rect selected) {
        int frameTop = top + EquipmentTab.FRAME_TOP;
        g.fill(left, frameTop, left + width, top + height, theme.panel());
        if (selected == null) {
            g.fill(left, frameTop, left + width, frameTop + 1, theme.border());
        } else {
            g.fill(left, frameTop, left + selected.x() + 1, frameTop + 1, theme.border());
            g.fill(left + selected.right() - 1, frameTop, left + width, frameTop + 1, theme.border());
        }
        g.fill(left, frameTop, left + 1, top + height, theme.border());
        g.fill(left + width - 1, frameTop, left + width, top + height, theme.border());
        g.fill(left, top + height - 1, left + width, top + height, theme.border());
    }

    /** A heading at panel-relative ({@code x}, {@code y}) in the theme's heading colour. */
    public static void heading(GuiGraphics g, Font font, PanelTheme theme, Component text, int left, int top, int x, int y) {
        g.drawString(font, text, left + x, top + y, theme.heading(), false);
    }

    /** A vertical scrollbar: the track and its thumb (screen coordinates). */
    public static void scrollbar(GuiGraphics g, PanelTheme theme, Rect track, Rect thumb) {
        g.fill(track.x(), track.y(), track.right(), track.bottom(), theme.track());
        g.fill(thumb.x(), thumb.y(), thumb.right(), thumb.bottom(), theme.border());
    }

    /** The heading above the curio grid. */
    public static void curioHeading(GuiGraphics g, Font font, PanelTheme theme, int left, int top, EquipmentTab tab) {
        g.drawString(font, tab == EquipmentTab.COSMETICS ? "Cosmetic curios" : "Equipped curios", left + 104, top + 38, theme.heading(), false);
    }

    /** The explanation drawn where the curio grid would be when the tab has no slots to show. */
    public static void emptyNote(GuiGraphics g, Font font, int left, int top, int width, String translationKey) {
        g.drawWordWrap(font, Component.translatable(translationKey), left + 104, top + 54, width - 112, NOTE);
    }

    /** The curio page counter (when there are several pages) and, off the info tab, the inventory heading. */
    public static void footer(GuiGraphics g, Font font, PanelTheme theme, int left, int top, int width, int height, EquipmentTab tab,
                              int page, int pageCount, int pageControlY) {
        if (pageCount > 1) {
            g.drawCenteredString(font, (page + 1) + " / " + pageCount, left + width - 51, top + pageControlY + 5, 0xffffffff);
        }
        if (tab != EquipmentTab.INFO) {
            g.drawString(font, "Inventory", left + 112, top + height - 94, theme.heading(), false);
        }
    }
}
