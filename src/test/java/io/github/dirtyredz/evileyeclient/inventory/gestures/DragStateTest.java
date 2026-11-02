package io.github.dirtyredz.evileyeclient.inventory.gestures;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The first-slot rule and button bookkeeping of a press-and-drag. */
class DragStateTest {
    private final Object a = new Object();
    private final Object b = new Object();
    private final Object c = new Object();

    @Test
    void rightDragTakesOverOnceAndReportsTheOriginalSlot() {
        DragState<Object> state = new DragState<>();
        state.press(1, a, false, true);
        assertNull(state.drag(1, a));
        DragState.Step<Object> first = state.drag(1, b);
        assertTrue(first.takeOverRight());
        assertSame(a, first.original());
        assertSame(b, first.entered());
        DragState.Step<Object> second = state.drag(1, c);
        assertFalse(second.takeOverRight());
        assertNull(second.original());
    }

    @Test
    void rightPressNeedsAnItemAndTheSetting() {
        DragState<Object> state = new DragState<>();
        state.press(1, a, true, true);
        assertFalse(state.rightDragActive());
        state.press(1, a, false, false);
        assertFalse(state.rightDragActive());
        state.press(1, a, false, true);
        assertTrue(state.rightDragActive());
        state.release(1);
        assertFalse(state.rightDragActive());
    }

    @Test
    void leftDragOnlyWhenPressedWithEmptyCursor() {
        DragState<Object> state = new DragState<>();
        state.press(0, a, false, true);
        assertFalse(state.leftDragActive());
        state.press(0, a, true, true);
        assertTrue(state.leftDragActive());
        assertFalse(state.drag(0, b).takeOverRight());
        state.release(0);
        assertFalse(state.leftDragActive());
    }

    @Test
    void resetDropsTheRememberedPress() {
        DragState<Object> state = new DragState<>();
        state.press(1, a, false, true);
        state.press(0, a, true, true);
        assertTrue(state.rightDragActive());
        assertTrue(state.leftDragActive());
        state.reset();
        assertFalse(state.rightDragActive());
        assertFalse(state.leftDragActive());
        assertNull(state.drag(1, null));
        DragState.Step<Object> step = state.drag(1, b);
        assertFalse(step.takeOverRight());
        assertNull(step.original());
        assertSame(b, step.entered());
    }

    @Test
    void leavingToNoSlotStillTakesOver() {
        DragState<Object> state = new DragState<>();
        state.press(1, a, false, true);
        DragState.Step<Object> step = state.drag(1, null);
        assertTrue(step.takeOverRight());
        assertSame(a, step.original());
        assertNull(step.entered());
    }
}
