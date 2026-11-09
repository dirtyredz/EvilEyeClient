package io.github.dirtyredz.evileyeclient.inventory.equipment.layout.backpack;

import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentTab;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.PanelActionLayout;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentLayout.Rect;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentTab;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.PanelActionLayout;
import io.github.dirtyredz.evileyeclient.inventory.equipment.slotgrid.SlotGroup;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentTab;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.PanelActionLayout;
import org.junit.jupiter.api.Test;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentTab;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.PanelActionLayout;
import java.util.ArrayList;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentTab;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.PanelActionLayout;
import java.util.List;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentTab;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.PanelActionLayout;
import static org.junit.jupiter.api.Assertions.*;

class BackpackVerticalDockTest {
    @Test
    void fullHeightColumnKeepsControlsAndSlotOutlinesDisjointOnEveryPage() {
        for (int height : new int[]{236, 264, 360, 540}) {
            for (int count : new int[]{0, 1, 3, 7, 9, 100}) {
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
                        assertEquals(dock.settings().x(), cell.x());
                        assertEquals(cell.x(), dock.launcher(slot, page).x());
                        visible.add(new SlotGroup(cell.x(), cell.y(), 1, 1, slot).border());
                        visible.add(dock.toggle(slot, page));
                        visible.add(dock.launcher(slot, page));
                    }
                    Rect rail = dock.rail(284);
                    assertNotNull(rail);
                    visible.add(rail);
                    visible.add(PanelActionLayout.trash(340, height));
                    for (int i = 0; i < visible.size(); i++) {
                        Rect r = visible.get(i);
                        assertTrue(r.x() >= 288 && r.right() < 340);
                        assertTrue(r.y() > EquipmentTab.FRAME_TOP && r.bottom() < height);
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

    @Test
    void tallerPanelsFitMoreUpgrades() {
        assertTrue(new BackpackControlsLayout(340, 540, 100).pages()
                < new BackpackControlsLayout(340, 236, 100).pages());
    }

    @Test
    void resizingClampsThePageAndOffPageSlotsAreUnreachable() {
        BackpackControlsLayout dock = new BackpackControlsLayout(340, 236, 9);
        assertNull(dock.slotCell(dock.rows(), 0));
        assertEquals(0, dock.row(dock.rows(), 1));
        assertEquals(dock.slotCell(0, 0), dock.slotCell(dock.rows(), 1));
        BackpackControlsLayout taller = new BackpackControlsLayout(340, 540, 9);
        assertEquals(taller.pages() - 1, taller.clampPage(dock.pages() - 1));
        assertNull(new BackpackControlsLayout(340, 236, 0).previous());
        assertNull(new BackpackControlsLayout(340, 236, 1).next());
    }
}
