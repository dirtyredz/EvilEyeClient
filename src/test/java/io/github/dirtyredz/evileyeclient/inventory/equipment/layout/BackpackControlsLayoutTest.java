package io.github.dirtyredz.evileyeclient.inventory.equipment.layout;

import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.BackpackControlsLayout.Viewport;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentLayout.Rect;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The Backpack tab's dock, rail column and upgrade-tab viewport. */
class BackpackControlsLayoutTest {
    private static final int INVENTORY_RIGHT = EquipmentStorageLayout.GRID_X + EquipmentStorageLayout.COLUMNS * EquipmentStorageLayout.SLOT;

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
    void everyControlStaysRightOfTheInventoryInsideTheFrameWhateverTheBackpack() {
        for (int capacity : new int[]{27, 54, 81, 120}) {
            for (int upgrades : new int[]{0, 1, 3, 7, 9}) {
                for (int[] screen : new int[][]{{363, 272}, {427, 240}, {640, 360}, {960, 540}}) {
                    BackpackControlsLayout dock = dock(screen[0], screen[1], capacity, upgrades);
                    for (Rect control : controls(dock)) {
                        assertTrue(control.x() >= INVENTORY_RIGHT + 4, control + " is right of the player inventory");
                        assertTrue(inside(frameInterior(dock), control), control + " is inside the frame");
                        assertTrue(control.y() >= dock.height() - 100, control + " is beside the inventory block");
                    }
                }
            }
        }
    }

    @Test
    void theTrashButtonKeepsItsCornerAndClearance() {
        BackpackControlsLayout dock = dock(363, 272, 27, 9);
        Rect trash = PanelActionLayout.trash(dock.width(), dock.height());
        Rect clearance = new Rect(trash.x() - 2, trash.y() - 2, trash.width() + 4, trash.height() + 4);
        for (Rect control : controls(dock)) {
            assertFalse(control.intersects(clearance), control + " stays clear of the trash button");
        }
        for (Rect reserved : dock.reserved()) {
            assertFalse(reserved.intersects(trash), reserved + " never reserves the trash corner");
        }
    }

    @Test
    void zeroOneAndManyUpgradesPageThreeRowsAtATime() {
        assertEquals(1, dock(363, 272, 27, 0).pages());
        assertEquals(1, dock(363, 272, 27, 3).pages());
        BackpackControlsLayout many = dock(363, 272, 27, 7);
        assertEquals(3, many.pages());
        assertNull(dock(363, 272, 27, 3).previous(), "no arrows on one page");
        assertNotNull(many.previous());
        assertEquals(0, many.row(0, 0));
        assertEquals(-1, many.row(3, 0), "the fourth upgrade is on the next page");
        assertEquals(0, many.row(3, 1));
        assertEquals(0, many.row(6, 2));
        assertEquals(-1, many.row(7, 2), "no row past the installed slots");
        assertNull(many.slotCell(4, 0));
        assertEquals(2, many.clampPage(99));
        assertEquals(0, many.clampPage(-1));
        assertEquals(many.slotCell(0, 0).y(), many.slotCell(3, 1).y(), "rows line up with the inventory rows");
        assertEquals(many.height() - 82, many.slotCell(0, 0).y());
    }

    @Test
    void eachRowPairsItsSwitchSlotAndLauncherWithoutOverlap() {
        BackpackControlsLayout dock = dock(363, 272, 27, 3);
        for (int slot = 0; slot < 3; slot++) {
            Rect toggle = dock.toggle(slot, 0), cell = dock.slotCell(slot, 0), launcher = dock.launcher(slot, 0);
            assertFalse(toggle.intersects(cell));
            assertFalse(cell.intersects(launcher));
            assertTrue(toggle.right() <= cell.x() && cell.right() <= launcher.x(), "switch, slot, launcher left to right");
            assertTrue(toggle.y() > cell.y() && toggle.bottom() < cell.bottom(), "the switch is centred on its row");
        }
        assertTrue(dock.settings().bottom() <= dock.slotCell(0, 0).y(), "settings is pinned above the rows");
    }

    @Test
    void theRailEndsAboveTheDockAndNeverEscapes() {
        EquipmentStorageLayout panel = EquipmentStorageLayout.of(363, 272, 27);
        BackpackControlsLayout dock = new BackpackControlsLayout(panel.width(), panel.height(), 7);
        Rect rail = dock.rail(panel.contentRight());
        assertNotNull(rail);
        assertTrue(rail.bottom() <= dock.settings().y() - 4, "rail stops above the dock");
        for (Rect reserved : dock.reserved()) {
            assertFalse(rail.intersects(reserved));
        }
        assertTrue(rail.height() >= 3 * 18 + 2 * 2, "room for sort and both transfers");
        assertNull(new BackpackControlsLayout(panel.width(), 120, 1).rail(panel.contentRight()), "no room: null, never outside");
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
            assertFalse(widest.covers(control));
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
