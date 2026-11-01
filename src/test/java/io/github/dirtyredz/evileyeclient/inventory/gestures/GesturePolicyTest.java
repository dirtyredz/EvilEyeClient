package io.github.dirtyredz.evileyeclient.inventory.gestures;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Which clicks a drag issues: spread one item, gather, or shift-click. */
class GesturePolicyTest {
    private static final GestureSettings ON = GestureSettings.DEFAULT;
    private static final Cursor STONES = new Cursor("stone", 10, 64, false);

    private static SlotFacts slot(Object key, int count) {
        return new SlotFacts(true, 0, false, false, key, count, 64, 64, true, true);
    }

    @Test
    void rightSpreadFillsEmptyAndMatchingNotFull() {
        assertEquals(List.of(Click.RIGHT), GesturePolicy.rightSpread(slot(null, 0), STONES));
        assertEquals(List.of(Click.RIGHT), GesturePolicy.rightSpread(slot("stone", 63), STONES));
        assertEquals(List.of(), GesturePolicy.rightSpread(slot("stone", 64), STONES));
        assertEquals(List.of(), GesturePolicy.rightSpread(slot("dirt", 1), STONES));
    }

    @Test
    void rightSpreadNeedsCursorAndSkipsOutputsAndBundleIgnoresStacking() {
        assertEquals(List.of(), GesturePolicy.rightSpread(slot(null, 0), Cursor.EMPTY));
        assertEquals(List.of(), GesturePolicy.rightSpread(null, STONES));
        SlotFacts output = new SlotFacts(false, 0, false, true, null, 0, 64, 64, true, true);
        assertEquals(List.of(), GesturePolicy.rightSpread(output, STONES));
        assertEquals(List.of(Click.RIGHT), GesturePolicy.rightSpread(slot("dirt", 64), new Cursor("bundle", 1, 1, true)));
    }

    @Test
    void gatherClicksTwiceWhenItFits() {
        assertEquals(List.of(Click.LEFT, Click.LEFT), GesturePolicy.leftDrag(slot("stone", 20), STONES, false, true, ON));
        assertEquals(List.of(), GesturePolicy.leftDrag(slot("stone", 60), STONES, false, true, ON));
        assertEquals(List.of(), GesturePolicy.leftDrag(slot("dirt", 5), STONES, false, true, ON));
        assertEquals(List.of(), GesturePolicy.leftDrag(slot(null, 0), STONES, false, true, ON));
    }

    @Test
    void gatherFromResultSlotClicksOnce() {
        SlotFacts output = new SlotFacts(false, 0, false, true, "stone", 4, 64, 64, false, false);
        assertEquals(List.of(Click.LEFT), GesturePolicy.leftDrag(output, STONES, false, true, ON));
    }

    @Test
    void shiftQuickMovesMatchingWithItemAndAnyWithout() {
        assertEquals(List.of(Click.SHIFT_LEFT), GesturePolicy.leftDrag(slot("stone", 60), STONES, true, true, ON));
        assertEquals(List.of(), GesturePolicy.leftDrag(slot("dirt", 5), STONES, true, true, ON));
        assertEquals(List.of(Click.SHIFT_LEFT), GesturePolicy.leftDrag(slot("dirt", 5), Cursor.EMPTY, true, true, ON));
        assertEquals(List.of(), GesturePolicy.leftDrag(slot("dirt", 5), Cursor.EMPTY, false, true, ON));
    }

    @Test
    void settingsAndPressStateGateTheLeftDrag() {
        GestureSettings noItem = new GestureSettings(true, false, true, true, ON.wheelSearchOrder(),
                ON.wheelScrollDirection(), ON.wheelItemScaling());
        GestureSettings noEmpty = new GestureSettings(true, true, false, true, ON.wheelSearchOrder(),
                ON.wheelScrollDirection(), ON.wheelItemScaling());
        assertEquals(List.of(), GesturePolicy.leftDrag(slot("stone", 5), STONES, false, true, noItem));
        assertEquals(List.of(), GesturePolicy.leftDrag(slot("stone", 5), Cursor.EMPTY, true, true, noEmpty));
        assertEquals(List.of(), GesturePolicy.leftDrag(slot("stone", 5), STONES, false, false, ON));
    }
}
