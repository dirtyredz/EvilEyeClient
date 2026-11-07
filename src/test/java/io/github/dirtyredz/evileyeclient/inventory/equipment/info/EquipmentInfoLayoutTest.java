package io.github.dirtyredz.evileyeclient.inventory.equipment.info;

import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentTab;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.PanelActionLayout;
import org.junit.jupiter.api.Test;

import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;

/** The Attributes &amp; Effects view: independent scrolling columns, clamping, clipping and scrollbar math. */
class EquipmentInfoLayoutTest {
    private static final boolean[] COLUMNS = {false, true};

    @Test void viewportsStayInsideThePanelClearOfEachOtherTheAndTheTrash() {
        for (int height : new int[]{236, 272, 344}) {
            var layout = new EquipmentInfoLayout(340, height);
            var trash = PanelActionLayout.trash(340, height);
            for (boolean effects : COLUMNS) {
                var view = layout.viewport(effects);
                assertTrue(view.x() >= 8 && view.right() <= 332);
                assertEquals(height - EquipmentInfoLayout.BOTTOM, view.bottom(), "the freed footer room goes to the lists");
                assertFalse(view.intersects(layout.viewport(!effects)));
                assertFalse(view.intersects(trash));
            }
        }
    }

    @Test void shortListsDoNotScrollAndHaveNoScrollbar() {
        var layout = new EquipmentInfoLayout(340, 236);
        for (boolean effects : COLUMNS) {
            assertEquals(0, layout.maxScroll(0, effects));
            int fits = layout.viewport(effects).height() / EquipmentInfoLayout.rowHeight(effects);
            assertEquals(0, layout.maxScroll(fits, effects), "exact fit");
            assertNull(layout.track(fits, effects));
            assertEquals(0, layout.clamp(50, fits, effects));
            assertNotNull(layout.track(fits + 1, effects));
        }
    }

    @Test void everyRowOfALongListIsReachableByWheelExactlyOnce() {
        var layout = new EquipmentInfoLayout(340, 236);
        for (boolean effects : COLUMNS) {
            for (int count : new int[]{1, 7, 25, 100, 1000}) {
                var seen = new HashSet<Integer>();
                int offset = 0;
                for (int notch = 0; notch < count + 5; notch++) {
                    int[] range = layout.visible(count, effects, offset);
                    for (int i = range[0]; i < range[1]; i++) {
                        var row = layout.row(i, effects, offset);
                        var view = layout.viewport(effects);
                        if (row.y() >= view.y() && row.bottom() <= view.bottom()) seen.add(i);
                    }
                    offset = layout.wheel(offset, -1, count, effects);
                }
                assertEquals(count, seen.size(), "count " + count);
                assertEquals(layout.maxScroll(count, effects), offset, "the wheel stops at the end");
                assertEquals(0, layout.wheel(layout.wheel(0, 1, count, effects), 1, count, effects), "and at the top");
            }
        }
    }

    @Test void columnsScrollIndependentlyAndShrinkingListsReclamp() {
        var layout = new EquipmentInfoLayout(340, 236);
        int attributes = layout.wheel(0, -1, 60, false);
        assertTrue(attributes > 0);
        assertEquals(0, layout.clamp(0, 3, true), "effects untouched");
        int deep = layout.maxScroll(60, false);
        assertEquals(layout.maxScroll(30, false), layout.clamp(deep, 30, false), "a shorter list pulls the offset back");
        assertEquals(0, layout.clamp(deep, 2, false), "a list that now fits resets");
        var taller = new EquipmentInfoLayout(340, 344);
        assertTrue(taller.clamp(deep, 60, false) <= taller.maxScroll(60, false), "a resize re-clamps");
    }

    @Test void hitsOnlyRowsInsideTheViewport() {
        var layout = new EquipmentInfoLayout(340, 236);
        for (boolean effects : COLUMNS) {
            int h = EquipmentInfoLayout.rowHeight(effects);
            int offset = h * 3 + h / 2;
            var view = layout.viewport(effects);
            assertEquals(3, layout.hit(view.x() + 2, view.y(), effects, offset, 100), "the half-hidden row at the top");
            assertEquals(4, layout.hit(view.x() + 2, view.y() + h / 2 + 1, effects, offset, 100));
            assertEquals(-1, layout.hit(view.x() + 2, view.y() - 1, effects, offset, 100), "above the viewport");
            assertEquals(-1, layout.hit(view.x() + 2, view.bottom(), effects, offset, 100), "below it");
            assertEquals(-1, layout.hit(view.right() - 1, view.y() + 1, effects, offset, 100), "the scrollbar is not a row");
            assertEquals(-1, layout.hit(view.x() + 2, view.y() + h * 2, effects, 0, 1), "past the list");
        }
    }

    @Test void thumbTracksTheOffsetAndDraggingReachesBothEnds() {
        var layout = new EquipmentInfoLayout(340, 236);
        for (boolean effects : COLUMNS) {
            int count = 80;
            var track = layout.track(count, effects);
            var top = layout.thumb(count, effects, 0);
            var bottom = layout.thumb(count, effects, layout.maxScroll(count, effects));
            assertEquals(track.y(), top.y());
            assertEquals(track.bottom(), bottom.bottom());
            assertEquals(0, layout.offsetForThumb(track.y() - 50, count, effects));
            assertEquals(layout.maxScroll(count, effects), layout.offsetForThumb(track.bottom() + 50, count, effects));
            int middle = layout.offsetForThumb(track.y() + (track.height() - top.height()) / 2, count, effects);
            assertTrue(middle > 0 && middle < layout.maxScroll(count, effects));
            assertEquals(0, layout.offsetForThumb(track.y() + 10, 1, effects), "no scrollbar, no offset");
        }
    }

    @Test void selectedTabJoinsFrameAndOtherTabsSitLower() {
        for (var selected : EquipmentTab.values()) {
            for (var tab : EquipmentTab.values()) {
                var r = tab.bounds(340, tab == selected);
                assertEquals(tab == selected ? 0 : 4, r.y());
                assertEquals(EquipmentTab.FRAME_TOP + 1, r.bottom());
                assertTrue(r.contains(r.x(), r.y()));
                assertFalse(r.contains(r.x(), r.bottom()));
                assertTrue(r.right() < 340);
                for (var other : EquipmentTab.values()) if (other != tab)
                    assertFalse(r.intersects(other.bounds(340, other == selected)));
            }
        }
    }
}
