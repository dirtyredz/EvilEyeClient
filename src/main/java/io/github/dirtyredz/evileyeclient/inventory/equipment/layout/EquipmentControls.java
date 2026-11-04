package io.github.dirtyredz.evileyeclient.inventory.equipment.layout;

import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentLayout.Rect;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentLayout.Size;

/**
 * The shared curio row scroll: wheel over either grid or gutter, click or drag in a gutter. One input event moves the
 * viewport at most once; the screen relocates the slots when {@link #scroll()} changes.
 */
final class EquipmentControls {
    private int scroll;
    private int rows;
    private boolean dragging;

    int scroll() {
        return scroll;
    }

    /** New content or a resize: keep the first visible row in range. Returns true when it moved. */
    boolean setRows(int rows) {
        this.rows = rows;
        return setScroll(scroll);
    }

    boolean scrollable() {
        return rows > EquipmentLayout.ROWS;
    }

    boolean setScroll(int value) {
        int next = EquipmentViewport.clamp(value, rows, EquipmentLayout.ROWS);
        boolean moved = next != scroll;
        scroll = next;
        return moved;
    }

    /** Whether panel-relative {@code (x, y)} is over the curio grids or gutters (where the wheel scrolls). */
    static boolean overAccessories(Size size, double x, double y) {
        return EquipmentLayout.leftGrid(size).contains(x, y) || EquipmentLayout.rightGrid(size).contains(x, y)
                || EquipmentLayout.leftGutter(size).contains(x, y) || EquipmentLayout.rightGutter(size).contains(x, y);
    }

    static boolean overGutter(Size size, double x, double y) {
        return EquipmentLayout.leftGutter(size).contains(x, y) || EquipmentLayout.rightGutter(size).contains(x, y);
    }

    boolean wheel(double delta) {
        return scrollable() && setScroll(scroll - (int) Math.signum(delta));
    }

    /** A press in a gutter jumps the thumb there and starts a drag. */
    boolean press(Size size, double x, double y) {
        if (!scrollable() || !overGutter(size, x, y)) {
            return false;
        }
        dragging = true;
        drag(size, y);
        return true;
    }

    boolean drag(Size size, double y) {
        if (!dragging) {
            return false;
        }
        Rect gutter = EquipmentLayout.leftGutter(size);
        double fraction = (y - gutter.y()) / (double) gutter.height();
        return setScroll((int) Math.round(fraction * (rows - EquipmentLayout.ROWS)));
    }

    boolean release() {
        boolean was = dragging;
        dragging = false;
        return was;
    }
}
