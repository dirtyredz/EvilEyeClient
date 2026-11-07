package io.github.dirtyredz.evileyeclient.inventory.actionrail.obstacles;

import io.github.dirtyredz.evileyeclient.hud.effects.ScreenEffects;
import io.github.dirtyredz.evileyeclient.inventory.equipment.EquipmentView;
import io.github.dirtyredz.evileyeclient.inventory.sidebar.InventorySidebar;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.world.inventory.Slot;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * The one place that gathers what already occupies a container screen's margins: other mods' visible child widgets,
 * the effect widgets and the inventory sidebar (and, when asked, the active slots). Everything that places its own
 * controls beside a panel (the action rail, the storage tabs) and the recipe-viewer exclusion lists read it.
 */
public final class ScreenObstacles {
    /**
     * Marks a widget that is placed after the action rail and around it, so the rail must never treat it as an
     * obstacle. This is the one-way rule: the rail is placed first and knows nothing about those widgets.
     */
    public interface PlacedAfterRail {
    }

    private ScreenObstacles() {
    }

    /** Effect widgets and sidebar buttons on {@code screen}: the fixed areas every viewer and placer must avoid. */
    public static List<Rect2i> fixedAreas(Screen screen) {
        List<Rect2i> out = new ArrayList<>(ScreenEffects.areas(screen));
        out.addAll(InventorySidebar.areas(screen));
        return out;
    }

    /**
     * Obstacles on {@code screen}: visible child widgets other than {@code own} and {@link PlacedAfterRail} ones,
     * {@link #fixedAreas}, the panel's own control reservations ({@code EquipmentView.reservations}: the Backpack tab's
 * dock and open upgrade tab, which are not vanilla widgets) and with {@code includeSlots} the active slots (one pixel
 * border included).
     */
    public static List<Rect2i> of(AbstractContainerScreen<?> screen, Collection<? extends AbstractWidget> own, boolean includeSlots) {
        List<Rect2i> out = new ArrayList<>();
        if (includeSlots) {
            for (Slot slot : screen.getMenu().slots) {
                if (slot.isActive()) {
                    out.add(new Rect2i(screen.getGuiLeft() + slot.x - 1, screen.getGuiTop() + slot.y - 1, 18, 18));
                }
            }
        }
        for (var child : screen.children()) {
            if (child instanceof AbstractWidget widget && widget.visible && !own.contains(widget)
                    && !(widget instanceof PlacedAfterRail)) {
                out.add(new Rect2i(widget.getX(), widget.getY(), widget.getWidth(), widget.getHeight()));
            }
        }
        out.addAll(fixedAreas(screen));
        EquipmentView view = EquipmentView.of(screen);
        if (view != null) {
            out.addAll(view.reservations());
        }
        return out;
    }
}
