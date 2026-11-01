package io.github.dirtyredz.evileyeclient.screens.advancements.layout;

import io.github.dirtyredz.evileyeclient.screens.advancements.AdvancementSettings.CriteriaDetail;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Which criteria the hover tooltip lists, how they flow into a grid, and how a grid that is too tall pages.
 * Pure; unit-tested.
 */
public final class CriteriaList {
    private static final int BASE_TICKS_PER_PAGE = 200;

    private CriteriaList() {
    }

    /** What a cell stands for. */
    public enum Kind {
        OBTAINED,
        UNOBTAINED,
        /** A summary line: how many criteria are still missing (when unobtained ones are hidden). */
        REMAINING
    }

    /** One criterion of an advancement and whether the player has it. */
    public record Criterion(String name, boolean obtained) {
    }

    /** One tooltip cell; {@code remaining} is only meaningful for {@link Kind#REMAINING}. */
    public record Cell(Kind kind, String name, int remaining) {
    }

    /** Column-major arrangement: cell {@code c * rows + r} sits in column {@code c}, row {@code r}. */
    public record Grid(int columns, int rows, int[] columnWidths) {
        public static final Grid EMPTY = new Grid(0, 0, new int[0]);

        public int width() {
            int total = 0;
            for (int width : columnWidths) {
                total += width;
            }
            return total;
        }

        public int cellIndex(int column, int row) {
            return column * rows + row;
        }
    }

    /** Whether an advancement gets a criteria list at all. */
    public static boolean applies(CriteriaDetail mode, int requirementCount, boolean done) {
        return mode != CriteriaDetail.OFF && !done && requirementCount > 1;
    }

    /** Whether the list is on screen right now. */
    public static boolean visible(boolean requiresShift, boolean shiftDown) {
        return !requiresShift || shiftDown;
    }

    /** The cells for one advancement, obtained ones first as listed, then missing ones, then the summary. */
    public static List<Cell> cells(CriteriaDetail mode, List<Criterion> criteria) {
        List<Cell> cells = new ArrayList<>();
        int missing = 0;
        for (Criterion criterion : criteria) {
            if (criterion.obtained()) {
                if (mode.showObtained()) {
                    cells.add(new Cell(Kind.OBTAINED, criterion.name(), 0));
                }
            } else {
                missing++;
                if (mode.showUnobtained()) {
                    cells.add(new Cell(Kind.UNOBTAINED, criterion.name(), 0));
                }
            }
        }
        if (mode != CriteriaDetail.OFF && !mode.showUnobtained() && missing > 0) {
            cells.add(new Cell(Kind.REMAINING, "", missing));
        }
        return cells;
    }

    /**
     * The widest column count that still fits {@code maxWidth} and shortens the grid: more columns only count
     * while they reduce the number of rows. A single column is always allowed, even if it is too wide.
     */
    public static Grid grid(int[] cellWidths, int maxWidth) {
        int count = cellWidths.length;
        if (count == 0) {
            return Grid.EMPTY;
        }
        Grid best = null;
        for (int columns = 1; columns <= count; columns++) {
            int rows = (count + columns - 1) / columns;
            if (best != null && rows >= best.rows()) {
                continue;
            }
            Grid candidate = arrange(cellWidths, rows);
            if (best == null || candidate.width() <= maxWidth) {
                best = candidate;
            }
        }
        return best;
    }

    private static Grid arrange(int[] cellWidths, int rows) {
        int columns = (cellWidths.length + rows - 1) / rows;
        int[] widths = new int[columns];
        for (int i = 0; i < cellWidths.length; i++) {
            widths[i / rows] = Math.max(widths[i / rows], cellWidths[i]);
        }
        return new Grid(columns, rows, widths);
    }

    /** Pages needed to show {@code rows} rows with room for {@code maxRows}. */
    public static int pageCount(int rows, int maxRows) {
        return Math.max(1, (rows + Math.max(1, maxRows) - 1) / Math.max(1, maxRows));
    }

    /** Ticks each page stays up; faster at higher speeds (1..10). */
    public static int ticksPerPage(int speed) {
        return Math.max(1, BASE_TICKS_PER_PAGE / Math.max(1, Math.min(10, speed)));
    }

    /** Which page shows at {@code ticks} (any monotonic 20 Hz clock). */
    public static int page(long ticks, int pages, int speed) {
        if (pages <= 1) {
            return 0;
        }
        return (int) ((Math.max(0, ticks) / ticksPerPage(speed)) % pages);
    }

    /** A readable name for a raw criterion such as {@code minecraft:snowy_plains}. */
    public static String prettyName(String raw) {
        String path = raw.substring(raw.indexOf(':') + 1);
        String[] words = path.split("[_/\\s]+");
        StringBuilder out = new StringBuilder();
        for (String word : words) {
            if (word.isEmpty()) {
                continue;
            }
            if (out.length() > 0) {
                out.append(' ');
            }
            out.append(word.substring(0, 1).toUpperCase(Locale.ROOT)).append(word.substring(1));
        }
        return out.length() == 0 ? raw : out.toString();
    }
}
