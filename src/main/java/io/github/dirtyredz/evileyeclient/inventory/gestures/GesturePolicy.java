package io.github.dirtyredz.evileyeclient.inventory.gestures;

import java.util.List;

/** Which clicks a drag over a slot should issue, given the held button, shift and the slot and cursor contents. */
public final class GesturePolicy {
    public static final int LEFT_BUTTON = 0;
    public static final int RIGHT_BUTTON = 1;

    private GesturePolicy() {
    }

    /** Right-button spread: one item into a slot that is empty or holds the same item and is not full. */
    public static List<Click> rightSpread(SlotFacts slot, Cursor cursor) {
        if (slot == null || cursor.empty() || slot.ignored() || slot.craftingOutput()) {
            return List.of();
        }
        if (!cursor.bundle()) {
            if (!SlotFacts.compatible(slot.key(), cursor.key()) || slot.count() == slot.maxStack()) {
                return List.of();
            }
        }
        return List.of(Click.RIGHT);
    }

    /**
     * Left-button drag onto a slot that was not entered before.
     *
     * @param canDrag the press began with an empty cursor (otherwise vanilla's own spread owns the drag)
     */
    public static List<Click> leftDrag(SlotFacts slot, Cursor cursor, boolean shift, boolean canDrag,
                                       GestureSettings settings) {
        if (slot == null || slot.ignored() || !canDrag || slot.empty()) {
            return List.of();
        }
        if (cursor.empty()) {
            return settings.lmbDragWithoutItem() && shift ? List.of(Click.SHIFT_LEFT) : List.of();
        }
        if (!settings.lmbDragWithItem() || !SlotFacts.compatible(slot.key(), cursor.key())) {
            return List.of();
        }
        if (shift) {
            return List.of(Click.SHIFT_LEFT);
        }
        if (cursor.count() + slot.count() > cursor.maxStack()) {
            return List.of();
        }
        // First click merges the cursor into the slot, the second lifts the combined stack back; a result slot
        // is emptied by the first click, so there is nothing to lift.
        return slot.craftingOutput() ? List.of(Click.LEFT) : List.of(Click.LEFT, Click.LEFT);
    }
}
