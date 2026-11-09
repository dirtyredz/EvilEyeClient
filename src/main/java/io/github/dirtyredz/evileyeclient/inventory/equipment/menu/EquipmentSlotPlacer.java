package io.github.dirtyredz.evileyeclient.inventory.equipment.menu;

import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentGridLayout;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentLayout.Rect;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentTab;
import io.github.dirtyredz.evileyeclient.inventory.equipment.menu.EquipmentInteractionPolicy.Kind;
import io.github.dirtyredz.evileyeclient.inventory.equipment.mixin.SlotPositionAccess;
import net.minecraft.world.inventory.Slot;

import java.util.List;

/**
 * Puts the menu's own slots where the equipment panel draws them. Slots the tab does not show leave the panel
 * entirely; the result says which menu indices ended up on screen and what kind each one is.
 */
public final class EquipmentSlotPlacer {
    private static final int OFF_PANEL = -10000;

    private EquipmentSlotPlacer() {
    }

    /** What {@link #relocate} decided: the kind of every menu index and whether it is on screen. */
    public record Placement(Kind[] kinds, boolean[] onScreen) {
    }

    /**
     * Moves every slot of {@code slots}: fixed slots to their cells, then the visible page of {@code shownCurios}
     * into the curio grid, everything else off the panel.
     */
    public static Placement relocate(List<Slot> slots, EquipmentGridLayout grid, EquipmentTab tab, int page,
                                     EquipmentDescription description, List<EquipmentDescription.Curio> shownCurios) {
        Kind[] kinds = new Kind[slots.size()];
        boolean[] onScreen = new boolean[slots.size()];
        for (int i = 0; i < slots.size(); i++) {
            kinds[i] = EquipmentInteractionPolicy.fixedKind(i);
            Rect r = grid.fixed(i, tab);
            if (r != null) {
                move(slots.get(i), r);
                onScreen[i] = true;
            } else {
                moveOff(slots.get(i));
            }
        }
        for (EquipmentDescription.Curio curio : description.curios()) {
            if (curio.menuIndex() < kinds.length) {
                kinds[curio.menuIndex()] = curio.placeholder() ? Kind.PLACEHOLDER : curio.cosmetic() ? Kind.COSMETIC_CURIO : Kind.CURIO;
            }
        }
        if (tab != EquipmentTab.INFO) {
            int capacity = grid.capacity();
            for (int i = page * capacity; i < Math.min(shownCurios.size(), (page + 1) * capacity); i++) {
                place(slots, onScreen, shownCurios.get(i).menuIndex(), grid.cell(i - page * capacity));
            }
        }
        return new Placement(kinds, onScreen);
    }

    private static void place(List<Slot> slots, boolean[] onScreen, int menuIndex, Rect r) {
        if (menuIndex >= 0 && menuIndex < slots.size()) {
            move(slots.get(menuIndex), r);
            onScreen[menuIndex] = true;
        }
    }

    /** Puts {@code slot} so its item draws inside {@code frame} (panel-relative). */
    public static void move(Slot slot, Rect frame) {
        ((SlotPositionAccess) slot).evileye$setX(frame.x() + 1);
        ((SlotPositionAccess) slot).evileye$setY(frame.y() + 1);
    }

    /** Puts {@code slot} into {@code cell}, or off the panel when null; true when it is on the panel. */
    public static boolean put(Slot slot, Rect cell) {
        if (cell == null) {
            moveOff(slot);
            return false;
        }
        move(slot, cell);
        return true;
    }

    /** Takes {@code slot} off the panel: never drawn, hovered or clicked. */
    public static void moveOff(Slot slot) {
        ((SlotPositionAccess) slot).evileye$setX(OFF_PANEL);
        ((SlotPositionAccess) slot).evileye$setY(OFF_PANEL);
    }
}
