package io.github.dirtyredz.evileyeclient.inventory.gestures;

import io.github.dirtyredz.evileyeclient.inventory.gestures.GestureSettings.ScrollDirection;
import io.github.dirtyredz.evileyeclient.inventory.gestures.GestureSettings.SearchOrder;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Wheel planning against a fixed board; clicks are recorded as "position:button". */
class WheelMoverTest {
    private static final class Board implements WheelBoard {
        final List<SlotFacts> slots;
        final Cursor cursor;
        final List<String> log = new ArrayList<>();

        Board(Cursor cursor, SlotFacts... slots) {
            this.slots = List.of(slots);
            this.cursor = cursor;
        }

        @Override
        public List<SlotFacts> slots() {
            return slots;
        }

        @Override
        public Cursor cursor() {
            return cursor;
        }

        @Override
        public void click(int position, Click click) {
            log.add(position + ":" + click.button() + (click.quickMove() ? "s" : ""));
        }
    }

    private static SlotFacts chest(Object key, int count, int y) {
        return new SlotFacts(false, y, false, false, key, count, 64, 64, true, true);
    }

    private static SlotFacts mine(Object key, int count, int y) {
        return new SlotFacts(true, y, false, false, key, count, 64, 64, true, true);
    }

    private static GestureSettings settings(ScrollDirection dir, SearchOrder order) {
        return new GestureSettings(true, true, true, true, order, dir, GestureSettings.ItemScaling.PROPORTIONAL);
    }

    @Test
    void scrollDownPushesOneItemIntoMatchingStack() {
        Board board = new Board(Cursor.EMPTY, chest("stone", 10, 0), mine("stone", 5, 100), mine(null, 0, 100));
        assertTrue(new WheelMover(board, settings(ScrollDirection.NORMAL, SearchOrder.LAST_TO_FIRST)).move(0, -1));
        assertEquals(List.of("0:0", "1:1", "0:0"), board.log);
    }

    @Test
    void scrollUpPullsFromSearchOrderFirstMatch() {
        Board last = new Board(Cursor.EMPTY, chest("stone", 10, 0), mine("stone", 5, 100), mine("stone", 7, 100));
        assertTrue(new WheelMover(last, settings(ScrollDirection.NORMAL, SearchOrder.LAST_TO_FIRST)).move(0, 1));
        assertEquals(List.of("2:0", "0:1", "2:0"), last.log);
        Board first = new Board(Cursor.EMPTY, chest("stone", 10, 0), mine("stone", 5, 100), mine("stone", 7, 100));
        new WheelMover(first, settings(ScrollDirection.NORMAL, SearchOrder.FIRST_TO_LAST)).move(0, 1);
        assertEquals(List.of("1:0", "0:1", "1:0"), first.log);
    }

    @Test
    void invertedFlipsDirection() {
        Board board = new Board(Cursor.EMPTY, chest("stone", 10, 0), mine("stone", 5, 100));
        new WheelMover(board, settings(ScrollDirection.INVERTED, SearchOrder.LAST_TO_FIRST)).move(0, 1);
        assertEquals(List.of("0:0", "1:1", "0:0"), board.log);
    }

    @Test
    void positionAwareFlipsWhenOtherInventoryIsAbove() {
        Board board = new Board(Cursor.EMPTY, mine("stone", 10, 100), chest("stone", 5, 0));
        new WheelMover(board, settings(ScrollDirection.INVENTORY_POSITION_AWARE, SearchOrder.LAST_TO_FIRST)).move(0, 1);
        assertEquals(List.of("0:0", "1:1", "0:0"), board.log);
    }

    @Test
    void nothingToDoIsNotHandled() {
        GestureSettings s = settings(ScrollDirection.NORMAL, SearchOrder.LAST_TO_FIRST);
        Board noRoom = new Board(Cursor.EMPTY, chest("stone", 10, 0), mine("dirt", 5, 100));
        assertFalse(new WheelMover(noRoom, s).move(0, 1));
        Board emptyHover = new Board(Cursor.EMPTY, chest(null, 0, 0), mine("dirt", 5, 100));
        assertFalse(new WheelMover(emptyHover, s).move(0, -1));
        Board sameOnCursor = new Board(new Cursor("stone", 3, 64, false), chest("stone", 10, 0), mine(null, 0, 100));
        assertFalse(new WheelMover(sameOnCursor, s).move(0, -1));
        assertTrue(noRoom.log.isEmpty() && emptyHover.log.isEmpty() && sameOnCursor.log.isEmpty());
    }

    @Test
    void pushTargetsPreferPartialStacksThenEmptySlots() {
        List<SlotFacts> slots = List.of(chest("stone", 10, 0), mine(null, 0, 1), mine("stone", 60, 1), mine("stone", 64, 1));
        assertEquals(List.of(2, 1), WheelMover.pushTargets(slots, slots.get(0), 8, false));
        assertEquals(List.of(2), WheelMover.pushTargets(slots, slots.get(0), 3, false));
        List<SlotFacts> tight = List.of(chest("stone", 10, 0), mine("stone", 63, 1));
        assertNull(WheelMover.pushTargets(tight, tight.get(0), 5, true));
    }

    @Test
    void emptyTargetsMustAcceptTheItem() {
        SlotFacts refuses = new SlotFacts(true, 1, false, false, null, 0, 64, 64, false, true);
        List<SlotFacts> slots = List.of(chest("stone", 10, 0), refuses);
        assertEquals(List.of(), WheelMover.pushTargets(slots, slots.get(0), 1, false));
    }

    private static SlotFacts ignoredMine(Object key, int count, int y) {
        return new SlotFacts(true, y, true, false, key, count, 64, 64, true, true);
    }

    @Test
    void ignoredSlotsAreNeverClickedAsSourceOrDestination() {
        GestureSettings s = settings(ScrollDirection.NORMAL, SearchOrder.LAST_TO_FIRST);
        Board push = new Board(Cursor.EMPTY, chest("stone", 10, 0), ignoredMine("stone", 5, 100),
                ignoredMine(null, 0, 100), mine("stone", 3, 100));
        assertTrue(new WheelMover(push, s).move(0, -1));
        assertEquals(List.of("0:0", "3:1", "0:0"), push.log);

        Board pull = new Board(Cursor.EMPTY, chest("stone", 10, 0), mine("stone", 5, 100), ignoredMine("stone", 7, 100));
        assertTrue(new WheelMover(pull, s).move(0, 1));
        assertEquals(List.of("1:0", "0:1", "1:0"), pull.log);

        Board onlyIgnored = new Board(Cursor.EMPTY, chest("stone", 10, 0), ignoredMine("stone", 5, 100), ignoredMine(null, 0, 100));
        assertFalse(new WheelMover(onlyIgnored, s).move(0, -1));
        assertFalse(new WheelMover(onlyIgnored, s).move(0, 1));
        assertTrue(onlyIgnored.log.isEmpty());

        Board hoverIgnored = new Board(Cursor.EMPTY, ignoredMine("stone", 5, 100), chest("stone", 10, 0));
        assertFalse(new WheelMover(hoverIgnored, s).move(0, -1));
        assertTrue(hoverIgnored.log.isEmpty());
    }
}
