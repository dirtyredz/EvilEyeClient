package io.github.dirtyredz.evileyeclient.hud.health;

import io.github.dirtyredz.evileyeclient.hud.health.HeartLayout.HeartIcon;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Colorful Hearts' stacking rules with the pack palette (vanilla first, then ten colours: 11 entries). */
class HeartLayoutTest {
    private static final int PALETTE = 11;

    private static HeartIcon full(int drawing) {
        return new HeartIcon(drawing, true, false, HeartIcon.CONTAINER_FULL);
    }

    @Test
    void twentyHealthIsOneRowOfThePacksOwnHearts() {
        HeartIcon[] hearts = HeartLayout.hearts(20, 20, 0, PALETTE, PALETTE);
        for (int i = 0; i < 10; i++) {
            assertEquals(full(0), hearts[i]);
        }
        for (int i = 10; i < 20; i++) {
            assertNull(hearts[i]);
        }
    }

    @Test
    void healthAboveTwentyStacksTheNextColourOnTop() {
        HeartIcon[] hearts = HeartLayout.hearts(25, 40, 0, PALETTE, PALETTE);
        assertEquals(full(1), hearts[0]);
        assertEquals(full(1), hearts[1]);
        assertEquals(new HeartIcon(1, true, true, full(0)), hearts[2], "a half top heart shows the row below");
        assertEquals(full(0), hearts[3]);
        assertEquals(full(0), hearts[9]);
    }

    @Test
    void sixtyHealthUsesTheSecondAndThirdColours() {
        HeartIcon[] hearts = HeartLayout.hearts(60, 60, 0, PALETTE, PALETTE);
        // 60 = three full rows: the visible row is the second colour (palette entry 2).
        assertEquals(full(2), hearts[0]);
    }

    @Test
    void paletteWrapsAround() {
        HeartIcon[] hearts = HeartLayout.hearts(240, 240, 0, PALETTE, PALETTE);
        assertEquals(full(0), hearts[0], "row 12 wraps to the first entry");
    }

    @Test
    void halfHealthAndContainers() {
        HeartIcon[] hearts = HeartLayout.hearts(5, 20, 0, PALETTE, PALETTE);
        assertEquals(full(0), hearts[1]);
        assertEquals(new HeartIcon(0, true, true, HeartIcon.CONTAINER_FULL), hearts[2]);
        assertEquals(HeartIcon.CONTAINER_FULL, hearts[3]);
        assertEquals(HeartIcon.CONTAINER_FULL, hearts[9]);
    }

    @Test
    void oddMaximumEndsWithAHalfContainer() {
        HeartIcon[] hearts = HeartLayout.hearts(19, 19, 0, PALETTE, PALETTE);
        assertEquals(new HeartIcon(0, true, true, HeartIcon.CONTAINER_HALF), hearts[9]);
        HeartIcon[] lower = HeartLayout.hearts(10, 19, 0, PALETTE, PALETTE);
        assertEquals(HeartIcon.CONTAINER_HALF, lower[9]);
    }

    @Test
    void absorptionFollowsTheHealthHearts() {
        HeartIcon[] full = HeartLayout.hearts(20, 20, 4, PALETTE, PALETTE);
        assertEquals(new HeartIcon(0, false, false, HeartIcon.CONTAINER_FULL), full[10]);
        assertEquals(new HeartIcon(0, false, false, HeartIcon.CONTAINER_FULL), full[11]);
        assertNull(full[12]);

        HeartIcon[] short_ = HeartLayout.hearts(6, 10, 3, PALETTE, PALETTE);
        assertEquals(new HeartIcon(0, false, false, HeartIcon.CONTAINER_FULL), short_[5]);
        assertEquals(new HeartIcon(0, false, true, HeartIcon.CONTAINER_HALF), short_[6]);
    }

    @Test
    void twoRowLimitAndSecondRowFlag() {
        assertTrue(HeartLayout.secondRow(20, 2));
        assertFalse(HeartLayout.secondRow(20, 0));
        assertTrue(HeartLayout.secondRow(19, 1), "19 counts as a full row");
        assertFalse(HeartLayout.secondRow(10, 10));
    }

    @Test
    void previewCoversOnlyTheRestoredHearts() {
        HeartIcon[] preview = HeartLayout.preview(10, 14, PALETTE);
        assertEquals(7, preview.length);
        for (int i = 0; i < 5; i++) {
            assertNull(preview[i]);
        }
        assertEquals(new HeartIcon(0, true, false, null), preview[5]);
        assertEquals(new HeartIcon(0, true, false, null), preview[6]);
        HeartIcon[] half = HeartLayout.preview(10, 13, PALETTE);
        assertEquals(new HeartIcon(0, true, true, null), half[6]);
    }

    @Test
    void previewAboveTwentyUsesTheNextColour() {
        // 18 -> 24: hearts 19-20 finish the first row, 21-24 show the next colour over the first two slots.
        HeartIcon[] preview = HeartLayout.preview(18, 24, PALETTE);
        assertEquals(new HeartIcon(1, true, false, null), preview[0]);
        assertEquals(new HeartIcon(1, true, false, null), preview[1]);
        assertNull(preview[2]);
        assertEquals(new HeartIcon(0, true, false, null), preview[9]);
    }
}
