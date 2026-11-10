package io.github.dirtyredz.evileyeclient.inventory.equipment.layout.backpack;

import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentStorageLayout;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentTab;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.backpack.BackpackControlsLayout.Viewport;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentStorageLayout;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentTab;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentLayout.Rect;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentStorageLayout;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentTab;
import org.junit.jupiter.api.Test;

import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentStorageLayout;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentTab;
import java.util.ArrayList;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentStorageLayout;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentTab;
import java.util.List;

import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentStorageLayout;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentTab;
import static org.junit.jupiter.api.Assertions.assertEquals;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentStorageLayout;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentTab;
import static org.junit.jupiter.api.Assertions.assertFalse;


import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentStorageLayout;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentTab;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The Backpack tab's dock, rail column and upgrade-tab viewport. */
class BackpackControlsLayoutTest {

    private static BackpackControlsLayout dock(int screenWidth, int screenHeight, int capacity, int upgrades) {
        EquipmentStorageLayout panel = EquipmentStorageLayout.of(screenWidth, screenHeight, capacity);
        return new BackpackControlsLayout(panel.width(), panel.height(), upgrades);
    }

    private static Rect frameInterior(BackpackControlsLayout dock) {
        return new Rect(1, EquipmentTab.FRAME_TOP + 1, dock.width() - 2, dock.height() - EquipmentTab.FRAME_TOP - 2);
    }

    private static boolean inside(Rect outer, Rect inner) {
        return inner.x() >= outer.x() && inner.y() >= outer.y() && inner.right() <= outer.right() && inner.bottom() <= outer.bottom();
    }

    /** Every dock control on every page of {@code dock}. */
    private static List<Rect> controls(BackpackControlsLayout dock) {
        List<Rect> out = new ArrayList<>();
        out.add(dock.settings());
        for (int page = 0; page < dock.pages(); page++) {
            for (int slot = 0; slot < dock.upgradeSlots(); slot++) {
                if (dock.row(slot, page) >= 0) {
                    out.add(dock.slotCell(slot, page));
                    out.add(dock.launcher(slot, page));
                    out.add(dock.toggle(slot, page));
                }
            }
        }
        if (dock.pages() > 1) {
            out.add(dock.previous());
            out.add(dock.next());
        }
        return out;
    }

    @Test
    void anOpenTabOpensInwardOverThePlayerModelThenTheGrid() {
        BackpackControlsLayout dock = dock(363, 272, 27, 3);
        Viewport small = dock.viewport(66, 142, 0);
        assertEquals(0, small.maxScroll(), "the crafting tab fits");
        assertTrue(inside(frameInterior(dock), small.clip()));
        assertTrue(small.clip().right() <= EquipmentStorageLayout.GRID_X, "a narrow tab covers only the model column");
        assertFalse(small.covers(new Rect(EquipmentStorageLayout.GRID_X, EquipmentStorageLayout.GRID_Y, 18, 18)));
        Viewport wide = dock.viewport(180, 100, 0);
        assertTrue(wide.covers(new Rect(EquipmentStorageLayout.GRID_X, EquipmentStorageLayout.GRID_Y, 18, 18)), "a wide tab covers grid cells");
        Viewport widest = dock.viewport(1000, 100, 0);
        assertTrue(widest.clip().right() <= BackpackControlsLayout.X - 4, "never over the dock");
        for (Rect control : controls(dock)) {
            if (control.equals(dock.settings())) {
                assertTrue(widest.covers(control), "an open tab hides the settings button (the screen hides it too)");
            } else {
                assertFalse(widest.covers(control));
            }
        }
    }

    @Test
    void anOversizedTabScrollsInsideTheFrameAndOnlyWhollyVisibleSlotsCount() {
        BackpackControlsLayout dock = dock(363, 272, 27, 3);
        Viewport top = dock.viewport(100, 500, 0);
        assertTrue(top.maxScroll() > 0);
        assertEquals(top.clip().y(), top.tabY());
        Viewport scrolled = dock.viewport(100, 500, 40);
        assertEquals(40, scrolled.scroll());
        assertEquals(top.tabY() - 40, scrolled.tabY());
        assertEquals(top.clip(), scrolled.clip(), "the visible part never moves");
        assertEquals(top.maxScroll(), dock.viewport(100, 500, 9999).scroll(), "scroll clamps");
        assertEquals(0, dock.viewport(100, 500, -5).scroll());
        assertTrue(inside(frameInterior(dock), top.clip()));
        Rect clip = top.clip();
        assertTrue(top.shows(new Rect(clip.x(), clip.y(), 18, 18)));
        assertFalse(top.shows(new Rect(clip.x(), clip.y() - 1, 18, 18)), "a slot cut by the top edge is not shown");
        assertFalse(top.shows(new Rect(clip.x(), clip.bottom() - 17, 18, 18)), "a slot cut by the bottom edge is not shown");
        assertTrue(top.covers(new Rect(clip.x(), clip.bottom() - 17, 18, 18)), "but it is covered");
        assertEquals(BackpackControlsLayout.TAB_EDGE, top.tabX() - clip.x(), "the attached edge stays inside the clip");
    }

    @Test
    void noOpenTabCoversNothing() {
        Viewport none = dock(363, 272, 27, 3).viewport(0, 0, 0);
        assertFalse(none.covers(new Rect(EquipmentStorageLayout.GRID_X, EquipmentStorageLayout.GRID_Y, 18, 18)));
        assertEquals(0, none.maxScroll());
    }
}
