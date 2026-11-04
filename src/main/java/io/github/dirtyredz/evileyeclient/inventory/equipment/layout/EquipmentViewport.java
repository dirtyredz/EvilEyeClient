package io.github.dirtyredz.evileyeclient.inventory.equipment.layout;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Curio grid arrangement and scrolling. Pure. Slots pair up by (type, index): the functional slot sits in the left
 * grid and its cosmetic counterpart in the same row and column of the right grid. Types keep upstream order, each type
 * starts a new row, and nothing is grouped by an invented taxonomy, so unknown modded types show like any other. Both
 * grids share one row scroll.
 */
public final class EquipmentViewport {
    /** One curio slot from the menu description. */
    public record Entry(int menuIndex, String identifier, int index, boolean cosmetic) {
    }

    /** A functional slot and its cosmetic counterpart; -1 where the menu has none. */
    public record Pair(String identifier, int index, int functional, int cosmetic) {
    }

    /** Where a pair sits in the grids. */
    public record Cell(int row, int column, Pair pair) {
    }

    private EquipmentViewport() {
    }

    /** Pairs entries by (type, index), keeping first-appearance order. */
    public static List<Pair> pair(List<Entry> entries) {
        Map<String, int[]> slots = new LinkedHashMap<>();
        Map<String, String> identifiers = new LinkedHashMap<>();
        Map<String, Integer> indices = new LinkedHashMap<>();
        for (Entry entry : entries) {
            String key = entry.identifier() + '\u0000' + entry.index();
            int[] pair = slots.computeIfAbsent(key, k -> new int[]{-1, -1});
            identifiers.putIfAbsent(key, entry.identifier());
            indices.putIfAbsent(key, entry.index());
            pair[entry.cosmetic() ? 1 : 0] = entry.menuIndex();
        }
        List<Pair> out = new ArrayList<>(slots.size());
        slots.forEach((key, pair) -> out.add(new Pair(identifiers.get(key), indices.get(key), pair[0], pair[1])));
        return out;
    }

    /** Lays pairs out {@code columns} wide; a new type starts a new row. */
    public static List<Cell> arrange(List<Pair> pairs, int columns) {
        List<Cell> cells = new ArrayList<>(pairs.size());
        int row = -1;
        int column = columns;
        String type = null;
        for (Pair pair : pairs) {
            if (!pair.identifier().equals(type) || column >= columns) {
                row++;
                column = 0;
                type = pair.identifier();
            }
            cells.add(new Cell(row, column++, pair));
        }
        return cells;
    }

    public static int rows(List<Cell> cells) {
        return cells.isEmpty() ? 0 : cells.get(cells.size() - 1).row() + 1;
    }

    /** First visible row, kept in range after the content or the window changed. */
    public static int clamp(int scroll, int rows, int visibleRows) {
        return Math.max(0, Math.min(scroll, rows - visibleRows));
    }

    public static boolean visible(Cell cell, int scroll, int visibleRows) {
        return cell.row() >= scroll && cell.row() < scroll + visibleRows;
    }
}
