package io.github.dirtyredz.evileyeclient.hud.pickup;

/**
 * One line of the pick-up log: an amount, a timer and the renderer's cached text. The visual is opaque
 * here (an item stack or an experience-orb name) so the log logic stays testable without a game.
 */
public final class PickupEntry {
    private final Object visual;
    private int amount;
    private int remainingTicks;
    private Object cachedText;
    private int cachedWidth = -1;

    PickupEntry(Object visual, int amount, int displayTime) {
        this.visual = visual;
        this.amount = amount;
        this.remainingTicks = displayTime;
    }

    public Object visual() {
        return visual;
    }

    public int amount() {
        return amount;
    }

    public int remainingTicks() {
        return remainingTicks;
    }

    void merge(int extra, int displayTime) {
        amount += extra;
        remainingTicks = displayTime;
        invalidate();
    }

    /** @return whether the entry has expired */
    boolean tick() {
        if (remainingTicks > 0) {
            remainingTicks--;
        }
        return remainingTicks <= 0;
    }

    /** Renderer cache: the composed line, rebuilt after a merge. */
    public Object cachedText() {
        return cachedText;
    }

    public int cachedWidth() {
        return cachedWidth;
    }

    public void cache(Object text, int width) {
        this.cachedText = text;
        this.cachedWidth = width;
    }

    public void invalidate() {
        cachedText = null;
        cachedWidth = -1;
    }
}
