package io.github.dirtyredz.evileyeclient.inventory.equipment.layout.backpack;

import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentLayout.Rect;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentTab;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.PanelActionLayout;
import io.github.dirtyredz.evileyeclient.inventory.equipment.slotgrid.SlotGroup;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BackpackVerticalDockTest {
    private static final int[] HEIGHTS = {236, 264, 360, 540};
    private static final int[] COUNTS = {0, 1, 3, 5, 7, 9, 100};

    @Test
    void fullHeightColumnKeepsControlsAndSlotOutlinesDisjointOnEveryPage() {
        for (int height : HEIGHTS) {
            for (int count : COUNTS) {
                BackpackControlsLayout dock = new BackpackControlsLayout(340, height, count);
                assertEquals(EquipmentTab.FRAME_TOP + 4, dock.dock().y());
                assertEquals(height - PanelActionLayout.MARGIN, dock.dock().bottom());
                int seen = 0;
                for (int page = 0; page < dock.pages(); page++) {
                    List<Rect> visible = new ArrayList<>();
                    visible.add(dock.settings());
                    if (dock.previous() != null) {
                        visible.add(dock.previous());
                        visible.add(dock.next());
                    }
                    for (int slot = 0; slot < count; slot++) {
                        Rect cell = dock.slotCell(slot, page);
                        if (cell == null) continue;
                        seen++;
                        visible.add(cell);
                        assertEquals(dock.settings().x(), cell.x());
                        visible.add(dock.toggle(slot, page));
                        visible.add(dock.launcher(slot, page));
                    }
                    Rect rail = dock.rail(284);
                    assertNotNull(rail, "the action rail keeps its place beside the dock");
                    visible.add(rail);
                    visible.add(PanelActionLayout.trash(340, height));
                    for (int i = 0; i < visible.size(); i++) {
                        Rect r = visible.get(i);
                        assertTrue(r.x() >= BackpackControlsLayout.X - 1 && r.right() < 340, r.toString());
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
                    SlotGroup block = dock.slotBlock(page);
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
                            assertEquals(settings.bottom() + 4, cell.y(), "the column starts right under the settings button");
                        } else {
                            assertEquals(previous.bottom(), cell.y(), "slot " + slot + " touches the one above (no gap, no controls between)");
                        }
                        assertEquals(BackpackControlsLayout.SIZE, cell.height());
                        previous = cell;
                    }
                    assertEquals(shown, cells);
                    assertEquals(1, block.columns());
                    assertEquals(shown, block.rows(), "one block paints every cell, empty ones too");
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
            assertTrue(dock.dock().y() <= settings.y(), "it is the top of the dock");
            assertEquals(settings.x(), dock.slotCell(0, 0).x(), "and lines up with the slot column");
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
