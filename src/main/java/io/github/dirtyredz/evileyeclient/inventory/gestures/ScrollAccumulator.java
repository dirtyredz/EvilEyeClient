package io.github.dirtyredz.evileyeclient.inventory.gestures;

/** Turns fractional wheel amounts into whole item steps, carrying the remainder and dropping it on a reversal. */
public final class ScrollAccumulator {
    private double pending;

    public void reset() {
        pending = 0.0;
    }

    /** Adds a scaled scroll amount and returns the whole steps now due (negative: scrolled down). */
    public int add(double scaledDelta) {
        if (pending != 0.0 && Math.signum(scaledDelta) != Math.signum(pending)) {
            pending = 0.0;
        }
        pending += scaledDelta;
        int whole = (int) pending;
        pending -= whole;
        return whole;
    }
}
