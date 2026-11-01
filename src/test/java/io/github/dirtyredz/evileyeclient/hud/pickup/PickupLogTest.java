package io.github.dirtyredz.evileyeclient.hud.pickup;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Bounded, indexed aggregation: merges move to the newest slot, the oldest entries leave first. */
class PickupLogTest {
    @Test
    void sameKeyMergesAmountsAndMovesToNewest() {
        PickupLog log = new PickupLog();
        log.add("stone", "v1", 3, 80, 10);
        log.add("dirt", "v2", 1, 80, 10);
        log.add("stone", "v3", 4, 80, 10);
        List<PickupEntry> entries = log.entries();
        assertEquals(2, entries.size());
        assertEquals("v2", entries.get(0).visual());
        assertEquals(7, entries.get(1).amount());
        assertEquals("v1", entries.get(1).visual(), "the merged entry keeps its first visual");
    }

    @Test
    void mergeResetsTimerAndText() {
        PickupLog log = new PickupLog();
        log.add("stone", "v", 1, 80, 10);
        PickupEntry entry = log.entries().get(0);
        entry.cache("text", 20);
        log.tick(true);
        log.tick(true);
        assertEquals(78, entry.remainingTicks());
        log.add("stone", "v", 1, 80, 10);
        assertEquals(80, entry.remainingTicks());
        assertEquals(null, entry.cachedText());
    }

    @Test
    void nullKeyNeverMerges() {
        PickupLog log = new PickupLog();
        log.add(null, "a", 1, 80, 10);
        log.add(null, "a", 1, 80, 10);
        assertEquals(2, log.size());
    }

    @Test
    void capacityDropsOldestFirst() {
        PickupLog log = new PickupLog();
        for (int i = 0; i < 5; i++) {
            log.add("k" + i, "v" + i, 1, 80, 3);
        }
        List<PickupEntry> entries = log.entries();
        assertEquals(3, entries.size());
        assertEquals("v2", entries.get(0).visual());
        assertEquals("v4", entries.get(2).visual());
    }

    @Test
    void tinyCapacityStillKeepsTheNewestEntry() {
        PickupLog log = new PickupLog();
        log.add("a", "a", 1, 80, 0);
        log.add("b", "b", 1, 80, -4);
        assertEquals(1, log.size());
        assertEquals("b", log.entries().get(0).visual());
    }

    @Test
    void entriesExpireAfterDisplayTime() {
        PickupLog log = new PickupLog();
        log.add("a", "a", 1, 2, 10);
        log.tick(true);
        assertEquals(1, log.size());
        log.tick(true);
        assertTrue(log.isEmpty());
    }

    @Test
    void untimedLogNeverExpires() {
        PickupLog log = new PickupLog();
        log.add("a", "a", 1, 0, 10);
        for (int i = 0; i < 500; i++) {
            log.tick(false);
        }
        assertEquals(1, log.size());
    }

    @Test
    void entriesIsASnapshot() {
        PickupLog log = new PickupLog();
        log.add("a", "a", 1, 80, 10);
        List<PickupEntry> snapshot = log.entries();
        log.clear();
        assertEquals(1, snapshot.size());
        assertSame("a", snapshot.get(0).visual());
    }
}
