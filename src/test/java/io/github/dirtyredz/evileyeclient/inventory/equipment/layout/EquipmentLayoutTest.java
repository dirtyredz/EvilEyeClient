package io.github.dirtyredz.evileyeclient.inventory.equipment.layout;

import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentLayout.Placement;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentLayout.Rect;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentLayout.Size;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Panel geometry for both heights, slot overlap checks and sidebar-aware placement. */
class EquipmentLayoutTest {
    private static Rect slot(int x, int y) {
        return new Rect(x, y, 18, 18);
    }

    @Test
    void sizesHaveTheDocumentedHeights() {
        assertEquals(224, Size.DEFAULT.height());
        assertEquals(196, Size.COMPACT.height());
        assertEquals(304, EquipmentLayout.WIDTH);
        assertEquals(new Rect(0, 0, 304, 224), new Placement(Size.DEFAULT, 0, 0).bounds());
        assertEquals(new Rect(5, 7, 304, 196), new Placement(Size.COMPACT, 5, 7).bounds());
    }

    @Test
    void upperRowsStartAt36AndAt30() {
        int[] standard = {36, 54, 72, 90};
        int[] compact = {30, 48, 66, 84};
        for (int r = 0; r < 4; r++) {
            assertEquals(standard[r], Size.DEFAULT.row(r));
            assertEquals(compact[r], Size.COMPACT.row(r));
            assertEquals(slot(92, standard[r]), EquipmentLayout.armor(r, Size.DEFAULT));
            assertEquals(slot(92, compact[r]), EquipmentLayout.armor(r, Size.COMPACT));
            assertEquals(slot(194, standard[r]), EquipmentLayout.cosmeticArmor(r, Size.DEFAULT));
            assertEquals(slot(194, compact[r]), EquipmentLayout.cosmeticArmor(r, Size.COMPACT));
        }
    }

    @Test
    void curioGridsSitAtTheirColumns() {
        int[] left = {8, 26, 44, 62};
        int[] right = {224, 242, 260, 278};
        for (Size size : Size.values()) {
            for (int row = 0; row < 4; row++) {
                for (int c = 0; c < 4; c++) {
                    assertEquals(slot(left[c], size.row(row)), EquipmentLayout.functionalCurio(c, row, size));
                    assertEquals(slot(right[c], size.row(row)), EquipmentLayout.cosmeticCurio(c, row, size));
                }
            }
        }
    }

    @Test
    void lowerSectionFollowsTheBottomEdge() {
        for (Size size : Size.values()) {
            int h = size.height();
            assertEquals(slot(71, h - 82), EquipmentLayout.inventory(0, size));
            assertEquals(slot(71 + 8 * 18, h - 82 + 2 * 18), EquipmentLayout.inventory(26, size));
            assertEquals(slot(71, h - 24), EquipmentLayout.hotbar(0, size));
            assertEquals(slot(71 + 8 * 18, h - 24), EquipmentLayout.hotbar(8, size));
            assertEquals(slot(8, h - 74), EquipmentLayout.craftingInput(0, size));
            assertEquals(slot(26, h - 74), EquipmentLayout.craftingInput(1, size));
            assertEquals(slot(8, h - 56), EquipmentLayout.craftingInput(2, size));
            assertEquals(slot(26, h - 56), EquipmentLayout.craftingInput(3, size));
            assertEquals(slot(50, h - 65), EquipmentLayout.craftingResult(size));
            assertEquals(slot(8, h - 24), EquipmentLayout.offhand(size));
        }
    }

    private static List<Rect> fixedSlots(Size size) {
        List<Rect> all = new ArrayList<>();
        all.add(EquipmentLayout.craftingResult(size));
        for (int i = 0; i < 4; i++) {
            all.add(EquipmentLayout.craftingInput(i, size));
            all.add(EquipmentLayout.armor(i, size));
            all.add(EquipmentLayout.cosmeticArmor(i, size));
        }
        for (int i = 0; i < 27; i++) {
            all.add(EquipmentLayout.inventory(i, size));
        }
        for (int i = 0; i < 9; i++) {
            all.add(EquipmentLayout.hotbar(i, size));
        }
        all.add(EquipmentLayout.offhand(size));
        for (int row = 0; row < 4; row++) {
            for (int c = 0; c < 4; c++) {
                all.add(EquipmentLayout.functionalCurio(c, row, size));
                all.add(EquipmentLayout.cosmeticCurio(c, row, size));
            }
        }
        return all;
    }

