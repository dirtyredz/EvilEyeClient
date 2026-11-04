package io.github.dirtyredz.evileyeclient.inventory.equipment.layout;

import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentViewport.Cell;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentViewport.Entry;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentViewport.Pair;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Curio pairing, row layout and shared scroll clamping. */
class EquipmentViewportTest {
    private static Entry f(int menu, String id, int index) {
        return new Entry(menu, id, index, false);
    }

    private static Entry c(int menu, String id, int index) {
        return new Entry(menu, id, index, true);
    }

    private static Pair pair(String id, int index) {
        return new Pair(id, index, 0, 0);
    }

    @Test
    void functionalAndCosmeticPairByTypeAndIndex() {
        List<Pair> pairs = EquipmentViewport.pair(List.of(
                f(50, "ring", 0), f(51, "ring", 1), c(52, "ring", 0), c(53, "ring", 1)));
        assertEquals(List.of(new Pair("ring", 0, 50, 52), new Pair("ring", 1, 51, 53)), pairs);
    }

    @Test
    void missingCosmeticIsMinusOneAndMissingFunctionalToo() {
        List<Pair> pairs = EquipmentViewport.pair(List.of(f(50, "charm", 0), c(51, "back", 0)));
        assertEquals(List.of(new Pair("charm", 0, 50, -1), new Pair("back", 0, -1, 51)), pairs);
    }

    @Test
    void unknownIdentifiersKeepFirstAppearanceOrder() {
        List<Pair> pairs = EquipmentViewport.pair(List.of(
                f(50, "zzz_modded", 0), f(51, "aaa", 0), c(52, "zzz_modded", 0), f(53, "mmm", 0)));
        assertEquals(List.of("zzz_modded", "aaa", "mmm"), pairs.stream().map(Pair::identifier).toList());
        assertEquals(52, pairs.get(0).cosmetic());
    }

    @Test
    void sameIndexOfDifferentTypesDoesNotMerge() {
        List<Pair> pairs = EquipmentViewport.pair(List.of(f(50, "ring", 0), f(51, "belt", 0)));
        assertEquals(2, pairs.size());
        assertEquals(-1, pairs.get(0).cosmetic());
    }

    @Test
    void eachTypeStartsANewRow() {
        List<Cell> cells = EquipmentViewport.arrange(List.of(pair("ring", 0), pair("ring", 1), pair("belt", 0)), 4);
        assertEquals(List.of(0, 0, 1), cells.stream().map(Cell::row).toList());
        assertEquals(List.of(0, 1, 0), cells.stream().map(Cell::column).toList());
        assertEquals(2, EquipmentViewport.rows(cells));
    }

    @Test
    void longTypesWrapAtFourColumns() {
        List<Pair> ring = List.of(pair("ring", 0), pair("ring", 1), pair("ring", 2), pair("ring", 3),
                pair("ring", 4), pair("ring", 5));
        List<Cell> cells = EquipmentViewport.arrange(ring, 4);
        assertEquals(List.of(0, 0, 0, 0, 1, 1), cells.stream().map(Cell::row).toList());
        assertEquals(List.of(0, 1, 2, 3, 0, 1), cells.stream().map(Cell::column).toList());
        List<Cell> next = EquipmentViewport.arrange(
                List.of(pair("ring", 0), pair("ring", 1), pair("ring", 2), pair("ring", 3), pair("belt", 0)), 4);
        assertEquals(1, next.get(4).row());
        assertEquals(0, next.get(4).column());
    }

    @Test
    void noCellsMeansNoRows() {
        assertTrue(EquipmentViewport.arrange(List.of(), 4).isEmpty());
        assertEquals(0, EquipmentViewport.rows(List.of()));
    }

    @Test
    void clampKeepsScrollInRange() {
        assertEquals(6, EquipmentViewport.clamp(100, 10, 4));
        assertEquals(0, EquipmentViewport.clamp(-3, 10, 4));
        assertEquals(3, EquipmentViewport.clamp(3, 10, 4));
        assertEquals(0, EquipmentViewport.clamp(5, 2, 4));
        assertEquals(0, EquipmentViewport.clamp(5, 4, 4));
        assertEquals(0, EquipmentViewport.clamp(1, 0, 4));
    }

    @Test
    void visibleCoversTheWindowOnly() {
        Cell row2 = new Cell(2, 0, pair("ring", 0));
        assertFalse(EquipmentViewport.visible(row2, 0, 2));
        assertTrue(EquipmentViewport.visible(row2, 1, 2));
        assertTrue(EquipmentViewport.visible(row2, 2, 2));
        assertFalse(EquipmentViewport.visible(row2, 3, 2));
    }
}
