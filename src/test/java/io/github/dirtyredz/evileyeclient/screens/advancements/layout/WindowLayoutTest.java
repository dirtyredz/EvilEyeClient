package io.github.dirtyredz.evileyeclient.screens.advancements.layout;

import io.github.dirtyredz.evileyeclient.screens.advancements.layout.WindowLayout.Rect;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WindowLayoutTest {
    @Test
    void fullScalingFillsTheScreenMinusTheTabMargins() {
        assertEquals(new Rect(30, 40, 450, 240), WindowLayout.window(480, 270, 100));
    }

    @Test
    void halfScalingCentresAHalfSizeArea() {
        Rect window = WindowLayout.window(480, 270, 50);
        // area 240 x 160 centred at (120, 55), minus margins
        assertEquals(new Rect(150, 95, 330, 185), window);
    }

    @Test
    void scalingIsClampedToOneThroughHundred() {
        assertEquals(WindowLayout.window(480, 270, 100), WindowLayout.window(480, 270, 500));
        assertEquals(WindowLayout.window(480, 270, 1), WindowLayout.window(480, 270, -7));
    }

    @Test
    void tinyScalingKeepsAUsableWindow() {
        Rect window = WindowLayout.window(480, 270, 1);
        assertTrue(window.width() >= 140);
        assertTrue(window.height() >= 90);
    }

    @Test
    void insideLeavesTheFrame() {
        Rect inside = WindowLayout.inside(new Rect(30, 40, 450, 240));
        assertEquals(new Rect(39, 58, 441, 231), inside);
        assertTrue(inside.contains(39, 58));
        assertFalse(inside.contains(441, 100));
    }
}