    @Test
    void noSlotOverlapsAnotherOrTheVisibilityButton() {
        for (Size size : Size.values()) {
            List<Rect> all = fixedSlots(size);
            assertEquals(1 + 4 * 3 + 27 + 9 + 1 + 32, all.size());
            for (int i = 0; i < all.size(); i++) {
                assertFalse(all.get(i).intersects(EquipmentLayout.VISIBILITY_BUTTON), size + " " + all.get(i));
                for (int j = i + 1; j < all.size(); j++) {
                    assertFalse(all.get(i).intersects(all.get(j)), size + " " + all.get(i) + " vs " + all.get(j));
                }
            }
        }
    }

    @Test
    void everySlotLiesInsideThePanel() {
        for (Size size : Size.values()) {
            for (Rect r : fixedSlots(size)) {
                assertTrue(r.x() >= 0 && r.y() >= 0 && r.right() <= 304 && r.bottom() <= size.height(), size + " " + r);
            }
            Rect b = EquipmentLayout.VISIBILITY_BUTTON;
            assertTrue(b.x() >= 0 && b.y() >= 0 && b.right() <= 304 && b.bottom() <= size.height());
        }
    }

    @Test
    void rectGeometry() {
        Rect r = new Rect(10, 20, 5, 5);
        assertTrue(r.contains(10, 20));
        assertFalse(r.contains(15, 20));
        assertFalse(r.intersects(new Rect(15, 20, 5, 5)));
        assertTrue(r.intersects(new Rect(14, 24, 5, 5)));
        assertEquals(new Rect(12, 23, 5, 5), r.offset(2, 3));
    }

    @Test
    void sidebarForcesTheCompactPanelBelowIt() {
        List<Rect> sidebar = List.of(slot(2, 2), slot(22, 2), slot(42, 2), slot(62, 2), slot(2, 22));
        Optional<Placement> placed = EquipmentLayout.place(320, 240, sidebar);
        assertEquals(Optional.of(new Placement(Size.COMPACT, 8, 42)), placed);
    }

    @Test
    void largeScreenCentresTheDefaultPanel() {
        assertEquals(Optional.of(new Placement(Size.DEFAULT, (640 - 304) / 2, (400 - 224) / 2)),
                EquipmentLayout.place(640, 400, List.of()));
    }

    @Test
    void tooSmallScreensGetNoPanel() {
        assertTrue(EquipmentLayout.place(303, 300, List.of()).isEmpty());
        assertTrue(EquipmentLayout.place(320, 195, List.of()).isEmpty());
    }

    @Test
    void midSizedScreenFallsBackToCompactWithoutReservations() {
        assertEquals(Optional.of(new Placement(Size.COMPACT, 8, 2)), EquipmentLayout.place(320, 200, List.of()));
    }

    @Test
    void placementNeverIntersectsAReservationInAnyCorner() {
        int w = 320;
        int h = 240;
        List<Rect> corners = List.of(new Rect(0, 0, 20, 20), new Rect(w - 20, 0, 20, 20),
                new Rect(0, h - 20, 20, 20), new Rect(w - 20, h - 20, 20, 20));
        for (Rect corner : corners) {
            Optional<Placement> placed = EquipmentLayout.place(w, h, List.of(corner));
            assertTrue(placed.isPresent(), corner.toString());
            Rect bounds = placed.get().bounds();
            assertFalse(bounds.intersects(corner), corner + " vs " + bounds);
            assertTrue(bounds.x() >= 0 && bounds.y() >= 0 && bounds.right() <= w && bounds.bottom() <= h);
        }
    }

    @Test
    void reservationThatBlocksEveryPositionLeavesNoPanel() {
        assertTrue(EquipmentLayout.place(320, 240, List.of(new Rect(0, 0, 320, 240))).isEmpty());
    }
}
