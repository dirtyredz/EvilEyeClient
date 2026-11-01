package io.github.dirtyredz.evileyeclient.inventory.gestures;

import io.github.dirtyredz.evileyeclient.inventory.gestures.GestureSettings.SearchOrder;

import java.util.ArrayList;
import java.util.List;

/**
 * Moves items one by one between the player inventory and the other inventory using only plain clicks: lift a
 * stack, right-click single items into the target slots, put the rest back. The menu validates every click, so
 * nothing here can create or lose items.
 */
public final class WheelMover {
    private final WheelBoard board;
    private final GestureSettings settings;
    private int clicks;

    public WheelMover(WheelBoard board, GestureSettings settings) {
        this.board = board;
        this.settings = settings;
    }

    /**
     * Whether scrolling {@code steps} (negative: down) over the slot at {@code selected} does anything.
     *
     * @return true when at least one click was issued
     */
    public boolean move(int selected, int steps) {
        clicks = 0;
        List<SlotFacts> slots = board.slots();
        SlotFacts slot = slots.get(selected);
        if (slot.ignored() || slot.empty() || steps == 0) {
            return false;
        }
        boolean push = pushes(steps, selected, slots);
        Cursor cursor = board.cursor();
        int amount = Math.abs(steps);
        if (slot.craftingOutput()) {
            moveFromOutput(selected, slot, cursor, push, amount);
        } else if (!cursor.empty() && SlotFacts.compatible(slot.key(), cursor.key())) {
            return false;
        } else if (push) {
            push(selected, slot, cursor, amount);
        } else {
            pull(selected, cursor, amount);
        }
        return clicks > 0;
    }

    private boolean pushes(int steps, int selected, List<SlotFacts> slots) {
        boolean push = steps < 0;
        if (settings.wheelScrollDirection().positionAware() && otherInventoryIsAbove(slots.get(selected), slots)) {
            push = !push;
        }
        return settings.wheelScrollDirection().inverted() ? !push : push;
    }

    /** Result slots: each step crafts once, and with an empty cursor the result is distributed whole. */
    private void moveFromOutput(int selected, SlotFacts slot, Cursor cursor, boolean push, int amount) {
        if (!SlotFacts.compatible(slot.key(), cursor.key())) {
            return;
        }
        if (!cursor.empty()) {
            for (int i = 0; i < amount; i++) {
                click(selected, Click.LEFT);
            }
            return;
        }
        if (!push) {
            return;
        }
        for (int i = 0; i < amount; i++) {
            List<SlotFacts> slots = board.slots();
            List<Integer> targets = pushTargets(slots, slots.get(selected), slot.count(), true);
            if (targets == null) {
                return;
            }
            click(selected, Click.LEFT);
            for (int t = 0; t < targets.size(); t++) {
                int target = targets.get(t);
                if (t == targets.size() - 1) {
                    click(target, Click.LEFT);
                } else {
                    SlotFacts facts = slots.get(target);
                    repeat(target, Click.RIGHT, facts.maxStack() - facts.count());
                }
            }
        }
    }

    private void push(int selected, SlotFacts slot, Cursor cursor, int amount) {
        if (!cursor.empty() && !slot.placeCursor()) {
            return;
        }
        int remaining = Math.min(amount, slot.count());
        List<SlotFacts> slots = board.slots();
        List<Integer> targets = pushTargets(slots, slot, remaining, false);
        if (targets.isEmpty()) {
            return;
        }
        click(selected, Click.LEFT);
        for (int target : targets) {
            SlotFacts facts = slots.get(target);
            int times = Math.min(facts.maxStack() - facts.count(), remaining);
            remaining -= times;
            repeat(target, Click.RIGHT, times);
        }
        click(selected, Click.LEFT);
    }

    private void pull(int selected, Cursor cursor, int amount) {
        SlotFacts first = board.slots().get(selected);
        int room = first.maxStack() - first.count();
        amount = Math.min(amount, room);
        while (amount > 0) {
            List<SlotFacts> slots = board.slots();
            SlotFacts slot = slots.get(selected);
            int target = pullTarget(slots, slot);
            if (target < 0) {
                return;
            }
            SlotFacts source = slots.get(target);
            if (source.craftingOutput()) {
                if (room < source.count()) {
                    return;
                }
                room -= source.count();
                amount = Math.min(amount - 1, room);
                if (!cursor.empty() && !slot.placeCursor()) {
                    return;
                }
                click(selected, Click.LEFT);
                click(target, Click.LEFT);
                click(selected, Click.LEFT);
            } else {
                int taken = Math.min(amount, source.count());
                room -= taken;
                amount -= taken;
                if (!cursor.empty() && !source.placeCursor()) {
                    return;
                }
                click(target, Click.LEFT);
                if (taken == source.count()) {
                    click(selected, Click.LEFT);
                } else {
                    repeat(selected, Click.RIGHT, taken);
                }
                click(target, Click.LEFT);
            }
        }
    }

    /** The first stack on the other side that stacks with the hovered one, in the configured search order. */
    private int pullTarget(List<SlotFacts> slots, SlotFacts selected) {
        boolean first = settings.wheelSearchOrder() == SearchOrder.FIRST_TO_LAST;
        boolean wantPlayer = !selected.playerInventory();
        for (int n = 0; n < slots.size(); n++) {
            int i = first ? n : slots.size() - 1 - n;
            SlotFacts slot = slots.get(i);
            if (!slot.ignored() && slot.playerInventory() == wantPlayer && !slot.empty()
                    && SlotFacts.compatible(selected.key(), slot.key())) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Slots on the other side that can take {@code count} items: partly filled matching stacks first, then empty
     * slots that accept the item, in menu order. {@code null} when all must fit and cannot.
     */
    static List<Integer> pushTargets(List<SlotFacts> slots, SlotFacts selected, int count, boolean mustFitAll) {
        boolean wantPlayer = !selected.playerInventory();
        List<Integer> partial = new ArrayList<>();
        List<Integer> empty = new ArrayList<>();
        for (int i = 0; i < slots.size() && count > 0; i++) {
            SlotFacts slot = slots.get(i);
            if (slot.ignored() || slot.playerInventory() != wantPlayer || slot.craftingOutput()) {
                continue;
            }
            if (slot.empty()) {
                if (slot.placeSelected()) {
                    empty.add(i);
                }
            } else if (SlotFacts.compatible(selected.key(), slot.key()) && slot.count() < slot.maxStack()) {
                partial.add(i);
                count -= Math.min(count, slot.maxStack() - slot.count());
            }
        }
        for (int i = 0; i < empty.size() && count > 0; i++) {
            partial.add(empty.get(i));
            count -= Math.min(count, slots.get(empty.get(i)).slotLimit());
        }
        return mustFitAll && count > 0 ? null : partial;
    }

    /** More of the other inventory is drawn above the hovered slot than below it. */
    static boolean otherInventoryIsAbove(SlotFacts selected, List<SlotFacts> slots) {
        int above = 0;
        int below = 0;
        for (SlotFacts slot : slots) {
            if (slot.playerInventory() != selected.playerInventory()) {
                if (slot.y() < selected.y()) {
                    above++;
                } else {
                    below++;
                }
            }
        }
        return above > below;
    }

    private void click(int position, Click click) {
        board.click(position, click);
        clicks++;
    }

    private void repeat(int position, Click click, int times) {
        for (int i = 0; i < times; i++) {
            click(position, click);
        }
    }
}
