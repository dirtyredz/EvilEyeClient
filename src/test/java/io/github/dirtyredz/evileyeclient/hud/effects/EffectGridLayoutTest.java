package io.github.dirtyredz.evileyeclient.hud.effects;

import io.github.dirtyredz.evileyeclient.hud.effects.EffectGridLayout.Area;
import io.github.dirtyredz.evileyeclient.hud.effects.EffectGridLayout.Result;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Stylish Effects' grid rules at the pack's settings: compact widgets, five columns, scale 4, gaps of 1. */
class EffectGridLayoutTest {
    private static boolean[] good(int n) {
        boolean[] b = new boolean[n];
        java.util.Arrays.fill(b, true);
        return b;
    }

    @Test
    void hudWidgetsGrowLeftFromTheRightEdge() {
        // 480-wide GUI, offset 3: start at 477, widgets 29 wide with a gap of 1.
        Result r = EffectGridLayout.layout(WidgetType.GUI_COMPACT, 4.0, new Area(477, 3, 477, 267, false),
                5, 255, 1, 1, 1, good(3), false);
        assertTrue(r.fits());
        assertEquals(29, r.width());
        assertArrayEquals(new int[]{477 - 30, 477 - 60, 477 - 90}, r.xs());
        assertArrayEquals(new int[]{4, 4, 4}, r.ys());
    }

    @Test
    void sixthEffectStartsASecondRow() {
        Result r = EffectGridLayout.layout(WidgetType.GUI_COMPACT, 4.0, new Area(477, 3, 477, 267, false),
                5, 255, 1, 1, 1, good(6), false);
        assertEquals(477 - 30, r.xs()[5]);
        assertEquals(4 + 25, r.ys()[5]);
    }

    @Test
    void inventoryWidgetsGrowRightOfTheMenuAndWrapToAvailableColumns() {
        // Only 70 pixels right of the menu: two compact columns fit.
        Result r = EffectGridLayout.layout(WidgetType.GUI_COMPACT, 4.0, new Area(300, 40, 70, 166, true),
                5, 255, 1, 1, 1, good(3), false);
        assertArrayEquals(new int[]{301, 331, 301}, r.xs());
        assertArrayEquals(new int[]{41, 41, 66}, r.ys());
    }

    @Test
    void tooManyRowsOverlapToStayInside() {
        // 30 pixels of height fits one row of 24; three rows squeeze into (30 - 24) / 2 = 3 pixel steps.
        Result r = EffectGridLayout.layout(WidgetType.GUI_SMALL, 4.0, new Area(0, 0, 25, 30, true),
                1, 255, 1, 1, 0, good(3), false);
        assertArrayEquals(new int[]{0, 3, 6}, r.ys());
    }

    @Test
    void noRoomMeansFallbackIsNeeded() {
        Result compact = EffectGridLayout.layout(WidgetType.GUI_COMPACT, 4.0, new Area(0, 0, 26, 166, true),
                5, 255, 1, 1, 1, good(1), false);
        assertFalse(compact.fits());
        Result small = EffectGridLayout.layout(WidgetType.GUI_SMALL, 4.0, new Area(0, 0, 26, 166, true),
                5, 255, 1, 1, 1, good(1), false);
        assertTrue(small.fits());
    }

    @Test
    void scaleShrinksWidgets() {
        Result r = EffectGridLayout.layout(WidgetType.GUI_COMPACT, 2.0, new Area(0, 0, 400, 400, true),
                5, 255, 1, 1, 1, good(2), false);
        assertEquals(14, r.width());
        assertEquals(12, r.height());
        assertArrayEquals(new int[]{1, 16}, r.xs());
    }

    @Test
    void separatedHarmfulEffectsStartANewRow() {
        Result r = EffectGridLayout.layout(WidgetType.GUI_SMALL, 4.0, new Area(0, 0, 400, 400, true),
                5, 255, 1, 1, 0, new boolean[]{true, false, true}, true);
        assertArrayEquals(new int[]{1, 1, 26}, r.xs());
        assertArrayEquals(new int[]{0, 25, 0}, r.ys());
    }

    @Test
    void hitPrefersTheWidgetDrawnLast() {
        Result r = EffectGridLayout.layout(WidgetType.GUI_SMALL, 4.0, new Area(0, 0, 25, 30, true),
                1, 255, 1, 1, 0, good(3), false);
        assertEquals(2, r.hit(5, 10));
        assertEquals(0, r.hit(5, 1));
        assertEquals(-1, r.hit(200, 200));
    }
}
