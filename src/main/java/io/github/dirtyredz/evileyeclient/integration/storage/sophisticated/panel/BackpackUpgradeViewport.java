package io.github.dirtyredz.evileyeclient.integration.storage.sophisticated.panel;

import io.github.dirtyredz.evileyeclient.integration.storage.sophisticated.mixin.UpgradeSettingsTabAccess;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.backpack.BackpackControlsLayout;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.backpack.BackpackControlsLayout.Viewport;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentLayout.Rect;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.renderer.Rect2i;
import net.p3pp3rf1y.sophisticatedcore.client.gui.Tab;
import net.p3pp3rf1y.sophisticatedcore.client.gui.UpgradeSettingsTab;
import net.p3pp3rf1y.sophisticatedcore.client.gui.UpgradeSettingsTabControl;

import java.util.List;
import java.util.function.BooleanSupplier;

/**
 * Where the Backpack tab shows Sophisticated's own upgrade tabs: the native controller and every tab it built sit at
 * one origin inside the panel ({@link BackpackControlsLayout#viewport}); only the open tab is visible, the rest are
 * hidden widgets (not drawn, not hovered, not clicked) that the dock's launchers open. One tab is open at a time (the
 * native controller closes the previous one).
 *
 * <p>Detached-child movement, clipping and visibility-scoped dispatch are {@link TabControllerViewport}'s; this class
 * decides the open tab's position. A widget move never moves menu slots, so the open tab's own slot placement is
 * re-run after every move. A tab taller than the frame scrolls by moving it; the clip hides what lies outside, and
 * input there never reaches the tab ({@link #routeInput}).
 */
final class BackpackUpgradeViewport {
    private final TabControllerViewport tabs = new TabControllerViewport();
    private UpgradeSettingsTab<?> lastOpen;
    private int scroll;
    private Viewport current;
    private Rect2i tabBounds;

    /** The open upgrade tab, or null. */
    static UpgradeSettingsTab<?> open(UpgradeSettingsTabControl control) {
        return control == null ? null : control.getOpenTab().orElse(null);
    }

    /** Lays the controller out for a panel at ({@code left}, {@code top}); call after anything that moves or opens a tab. */
    void place(UpgradeSettingsTabControl control, BackpackControlsLayout dock, int left, int top) {
        UpgradeSettingsTab<?> open = open(control);
        if (open != lastOpen) {
            scroll = 0;
            lastOpen = open;
        }
        current = dock.viewport(open == null ? 0 : open.getWidth(), open == null ? 0 : open.getHeight(), scroll);
        scroll = current.scroll();
        int x = left + current.tabX();
        int y = top + current.tabY();
        TabControllerViewport.moveControl(control, left + current.tabX(), top + current.clip().y());
        for (GuiEventListener child : control.children()) {
            if (child instanceof Tab tab) {
                TabControllerViewport.moveTab(tab, x, y);
                tab.setVisible(tab == open);
            }
        }
        if (open == null) {
            tabs.clip(null);
            tabBounds = null;
            return;
        }
        ((UpgradeSettingsTabAccess) (Object) open).evileye$moveSlotsToTab();
        Rect c = current.clip().offset(left, top);
        tabs.clip(new Rect2i(c.x(), c.y(), c.width(), c.height()));
        tabBounds = new Rect2i(x - BackpackControlsLayout.TAB_EDGE, y, open.getWidth() + BackpackControlsLayout.TAB_EDGE, open.getHeight());
    }

    /** The open tab's viewport (panel coordinates), or null when no tab is open. */
    Viewport viewport() {
        return lastOpen == null ? null : current;
    }

    int scroll() {
        return scroll;
    }

    /** Scrolls an open, oversized tab by {@code pixels}; true when the scroll changed (lay out again). */
    boolean scrollBy(int pixels) {
        if (current == null || lastOpen == null || current.maxScroll() == 0) {
            return false;
        }
        int next = Math.clamp(scroll + pixels, 0, current.maxScroll());
        if (next == scroll) {
            return false;
        }
        scroll = next;
        return true;
    }

    /** True when ({@code x}, {@code y}) (screen) is inside the visible part of the open tab. */
    boolean inClip(double x, double y) {
        return tabs.inClip(x, y);
    }

    /** The visible part of the open tab (screen coordinates), or null. */
    Rect2i clip() {
        return tabs.clip();
    }

    /** True when the open tab is over the panel cell {@code cell} (panel coordinates). */
    boolean covers(Rect cell) {
        Viewport viewport = viewport();
        return viewport != null && viewport.covers(cell);
    }

    /** Draws the open tab, clipped; nothing when no tab is open. */
    void render(GuiGraphics g, UpgradeSettingsTabControl control, int mouseX, int mouseY, float partialTick) {
        if (control != null) {
            tabs.renderClipped(g, () -> control.render(g, mouseX, mouseY, partialTick));
        }
    }

    /**
     * Runs a mouse dispatch so that a point over the scrolled-away or clipped part of the open tab never reaches it
     * (the tab is hidden for that one dispatch and the event goes to whatever is underneath, e.g. the strip).
     */
    boolean routeInput(UpgradeSettingsTabControl control, double x, double y, BooleanSupplier dispatch) {
        UpgradeSettingsTab<?> open = open(control);
        boolean hide = open != null && tabBounds != null && tabBounds.contains((int) Math.floor(x), (int) Math.floor(y)) && !inClip(x, y);
        return hide ? TabControllerViewport.dispatchWithVisibility(List.of(open), false, dispatch) : dispatch.getAsBoolean();
    }
}
