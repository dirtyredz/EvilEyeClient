package io.github.dirtyredz.evileyeclient.screens.advancements.layout;

import io.github.dirtyredz.evileyeclient.screens.advancements.AdvancementSettings.CriteriaDetail;
import io.github.dirtyredz.evileyeclient.screens.advancements.layout.CriteriaList.Cell;
import io.github.dirtyredz.evileyeclient.screens.advancements.layout.CriteriaList.Criterion;
import io.github.dirtyredz.evileyeclient.screens.advancements.layout.CriteriaList.Grid;
import io.github.dirtyredz.evileyeclient.screens.advancements.layout.CriteriaList.Kind;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CriteriaListTest {
    private static final List<Criterion> CRITERIA = List.of(
            new Criterion("a", true), new Criterion("b", false), new Criterion("c", true), new Criterion("d", false));

    @Test
    void offListsNothing() {
        assertTrue(CriteriaList.cells(CriteriaDetail.OFF, CRITERIA).isEmpty());
        assertFalse(CriteriaList.applies(CriteriaDetail.OFF, 4, false));
    }

    @Test
    void defaultListsObtainedAndCountsTheRest() {
        assertEquals(List.of(
                new Cell(Kind.OBTAINED, "a", 0),
                new Cell(Kind.OBTAINED, "c", 0),
                new Cell(Kind.REMAINING, "", 2)), CriteriaList.cells(CriteriaDetail.DEFAULT, CRITERIA));
    }

    @Test
    void spoilerListsOnlyTheMissingOnes() {
        assertEquals(List.of(
                new Cell(Kind.UNOBTAINED, "b", 0),
                new Cell(Kind.UNOBTAINED, "d", 0)), CriteriaList.cells(CriteriaDetail.SPOILER, CRITERIA));
    }

    @Test
    void allListsBothInOrder() {
        assertEquals(List.of(
                new Cell(Kind.OBTAINED, "a", 0),
                new Cell(Kind.UNOBTAINED, "b", 0),
                new Cell(Kind.OBTAINED, "c", 0),
                new Cell(Kind.UNOBTAINED, "d", 0)), CriteriaList.cells(CriteriaDetail.ALL, CRITERIA));
    }

    @Test
    void nothingMissingMeansNoSummaryLine() {
        List<Criterion> done = List.of(new Criterion("a", true), new Criterion("b", true));
        assertEquals(2, CriteriaList.cells(CriteriaDetail.DEFAULT, done).size());
    }

    @Test
    void onlyPartlyFinishedMultiCriterionAdvancementsApply() {
        assertTrue(CriteriaList.applies(CriteriaDetail.DEFAULT, 2, false));
        assertFalse(CriteriaList.applies(CriteriaDetail.DEFAULT, 1, false));
        assertFalse(CriteriaList.applies(CriteriaDetail.ALL, 5, true));
    }

    @Test
    void shiftOnlyMattersWhenRequired() {
        assertTrue(CriteriaList.visible(false, false));
        assertTrue(CriteriaList.visible(false, true));
        assertFalse(CriteriaList.visible(true, false));
        assertTrue(CriteriaList.visible(true, true));
    }

    @Test
    void gridUsesAsManyColumnsAsFit() {
        Grid grid = CriteriaList.grid(new int[]{10, 10, 10, 10}, 25);
        assertEquals(2, grid.columns());
        assertEquals(2, grid.rows());
        assertEquals(20, grid.width());
        assertEquals(2, grid.cellIndex(1, 0));
    }

    @Test
    void gridFallsBackToOneWideColumn() {
        Grid grid = CriteriaList.grid(new int[]{80, 90}, 40);
        assertEquals(1, grid.columns());
        assertEquals(2, grid.rows());
        assertArrayEquals(new int[]{90}, grid.columnWidths());
    }

    @Test
    void gridColumnsTakeTheirWidestCell() {
        Grid grid = CriteriaList.grid(new int[]{5, 30, 7, 6, 8}, 1000);
        // five cells: one row of five columns is the shortest grid
        assertEquals(1, grid.rows());
        assertEquals(5, grid.columns());
        assertEquals(56, grid.width());
    }

    @Test
    void emptyGrid() {
        assertEquals(Grid.EMPTY, CriteriaList.grid(new int[0], 100));
    }

    @Test
    void pageCountRoundsUp() {
        assertEquals(1, CriteriaList.pageCount(5, 5));
        assertEquals(2, CriteriaList.pageCount(6, 5));
        assertEquals(1, CriteriaList.pageCount(0, 5));
        assertEquals(3, CriteriaList.pageCount(3, 0));
    }

    @Test
    void rotationAdvancesAndWraps() {
        int step = CriteriaList.ticksPerPage(3);
        assertEquals(66, step);
        assertEquals(0, CriteriaList.page(0, 3, 3));
        assertEquals(0, CriteriaList.page(step - 1, 3, 3));
        assertEquals(1, CriteriaList.page(step, 3, 3));
        assertEquals(2, CriteriaList.page(2L * step, 3, 3));
        assertEquals(0, CriteriaList.page(3L * step, 3, 3));
        assertEquals(0, CriteriaList.page(9999, 1, 3));
    }

    @Test
    void fasterSpeedPagesSooner() {
        assertTrue(CriteriaList.ticksPerPage(10) < CriteriaList.ticksPerPage(1));
        assertEquals(CriteriaList.ticksPerPage(10), CriteriaList.ticksPerPage(99));
        assertEquals(CriteriaList.ticksPerPage(1), CriteriaList.ticksPerPage(-4));
    }

    @Test
    void prettyNamesDropTheNamespaceAndCapitalise() {
        assertEquals("Snowy Plains", CriteriaList.prettyName("minecraft:snowy_plains"));
        assertEquals("Zombie", CriteriaList.prettyName("zombie"));
        assertEquals("Zombie Villager", CriteriaList.prettyName("zombie_villager"));
    }
}
