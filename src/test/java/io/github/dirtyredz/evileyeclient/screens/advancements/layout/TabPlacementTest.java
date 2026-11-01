package io.github.dirtyredz.evileyeclient.screens.advancements.layout;

import io.github.dirtyredz.evileyeclient.screens.advancements.layout.TabPlacement.Side;
import io.github.dirtyredz.evileyeclient.screens.advancements.layout.TabPlacement.Slot;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TabPlacementTest {
    // A 420 x 200 window: 13 tabs above, 6 on each side.
    private static final int W = 420;
    private static final int H = 200;

    @Test
    void capacitiesFollowTheEdgeLength() {
        assertEquals(13, TabPlacement.capacity(Side.ABOVE, W, H));
        assertEquals(6, TabPlacement.capacity(Side.RIGHT, W, H));
        assertEquals(6, TabPlacement.capacity(Side.LEFT, W, H));
        assertEquals(25, TabPlacement.perPage(W, H));
    }

    @Test
    void tabsFillTheTopRowFirst() {
        Slot first = TabPlacement.slot(0, W, H);
        assertEquals(Side.ABOVE, first.side());
        assertEquals(0, first.x());
        assertEquals(-28, first.y());
        assertTrue(first.first());
        Slot last = TabPlacement.slot(12, W, H);
        assertEquals(Side.ABOVE, last.side());
        assertEquals(32 * 12, last.x());
        assertTrue(last.last());
        assertFalse(last.first());
    }

    @Test
    void overflowGoesDownTheRightThenTheLeft() {
        Slot right = TabPlacement.slot(13, W, H);
        assertEquals(Side.RIGHT, right.side());
        assertEquals(W - 4, right.x());
        assertEquals(0, right.y());
        Slot rightThird = TabPlacement.slot(15, W, H);
        assertEquals(28 * 2, rightThird.y());
        Slot left = TabPlacement.slot(19, W, H);
        assertEquals(Side.LEFT, left.side());
        assertEquals(-28, left.x());
        assertEquals(0, left.y());
    }

    @Test
    void pagesWrapTheIndex() {
        assertEquals(TabPlacement.slot(0, W, H), TabPlacement.slot(25, W, H));
        assertEquals(1, TabPlacement.pageCount(25, W, H));
        assertEquals(2, TabPlacement.pageCount(26, W, H));
        assertEquals(1, TabPlacement.pageCount(0, W, H));
    }

    @Test
    void tinyWindowsStillHaveOneSlotPerEdge() {
        assertEquals(3, TabPlacement.perPage(20, 20));
    }

    @Test
    void hitTestUsesTheWindowOrigin() {
        Slot slot = TabPlacement.slot(0, W, H);
        assertTrue(slot.contains(100, 100, 100 + 10, 100 - 28 + 10));
        assertFalse(slot.contains(100, 100, 100 + 40, 100 - 28 + 10));
    }

    @Test
    void spritePathsNameTheEdgePositionAndState() {
        assertEquals("advancements/tab_above_left", Side.ABOVE.spritePath(true, false, false));
        assertEquals("advancements/tab_above_middle_selected", Side.ABOVE.spritePath(false, false, true));
        assertEquals("advancements/tab_above_right", Side.ABOVE.spritePath(false, true, false));
        assertEquals("advancements/tab_right_top", Side.RIGHT.spritePath(true, false, false));
        assertEquals("advancements/tab_left_bottom_selected", Side.LEFT.spritePath(false, true, true));
    }
}
