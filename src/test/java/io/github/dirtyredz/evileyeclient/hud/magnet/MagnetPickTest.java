package io.github.dirtyredz.evileyeclient.hud.magnet;

import io.github.dirtyredz.evileyeclient.hud.magnet.MagnetPick.Candidate;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MagnetPickTest {
    @Test
    void noMagnetsOrNoneActiveSelectsNothing() {
        assertEquals(-1, MagnetPick.select(List.of()));
        assertEquals(-1, MagnetPick.select(List.of(new Candidate(false, 10, 100), new Candidate(false, 50, 100))));
    }

    @Test
    void inactiveMagnetsAreIgnoredEvenWhenEmptier() {
        assertEquals(1, MagnetPick.select(List.of(new Candidate(false, 1, 100), new Candidate(true, 90, 100))));
    }

    @Test
    void leastEnergyFractionWinsAcrossDifferentCapacities() {
        List<Candidate> list = List.of(new Candidate(true, 500, 1000), new Candidate(true, 40, 100),
                new Candidate(true, 900, 1000));
        assertEquals(1, MagnetPick.select(list));
    }

    @Test
    void tiesPickTheFirst() {
        assertEquals(0, MagnetPick.select(List.of(new Candidate(true, 50, 100), new Candidate(true, 500, 1000))));
    }

    @Test
    void zeroCapacityCountsAsEmpty() {
        assertEquals(0, MagnetPick.select(List.of(new Candidate(true, 0, 0), new Candidate(true, 1, 100))));
        assertEquals(0, MagnetPick.percent(5, 0));
    }

    @Test
    void percentRoundsDownAndClamps() {
        assertEquals(99, MagnetPick.percent(999, 1000));
        assertEquals(100, MagnetPick.percent(1000, 1000));
        assertEquals(100, MagnetPick.percent(2000, 1000));
        assertEquals(0, MagnetPick.percent(-5, 1000));
    }

    @Test
    void lowBelowFifteenPercent() {
        assertTrue(MagnetPick.isLow(149, 1000));
        assertFalse(MagnetPick.isLow(150, 1000));
        assertTrue(MagnetPick.isLow(0, 0));
    }
}
