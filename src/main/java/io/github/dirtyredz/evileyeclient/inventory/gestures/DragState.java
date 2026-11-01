package io.github.dirtyredz.evileyeclient.inventory.gestures;

/**
 * Tracks one press-and-drag across slots. Slots are compared by identity, so the type is whatever the caller
 * uses for a slot ({@code Slot} in game, plain objects in tests).
 */
public final class DragState<S> {
    /**
     * What a slot change asks for.
     *
     * @param takeOverRight true once per right-button drag: stop vanilla's even spread and use ours
     * @param original      the slot the press began on, which still gets its item on takeover (else {@code null})
     * @param entered       the slot just entered, possibly {@code null}
     */
    public record Step<S>(boolean takeOverRight, S original, S entered) {
    }

    private S lastSlot;
    private boolean leftDrag;
    private boolean rightDrag;
    private boolean tookOver;

    public void reset() {
        lastSlot = null;
        leftDrag = false;
        rightDrag = false;
        tookOver = false;
    }

    /** A button went down on {@code slot}; {@code cursorEmpty} describes the cursor before vanilla handles it. */
    public void press(int button, S slot, boolean cursorEmpty, boolean rightEnabled) {
        lastSlot = slot;
        if (button == GesturePolicy.LEFT_BUTTON) {
            if (cursorEmpty) {
                leftDrag = true;
            }
        } else if (button == GesturePolicy.RIGHT_BUTTON && !cursorEmpty && rightEnabled) {
            rightDrag = true;
            tookOver = false;
        }
    }

    public void release(int button) {
        if (button == GesturePolicy.LEFT_BUTTON) {
            leftDrag = false;
        } else if (button == GesturePolicy.RIGHT_BUTTON) {
            rightDrag = false;
        }
    }

    /** The press began with an empty cursor, so the left drag gestures apply. */
    public boolean leftDragActive() {
        return leftDrag;
    }

    public boolean rightDragActive() {
        return rightDrag;
    }

    /** The mouse moved while {@code button} is held; returns {@code null} while it is still over the same slot. */
    public Step<S> drag(int button, S slot) {
        if (slot == lastSlot) {
            return null;
        }
        boolean takeOver = rightDrag && button == GesturePolicy.RIGHT_BUTTON && !tookOver;
        S original = takeOver ? lastSlot : null;
        if (takeOver) {
            tookOver = true;
        }
        lastSlot = slot;
        return new Step<>(takeOver, original, slot);
    }
}
