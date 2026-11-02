package io.github.dirtyredz.evileyeclient.hud.pickup;

import io.github.dirtyredz.evileyeclient.hud.pickup.PickupLayout.Placement;
import io.github.dirtyredz.evileyeclient.hud.pickup.PickupSettings.ScreenCorner;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Pick Up Notifier's geometry at the pack's defaults (bottom right, offsets 8/4, scale 4 of 6). */
class PickupLayoutTest {
    private static final float SCALE = 4 / 6F;

    @Test
    void capacityFollowsScreenHeightAndShare() {
        // 270 GUI pixels / (4/6) = 405 scaled; half of it is 202.5 / 18 = 11 rows, minus one.
        assertEquals(10, PickupLayout.capacity(270, 4 / 6.0, 0.5));
        assertEquals(1, PickupLayout.capacity(10, 4 / 6.0, 0.5));
    }

    @Test
    void freshEntriesStackUpFromTheBottomRightCorner() {
        List<Placement> placed = PickupLayout.place(480, 270, ScreenCorner.BOTTOM_RIGHT, 8, 4, 4 / 6.0, true,
                new int[]{50, 30}, new float[]{0F, 0F});
        int width = (int) (480 / SCALE);
        int height = (int) (270 / SCALE);
        int anchor = height - 18 - (int) (4 / SCALE);
        assertEquals(2, placed.size());
        assertEquals(new Placement(0, width - 50 - (int) (8 / SCALE), anchor, 0F), placed.get(0));
        assertEquals(new Placement(1, width - 30 - (int) (8 / SCALE), anchor - 18, 0F), placed.get(1));
    }

    @Test
    void agingSlidesTheStackDownAndFadesTheOldest() {
        List<Placement> placed = PickupLayout.place(480, 270, ScreenCorner.BOTTOM_RIGHT, 8, 4, 4 / 6.0, true,
                new int[]{50, 30}, new float[]{0.5F, 0F});
        int anchor = (int) (270 / SCALE) - 18 - (int) (4 / SCALE);
        assertEquals(anchor + 9, placed.get(0).y());
        assertEquals(0.5F, placed.get(0).fade(), 1e-6);
        assertEquals(anchor - 9, placed.get(1).y());
        assertEquals(0F, placed.get(1).fade(), 1e-6);
    }

    @Test
    void fullyAgedEntryLeavesTheScreen() {
        List<Placement> placed = PickupLayout.place(480, 270, ScreenCorner.BOTTOM_RIGHT, 8, 4, 4 / 6.0, true,
                new int[]{50, 30}, new float[]{1F, 0F});
        assertEquals(1, placed.size());
        assertEquals(1, placed.get(0).index());
    }

    @Test
    void topLeftGrowsDownwardAndWithoutMoveFadesInPlace() {
        List<Placement> placed = PickupLayout.place(480, 270, ScreenCorner.TOP_LEFT, 8, 4, 4 / 6.0, false,
                new int[]{50, 30}, new float[]{0.25F, 0F});
        int anchor = (int) (4 / SCALE);
        assertEquals((int) (8 / SCALE), placed.get(0).x());
        assertEquals(anchor, placed.get(0).y());
        assertEquals(anchor + 18, placed.get(1).y());
        assertEquals(0.25F, placed.get(0).fade(), 1e-6);
    }

    @Test
    void ageUsesTheShorterOfMoveAndDisplayTime() {
        assertEquals(0F, PickupLayout.age(80, 0F, 20, 80), 1e-6);
        assertEquals(0F, PickupLayout.age(20, 0F, 20, 80), 1e-6);
        assertEquals(0.5F, PickupLayout.age(10, 0F, 20, 80), 1e-6);
        assertEquals(0.5F, PickupLayout.age(5, 0F, 20, 10), 1e-6);
        assertEquals(0F, PickupLayout.age(0, 0F, 20, 0), 1e-6, "untimed entries never age");
        assertEquals(1F, PickupLayout.age(0, 0F, 0, 80), 1e-6);
    }

    @Test
    void widthAndTextAlpha() {
        assertEquals(20 + 4 + 16, PickupLayout.entryWidth(20, true));
        assertEquals(16, PickupLayout.entryWidth(0, true));
        assertEquals(20, PickupLayout.entryWidth(20, false));
        assertEquals(255, PickupLayout.textAlpha(0F, true));
        assertEquals(128, PickupLayout.textAlpha(0.5F, true));
        assertEquals(255, PickupLayout.textAlpha(0.5F, false));
    }

    @Test
    void largerScalesStayAnchoredToTheBottomRightAtEveryScale() {
        for (double scale : new double[]{0.5, 1.0, 1.5, 3.0}) {
            List<Placement> placed = PickupLayout.place(480, 270, ScreenCorner.BOTTOM_RIGHT, 8, 4, scale, false,
                    new int[]{50}, new float[]{0F});
            Placement entry = placed.get(0);
            // The entry's right edge and bottom edge sit the configured offsets from the screen edges (to a scaled pixel).
            assertEquals(480, (entry.x() + 50) * scale + 8, scale + 1, "right edge at " + scale);
            assertEquals(270, (entry.y() + PickupLayout.ROW) * scale + 4, scale + 1, "bottom edge at " + scale);
        }
    }

    @Test
    void scaleSettingIsAMultipleOfTheGuiScale() {
        assertEquals(1.5F, PickupLayout.scale(PickupSettings.DEFAULT.scale()));
        // 270 / 1.5 = 180 scaled; half of it is 90 / 18 = 5 rows, minus one.
        assertEquals(4, PickupLayout.capacity(270, 1.5, 0.5));
    }
}
