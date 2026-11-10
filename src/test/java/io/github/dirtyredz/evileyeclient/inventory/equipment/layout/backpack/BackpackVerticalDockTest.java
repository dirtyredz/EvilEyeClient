package io.github.dirtyredz.evileyeclient.inventory.equipment.layout.backpack;

import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentLayout.Rect;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentStorageLayout;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentTab;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.PanelActionLayout;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BackpackVerticalDockTest {
    private static final int[] HEIGHTS = {236, 264, 360, 540};
    private static final int[] COUNTS = {0, 1, 3, 5, 7, 9, 100};
    /** The first upgrade slot's top since 0.15.6; 0.15.9 moves the settings button away without moving the column. */
    private static final int UPGRADE_TOP = 50;

    @Test
    void fullHeightColumnKeepsControlsAndSlotOutlinesDisjointOnEveryPage() {
        for (int height : HEIGHTS) {
            for (int count : COUNTS) {
                BackpackControlsLayout dock = new BackpackControlsLayout(340, height, count);
                assertEquals(UPGRADE_TOP, dock.dock().y(), "the dock starts at the first slot");
                assertEquals(height - PanelActionLayout.MARGIN, dock.dock().bottom());
                int seen = 0;
                for (int page = 0; page < dock.pages(); page++) {
                    List<Rect> visible = new ArrayList<>();
                    if (dock.previous() != null) {
                        visible.add(dock.previous());
                        visible.add(dock.next());
                    }
                    for (int slot = 0; slot < count; slot++) {
                        Rect cell = dock.slotCell(slot, page);
                        if (cell == null) continue;
                        seen++;
                        visible.add(cell);
                        assertEquals(BackpackControlsLayout.X, cell.x());
                        visible.add(dock.toggle(slot, page));
                        visible.add(dock.launcher(slot, page));
                    }
                    Rect rail = dock.rail(284);
                    assertNotNull(rail, "the action rail keeps its place beside the dock");
                    visible.add(rail);
                    visible.add(PanelActionLayout.trash(340, height));
                    visible.add(dock.settings());
                    Rect scrollbar = EquipmentStorageLayout.of(1000, height, 500).scrollbar();
                    visible.add(scrollbar);
                    for (int i = 0; i < visible.size(); i++) {
                        Rect r = visible.get(i);
                        assertTrue(r.x() > 0 && r.right() < 340, r.toString());
                        assertTrue(r.y() > EquipmentTab.FRAME_TOP && r.bottom() < height, r.toString());
                        for (int j = i + 1; j < visible.size(); j++) {
                            assertFalse(r.intersects(visible.get(j)), r + " overlaps " + visible.get(j));
                        }
                    }
                }
                assertEquals(count, seen);
                assertEquals(0, dock.clampPage(-1));
                assertEquals(dock.pages() - 1, dock.clampPage(999));
                assertNull(dock.slotCell(count, 0));
                assertNull(dock.slotCell(-1, 0));
            }
        }
    }

    /** 0.15.5 stacked slot, switch and launcher per upgrade (60 px apart), leaving an empty slot stranded below the rest. */
    @Test
    void upgradeSlotsAreOneContiguousColumnFromTheTopEmptySlotsIncluded() {
        for (int height : HEIGHTS) {
            for (int count : COUNTS) {
                BackpackControlsLayout dock = new BackpackControlsLayout(340, height, count);
                for (int page = 0; page < dock.pages(); page++) {
                    Rect settings = dock.settings();
                    Rect block = dock.slotBlock(page);
                    int shown = dock.visibleSlots(page);
                    if (shown == 0) {
                        assertNull(block);
                        continue;
                    }
                    Rect previous = null;
                    int cells = 0;
                    for (int slot = 0; slot < count; slot++) {
                        Rect cell = dock.slotCell(slot, page);
                        if (cell == null) continue;
                        cells++;
                        if (previous == null) {
                            assertEquals(UPGRADE_TOP, cell.y(), "the column's first slot has not moved since 0.15.8");
                        } else {
                            assertEquals(previous.bottom(), cell.y(), "slot " + slot + " touches the one above (no gap, no controls between)");
                        }
                        assertEquals(BackpackControlsLayout.SIZE, cell.height());
                        previous = cell;
                    }
                    assertEquals(shown, cells);
                    assertEquals(BackpackControlsLayout.SIZE, block.width());
                    assertEquals(shown * BackpackControlsLayout.SIZE, block.height(), "one block covers every cell, empty ones too");
                    assertEquals(dock.slotCell(page * dock.rows(), page).y(), block.y());
                    if (dock.previous() != null) {
                        assertTrue(previous.bottom() < dock.previous().y(), "slots stay clear of the pager");
                    }
                }
            }
        }
    }

    /** A backpack whose slots fit shows all of them on one page, so no empty slot is pushed away or stranded. */
    @Test
    void aBackpackThatFitsShowsAllItsSlotsWithoutAPager() {
        for (int height : HEIGHTS) {
            BackpackControlsLayout dock = new BackpackControlsLayout(340, height, 5);
            assertEquals(1, dock.pages());
            assertEquals(5, dock.visibleSlots(0));
            assertNull(dock.previous());
        }
    }

    @Test
    void eachEnableSwitchAndLauncherSitBesideTheirOwnSlotNotInARowOfTheirOwn() {
        for (int height : HEIGHTS) {
            for (int count : COUNTS) {
                BackpackControlsLayout dock = new BackpackControlsLayout(340, height, count);
                for (int page = 0; page < dock.pages(); page++) {
                    for (int slot = 0; slot < count; slot++) {
                        Rect cell = dock.slotCell(slot, page);
                        if (cell == null) continue;
                        Rect toggle = dock.toggle(slot, page);
                        Rect launcher = dock.launcher(slot, page);
                        assertEquals(BackpackControlsLayout.SWITCH_WIDTH, toggle.width());
                        assertEquals(BackpackControlsLayout.SWITCH_HEIGHT, toggle.height());
                        assertEquals(cell.right(), toggle.x(), "the switch is attached to the slot's right edge");
                        assertEquals(cell.right(), launcher.x());
                        assertTrue(toggle.y() >= cell.y() && toggle.bottom() <= cell.bottom(), "within the slot's own row");
                        assertTrue(launcher.width() > 0 && launcher.height() > 0);
                        assertTrue(launcher.y() >= toggle.bottom() && launcher.bottom() <= cell.bottom());
                        assertFalse(toggle.intersects(launcher));
                    }
                }
            }
        }
    }

    /** 0.15.5's settings button was laid out (18 x 18, inside the frame) but its dark glyph vanished on the dark face. */
    @Test
    void theSettingsButtonIsInsideThePanelWithARealSize() {
        for (int height : HEIGHTS) {
            BackpackControlsLayout dock = new BackpackControlsLayout(340, height, 7);
            Rect settings = dock.settings();
            assertEquals(18, settings.width());
            assertEquals(18, settings.height());
            assertTrue(settings.x() > 0 && settings.right() < 340);
            assertTrue(settings.y() > EquipmentTab.FRAME_TOP && settings.bottom() < height);
        }
    }

    @Test
    void theSlotColumnKeepsAClearGapFromTheScrollbarAndTheRail() {
        for (int height : HEIGHTS) {
            Rect scrollbar = EquipmentStorageLayout.of(1000, height, 500).scrollbar();
            assertNotNull(scrollbar);
            BackpackControlsLayout dock = new BackpackControlsLayout(340, height, 7);
            Rect block = dock.slotBlock(0);
            assertTrue(block.x() - scrollbar.right() >= 4, "slot block starts " + (block.x() - scrollbar.right()) + " px right of the scrollbar");
            assertTrue(dock.dock().x() - scrollbar.right() >= 4, "the outline column too");
            assertEquals(scrollbar.right() + BackpackControlsLayout.SCROLLBAR_GAP + 1, block.x());
            Rect rail = dock.rail(EquipmentStorageLayout.of(340, height, 500).contentRight());
            assertNotNull(rail);
            assertTrue(rail.x() - dock.dock().right() >= 4, "the rail keeps 4 px from the strip");
            assertTrue(rail.right() < 340);
        }
    }

    /** 0.15.8 put the button above the column, higher than the grid; the owner wants it left of the grid, level with its top. */
    @Test
    void theSettingsButtonSitsLeftOfTheStorageGridLevelWithItsTop() {
        for (int height : HEIGHTS) {
            for (int count : COUNTS) {
                BackpackControlsLayout dock = new BackpackControlsLayout(340, height, count);
                Rect settings = dock.settings();
                EquipmentStorageLayout storage = EquipmentStorageLayout.of(1000, height, 100);
                assertEquals(storage.cell(0, 0).y(), settings.y(), "top level with the storage grid's top");
                assertTrue(settings.right() < storage.cell(0, 0).x(), "left of the grid");
                assertTrue(settings.x() >= 1 && settings.y() > EquipmentTab.FRAME_TOP && settings.bottom() < height);
                assertFalse(settings.intersects(dock.dock()));
                assertTrue(dock.reserved().contains(settings), "EMI etc. keep off it");
            }
        }
    }

    @Test
    void tallerPanelsFitMoreUpgrades() {
        assertTrue(new BackpackControlsLayout(340, 540, 100).pages()
                < new BackpackControlsLayout(340, 236, 100).pages());
    }

    @Test
    void resizingClampsThePageAndOffPageSlotsAreUnreachable() {
        BackpackControlsLayout dock = new BackpackControlsLayout(340, 236, 20);
        assertTrue(dock.pages() > 1);
        assertNull(dock.slotCell(dock.rows(), 0));
        assertEquals(0, dock.row(dock.rows(), 1));
        assertEquals(dock.slotCell(0, 0), dock.slotCell(dock.rows(), 1));
        BackpackControlsLayout taller = new BackpackControlsLayout(340, 540, 20);
        assertEquals(taller.pages() - 1, taller.clampPage(dock.pages() - 1));
        assertNull(new BackpackControlsLayout(340, 236, 0).previous());
        assertNull(new BackpackControlsLayout(340, 236, 1).next());
    }
}
