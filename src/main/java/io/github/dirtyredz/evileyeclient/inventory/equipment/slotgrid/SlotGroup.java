package io.github.dirtyredz.evileyeclient.inventory.equipment.slotgrid;

import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentLayout;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentLayout.Rect;

import java.util.ArrayList;
import java.util.List;

/**
 * A rectangular block of 18px slot cells painted as one CozyUI-style grid: checkerboard shading plus a thin
 * rounded outline around the whole block. Pure geometry; {@link SlotGroupPainter} draws it. Coordinates are
 * panel-relative; {@code phase} keeps the checkerboard continuous when a grid is split into several groups.
 *
 * <p>The outline mirrors CozyUI's inventory background: it sits one pixel outside the cells on the top, left and
 * right, and overwrites the last row's separator line at the bottom, so the outline is
 * {@code columns*18+2} wide and {@code rows*18+1} tall.
 */
public record SlotGroup(int x, int y, int columns, int rows, int phase) {
    public static final int CELL = EquipmentLayout.SLOT;
    /** Side of the square at each outline corner that holds the rounded arc (CozyUI's arc spans about 3 pixels). */
    public static final int CORNER = 4;

    public enum Corner { TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT }

    /** Shading of the cell at ({@code column},{@code row}) inside the group: even parity is the light cell. */
    public boolean light(int column, int row) {
        return ((column + row + phase) & 1) == 0;
    }

    /**
     * The cell's paint rectangle. Every row but the last is 18 tall (17 of cell plus the separator line); the last
     * is 17, because the outline's bottom edge takes the row the separator would have used.
     */
    public Rect cell(int column, int row) {
        return new Rect(x + column * CELL, y + row * CELL, CELL, row == rows - 1 ? CELL - 1 : CELL);
    }

    /** The outline's outer rectangle. */
    public Rect border() {
        return new Rect(x - 1, y - 1, columns * CELL + 2, rows * CELL + 1);
    }

    /** The {@code CORNER}-square at {@code corner} of {@link #border()}. */
    public Rect corner(Corner corner) {
        Rect b = border();
        int cx = corner == Corner.TOP_LEFT || corner == Corner.BOTTOM_LEFT ? b.x() : b.right() - CORNER;
        int cy = corner == Corner.TOP_LEFT || corner == Corner.TOP_RIGHT ? b.y() : b.bottom() - CORNER;
        return new Rect(cx, cy, CORNER, CORNER);
    }

    /** One-pixel straight edges between the corners. */
    public Rect top() {
        Rect b = border();
        return new Rect(b.x() + CORNER, b.y(), b.width() - 2 * CORNER, 1);
    }

    public Rect bottom() {
        Rect b = border();
        return new Rect(b.x() + CORNER, b.bottom() - 1, b.width() - 2 * CORNER, 1);
    }

    public Rect left() {
        Rect b = border();
        return new Rect(b.x(), b.y() + CORNER, 1, b.height() - 2 * CORNER);
    }

    public Rect right() {
        Rect b = border();
        return new Rect(b.right() - 1, b.y() + CORNER, 1, b.height() - 2 * CORNER);
    }

    /** Crafting arrow size (CozyUI/vanilla inventory art) and its placement relative to the result slot cell. */
    public static final int ARROW_WIDTH = 12;
    public static final int ARROW_HEIGHT = 10;

    /** Where the arrow goes: three pixels clear of the result outline, four pixels below the result cell top. */
    public static Rect craftingArrow(Rect resultCell) {
        return new Rect(resultCell.x() - 4 - ARROW_WIDTH, resultCell.y() + 4, ARROW_WIDTH, ARROW_HEIGHT);
    }

    /**
     * The curio grid's groups for {@code count} filled cells in row-major order from {@code origin}: the full rows
     * as one block and a trailing partial row as its own, with the checkerboard continuing across the split.
     */
    public static List<SlotGroup> curios(Rect origin, int columns, int count) {
        List<SlotGroup> out = new ArrayList<>();
        int full = count / columns;
        int rest = count % columns;
        if (full > 0) {
            out.add(new SlotGroup(origin.x(), origin.y(), columns, full, 0));
        }
        if (rest > 0) {
            out.add(new SlotGroup(origin.x(), origin.y() + full * CELL, rest, 1, full & 1));
        }
        return out;
    }
}
