package io.github.dirtyredz.evileyeclient.inventory.gestures;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Fractional wheel amounts become whole steps; reversing drops the remainder. */
class ScrollAccumulatorTest {
    @Test
    void carriesTheRemainder() {
        ScrollAccumulator acc = new ScrollAccumulator();
        assertEquals(0, acc.add(0.4));
        assertEquals(0, acc.add(0.4));
        assertEquals(1, acc.add(0.4));
        assertEquals(-2, acc.add(-2.0));
    }

    @Test
    void reversalDropsPending() {
        ScrollAccumulator acc = new ScrollAccumulator();
        assertEquals(0, acc.add(0.9));
        assertEquals(0, acc.add(-0.5));
    }

    @Test
    void alwaysOneScalingIgnoresMagnitude() {
        assertEquals(1.0, GestureSettings.ItemScaling.ALWAYS_ONE.scale(7.5));
        assertEquals(-1.0, GestureSettings.ItemScaling.ALWAYS_ONE.scale(-0.2));
        assertEquals(2.5, GestureSettings.ItemScaling.PROPORTIONAL.scale(2.5));
    }
}
