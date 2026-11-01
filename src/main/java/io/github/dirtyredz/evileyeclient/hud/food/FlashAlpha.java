package io.github.dirtyredz.evileyeclient.hud.food;

/** The preview flash: ramps up and down every tick, held above 1 and below 0 for a pause at each end. */
public final class FlashAlpha {
    private float unclamped;
    private int direction = 1;

    public void tick() {
        unclamped += direction * 0.125F;
        if (unclamped >= 1.5F) {
            direction = -1;
        } else if (unclamped <= -0.5F) {
            direction = 1;
        }
    }

    public void reset() {
        unclamped = 0F;
        direction = 1;
    }

    /** Current opacity, capped at {@code max}. */
    public float alpha(double max) {
        float clampedMax = (float) Math.max(0.0, Math.min(1.0, max));
        return Math.max(0F, Math.min(1F, unclamped)) * clampedMax;
    }
}
