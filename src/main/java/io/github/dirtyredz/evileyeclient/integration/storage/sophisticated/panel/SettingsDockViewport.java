package io.github.dirtyredz.evileyeclient.integration.storage.sophisticated.panel;

import io.github.dirtyredz.evileyeclient.integration.storage.sophisticated.mixin.SettingsTabBaseAccess;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentLayout.Rect;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.backpack.BackpackSettingsLayout;
import io.github.dirtyredz.evileyeclient.inventory.equipment.paint.PanelTheme;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.Rect2i;
import net.p3pp3rf1y.sophisticatedcore.client.gui.SettingsTabBase;
import net.p3pp3rf1y.sophisticatedcore.client.gui.SettingsTabControl;
import net.p3pp3rf1y.sophisticatedcore.client.gui.Tab;

import java.util.List;
import java.util.function.BooleanSupplier;

/**
 * The settings screen's vertical category dock: discovers the native category tabs, stacks them in one scrollable
 * column (vertical and horizontal) inside {@link BackpackSettingsLayout#dock()}, draws them clipped with a scrollbar,
 * and scopes mouse dispatches to the dock. Movement, clipping and visibility mechanics are
 * {@link TabControllerViewport}'s. The geometry is cached by {@link #place} (the screen places every frame), so the
 * dock answers {@link #contains} and routes input without the screen passing its layout around.
 */
final class SettingsDockViewport {
    private static final int TAB_INSET = 4;
    private static final int SCROLL_STEP = 18;
    private static final int DEFAULT_TAB_WIDTH = 100;
    /** More than the 11 deep {@code SettingsTabControl} draws closed tabs at, so they land in front of the panel frame. */
    private static final float FRAME_CLEARANCE = 12.0F;

    private final TabControllerViewport viewport = new TabControllerViewport();
    private Rect bounds;
    private int scroll;
    private int horizontalScroll;
    private int contentHeight;

    /** The native category tabs of {@code control}, in order. */
    static List<Tab> tabs(SettingsTabControl<?, ?> control) {
        return control.children().stream().filter(Tab.class::isInstance).map(Tab.class::cast).toList();
    }

    /** The widest category when fully open (closed tabs are measured by their open size). */
    static int widestTab(List<Tab> tabs) {
        return tabs.stream().mapToInt(tab -> tab instanceof SettingsTabBase<?>
                ? ((SettingsTabBaseAccess) (Object) tab).evileye$openDimension().width() : tab.getWidth())
                .max().orElse(DEFAULT_TAB_WIDTH);
    }

    /** Stacks every category in the dock of a panel at ({@code left}, {@code top}), clamping both scrolls. */
    void place(SettingsTabControl<?, ?> control, BackpackSettingsLayout layout, int left, int top) {
        List<Tab> tabs = tabs(control);
        int tabWidth = widestTab(tabs);
        Rect dock = layout.dock();
        bounds = dock.offset(left, top);
        viewport.clip(new Rect2i(bounds.x(), bounds.y(), bounds.width(), bounds.height()));
        contentHeight = tabs.stream().mapToInt(tab -> tab.getHeight() + 2).sum();
        scroll = layout.clampDockScroll(scroll, contentHeight);
        horizontalScroll = Math.clamp(horizontalScroll, 0, Math.max(0, tabWidth + 8 - dock.width()));
        TabControllerViewport.moveControl(control, bounds.x() + TAB_INSET, bounds.y());
        int y = bounds.y() - scroll;
        for (Tab tab : tabs) {
            TabControllerViewport.moveTab(tab, bounds.x() + TAB_INSET - horizontalScroll, y);
            y += tab.getHeight() + 2;
        }
    }

    /** True when ({@code x}, {@code y}) (screen) is over the dock; false before the first {@link #place}. */
    boolean contains(double x, double y) {
        return bounds != null && bounds.contains(x, y);
    }

    /**
     * Handles a wheel event over the dock: shift or a horizontal wheel scrolls sideways, otherwise the native control
     * gets the first chance ({@code nativeScroll}, e.g. an open category's own list) and the dock scrolls if it declines.
     */
    void scrolled(double dx, double dy, boolean shift, BooleanSupplier nativeScroll) {
        if (shift || dx != 0) {
            horizontalScroll += -(int) Math.signum(dx != 0 ? dx : dy) * SCROLL_STEP;
        } else if (!nativeScroll.getAsBoolean()) {
            scroll += -(int) Math.signum(dy) * SCROLL_STEP;
        }
    }

    /**
     * Draws the categories clipped to the dock and its scrollbar. Every category is visible while drawing (visibility
     * gates input and tooltips, not painting), then visible only while the mouse is over the dock.
     */
    void render(GuiGraphics g, SettingsTabControl<?, ?> control, int mouseX, int mouseY, float partialTick,
                PanelTheme theme) {
        if (bounds == null) {
            return;
        }
        List<Tab> tabs = tabs(control);
        boolean inside = viewport.inClip(mouseX, mouseY);
        viewport.renderClipped(g, () -> {
            tabs.forEach(tab -> tab.setVisible(true));
            // Sophisticated draws closed tabs 11 deep so the native screen's frame covers their inner edge; the panel
            // paints this after its own frame, where that depth hid every category behind it.
            g.pose().pushPose();
            g.pose().translate(0.0F, 0.0F, FRAME_CLEARANCE);
            control.render(g, inside ? mouseX : -10000, inside ? mouseY : -10000, partialTick);
            g.pose().popPose();
            tabs.forEach(tab -> tab.setVisible(inside));
        });
        if (contentHeight > bounds.height()) {
            int thumb = Math.max(8, bounds.height() * bounds.height() / contentHeight);
            int top = bounds.y() + (bounds.height() - thumb) * scroll / (contentHeight - bounds.height());
            g.fill(bounds.right() - 2, bounds.y(), bounds.right(), bounds.bottom(), theme.border());
            g.fill(bounds.right() - 2, top, bounds.right(), top + thumb, theme.borderHover());
        }
    }

    /** Runs a mouse dispatch with the categories visible only when the point is over the dock. */
    boolean routeInput(SettingsTabControl<?, ?> control, double x, double y, BooleanSupplier dispatch) {
        if (bounds == null) {
            return dispatch.getAsBoolean();
        }
        return TabControllerViewport.dispatchWithVisibility(tabs(control), bounds.contains(x, y), dispatch);
    }
}
