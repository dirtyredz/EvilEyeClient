package io.github.dirtyredz.evileyeclient.inventory.equipment;

import io.github.dirtyredz.evileyeclient.inventory.equipment.menu.EquipmentInteractionPolicy;
import io.github.dirtyredz.evileyeclient.inventory.equipment.menu.EquipmentInteractionPolicy.Kind;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.world.inventory.Slot;

import java.util.Arrays;

/**
 * What other features need to know about an open panel screen (equipment or a storage tab): its bounds, which menu
 * indices input may reach, which may be automatic gesture targets, whether a modal editor holds input, and the column
 * inside the panel where the action rail goes (screens that leave their right edge free). The screen
 * keeps it current; the sidebar, gestures, effect widgets, storage tabs and recipe viewers read it through
 * {@link #of(Screen)}.
 */
public final class EquipmentView {
    private Rect2i bounds = new Rect2i(0, 0, 0, 0);
    private Kind[] kinds = new Kind[0];
    private boolean[] onScreen = new boolean[0];
    private boolean modal;
    private Rect2i actionArea;

    /** A panel screen (the equipment screen or a storage tab) that keeps a view current. */
    public interface Holder {
        EquipmentView equipmentView();
    }

    /** The view of {@code screen}, or {@code null} when it is not a panel screen. */
    public static EquipmentView of(Screen screen) {
        return screen instanceof Holder holder ? holder.equipmentView() : null;
    }

    public void update(Rect2i bounds, Kind[] kinds, boolean[] onScreen, boolean modal) {
        this.bounds = bounds;
        this.kinds = kinds.clone();
        this.onScreen = onScreen.clone();
        this.modal = modal;
    }

    public void setModal(boolean modal) {
        this.modal = modal;
    }

    /** The action rail's column inside the panel (screen coordinates), or null to place the rail outside as on any screen. */
    public void setActionArea(Rect2i area) {
        this.actionArea = area;
    }

    public Rect2i actionArea() {
        return actionArea;
    }

    public Rect2i bounds() {
        return bounds;
    }

    public boolean modal() {
        return modal;
    }

    public boolean interactable(Slot slot) {
        int i = slot.index;
        return i >= 0 && i < kinds.length && EquipmentInteractionPolicy.interactable(kinds[i], onScreen[i], modal);
    }

    public boolean automaticTarget(Slot slot) {
        int i = slot.index;
        return i >= 0 && i < kinds.length && EquipmentInteractionPolicy.automaticTarget(kinds[i]);
    }

    public Kind kind(Slot slot) {
        int i = slot.index;
        return i >= 0 && i < kinds.length ? kinds[i] : Kind.PLACEHOLDER;
    }

    @Override
    public String toString() {
        return "EquipmentView" + Arrays.toString(kinds);
    }
}
