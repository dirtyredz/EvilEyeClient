package io.github.dirtyredz.evileyeclient.screens.advancements.layout;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ScrollMathTest {
    @Test
    void centreMiddlesTheContent() {
        assertEquals(117 - 50, ScrollMath.center(0, 100, 234), 1e-9);
    }

    @Test
    void smallContentStaysCentred() {
        assertEquals(ScrollMath.center(0, 100, 234), ScrollMath.clamp(40, 0, 100, 234), 1e-9);
    }

    @Test
    void largeContentStopsAtItsEdges() {
        assertEquals(0, ScrollMath.clamp(25, 0, 500, 234), 1e-9);
        assertEquals(234 - 500, ScrollMath.clamp(-900, 0, 500, 234), 1e-9);
        assertEquals(-100, ScrollMath.clamp(-100, 0, 500, 234), 1e-9);
    }

    @Test
    void contentStartingBelowZeroIsReachable() {
        assertEquals(30, ScrollMath.clamp(500, -30, 400, 234), 1e-9);
    }
}
