package io.github.dirtyredz.evileyeclient.integration.storage.sophisticated.panel;

import io.github.dirtyredz.evileyeclient.integration.storage.sophisticated.mixin.SettingsTabBaseAccess;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.renderer.Rect2i;
import net.p3pp3rf1y.sophisticatedcore.client.gui.SettingsTabBase;
import net.p3pp3rf1y.sophisticatedcore.client.gui.SettingsTabControl;
import net.p3pp3rf1y.sophisticatedcore.client.gui.Tab;
import net.p3pp3rf1y.sophisticatedcore.client.gui.controls.WidgetBase;
import net.p3pp3rf1y.sophisticatedcore.client.gui.utils.Position;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.BooleanSupplier;

/**
 * The mechanics both Sophisticated tab hosts share: a native tab controller drawn through a clip, its tabs moved by
 * hand, and mouse dispatches scoped by tab visibility. {@link BackpackUpgradeViewport} (one open upgrade tab) and
 * {@link SettingsDockViewport} (the settings categories) decide where things go and what is visible; this class owns
 * the how.
 *
 * <p>Moving a native tab moves its current child widgets, but a closed tab's hideable widgets are not children, so they
 * are shifted by hand ({@link #moveControl}, {@link #moveTab}). A hidden tab is neither drawn, hovered nor clicked, which
 * is how a point outside the clip is kept from reaching a tab ({@link #dispatchWithVisibility}).
 */
final class TabControllerViewport {
    private Rect2i clip;

    /** Sets the visible region (screen coordinates), or null when nothing is shown. */
    void clip(Rect2i clip) {
        this.clip = clip;
    }

    /** The visible region (screen coordinates), or null. */
    Rect2i clip() {
        return clip;
    }

    /** True when ({@code x}, {@code y}) (screen) is inside the clip. */
    boolean inClip(double x, double y) {
        return clip != null && clip.contains((int) Math.floor(x), (int) Math.floor(y));
    }

    /** Runs {@code draw} under the clip's scissor; nothing when there is no clip. */
    void renderClipped(GuiGraphics g, Runnable draw) {
        if (clip == null) {
            return;
        }
        g.enableScissor(clip.getX(), clip.getY(), clip.getX() + clip.getWidth(), clip.getY() + clip.getHeight());
        draw.run();
        g.disableScissor();
    }

    /** Runs one dispatch with {@code tabs} set to {@code visible}, then shows them again. */
    static boolean dispatchWithVisibility(Collection<? extends Tab> tabs, boolean visible, BooleanSupplier dispatch) {
        tabs.forEach(tab -> tab.setVisible(visible));
        try {
            return dispatch.getAsBoolean();
        } finally {
            tabs.forEach(tab -> tab.setVisible(true));
        }
    }

    /** Moves the controller (its children shift with it; closed tabs' hideable widgets are shifted by hand). */
    static void moveControl(SettingsTabControl<?, ?> control, int x, int y) {
        int dx = x - control.getX();
        int dy = y - control.getY();
        if (dx == 0 && dy == 0) {
            return;
        }
        List<WidgetBase> detached = new ArrayList<>();
        for (GuiEventListener child : control.children()) {
            if (child instanceof Tab tab) {
                detached.addAll(detachedWidgets(tab));
            }
        }
        control.setPosition(new Position(x, y));
        shift(detached, dx, dy);
    }

    /** Moves one tab to ({@code x}, {@code y}) with every widget it owns, open or closed. */
    static void moveTab(Tab tab, int x, int y) {
        int dx = x - tab.getX();
        int dy = y - tab.getY();
        if (dx == 0 && dy == 0) {
            return;
        }
        List<WidgetBase> detached = detachedWidgets(tab);
        tab.setPosition(new Position(x, y));
        shift(detached, dx, dy);
    }

    /** A settings tab's hideable widgets that are not its children right now (all of them while it is closed). */
    private static List<WidgetBase> detachedWidgets(Tab tab) {
        if (!(tab instanceof SettingsTabBase<?>)) {
            return List.of();
        }
        List<WidgetBase> out = new ArrayList<>();
        List<? extends GuiEventListener> children = tab.children();
        for (WidgetBase widget : ((SettingsTabBaseAccess) (Object) tab).evileye$hideableChildren()) {
            if (!children.contains(widget)) {
                out.add(widget);
            }
        }
        return out;
    }

    private static void shift(List<WidgetBase> widgets, int dx, int dy) {
        for (WidgetBase widget : widgets) {
            widget.setPosition(new Position(widget.getX() + dx, widget.getY() + dy));
        }
    }
}
