package io.github.dirtyredz.evileyeclient.inventory.storagetabs;

import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentLayout.Rect;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The tab row sits flush right above the panel, falls back below it, and is never shown partly or on top of anything. */
class StorageTabLayoutTest {
    private static final Rect SCREEN = new Rect(0, 0, 400, 300);
    private static final Rect PANEL = new Rect(100, 60, 176, 166);
    private static final int STEP = StorageTabLayout.SIZE + StorageTabLayout.GAP;

    @Test
    void rowSitsAboveThePanelFlushWithItsRightEdgeFirstTabRightmost() {
        List<Rect> row = StorageTabLayout.place(PANEL, SCREEN, 2, List.of()).orElseThrow();
        int y = PANEL.y() - StorageTabLayout.GAP - StorageTabLayout.SIZE;
        assertEquals(new Rect(PANEL.right() - StorageTabLayout.SIZE, y, 18, 18), row.get(0));
        assertEquals(new Rect(PANEL.right() - StorageTabLayout.SIZE - STEP, y, 18, 18), row.get(1));
    }

    @Test
    void noTabsNoPlacement() {
        assertEquals(Optional.empty(), StorageTabLayout.place(PANEL, SCREEN, 0, List.of()));
    }

    @Test
    void fallsBelowThePanelWhenThereIsNoRoomAbove() {
        Rect tight = new Rect(100, 10, 176, 166);
        List<Rect> row = StorageTabLayout.place(tight, SCREEN, 1, List.of()).orElseThrow();
        assertEquals(tight.bottom() + StorageTabLayout.GAP, row.get(0).y());
    }

    @Test
    void fallsBelowWhenSomethingOccupiesTheRowAbove() {
        Rect sidebar = new Rect(PANEL.right() - 30, PANEL.y() - 24, 18, 18);
        List<Rect> row = StorageTabLayout.place(PANEL, SCREEN, 2, List.of(sidebar)).orElseThrow();
        assertEquals(PANEL.bottom() + StorageTabLayout.GAP, row.get(0).y());
    }

    @Test
    void hiddenWhenNeitherRowIsFree() {
        Rect above = new Rect(0, PANEL.y() - 24, 400, 24);
        Rect below = new Rect(0, PANEL.bottom(), 400, 24);
        assertTrue(StorageTabLayout.place(PANEL, SCREEN, 2, List.of(above, below)).isEmpty());
    }

    @Test
    void aRowThatWouldLeaveTheScreenIsNotUsed() {
        Rect edge = new Rect(100, 10, 176, 290);
        assertFalse(StorageTabLayout.place(edge, SCREEN, 1, List.of()).isPresent());
    }

    @Test
    void tabsNeverTouchThePanelOrEachOther() {
        List<Rect> row = StorageTabLayout.place(PANEL, SCREEN, 2, List.of()).orElseThrow();
        assertFalse(row.get(0).intersects(PANEL));
        assertFalse(row.get(0).intersects(row.get(1)));
    }
}
