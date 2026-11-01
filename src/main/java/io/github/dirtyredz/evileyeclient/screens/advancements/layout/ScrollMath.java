package io.github.dirtyredz.evileyeclient.screens.advancements.layout;

/** Scroll limits for one axis of a tab's tree. Pure; unit-tested. */
public final class ScrollMath {
    private ScrollMath() {
    }

    /** The scroll that centres content spanning {@code contentMin..contentMax} in a viewport. */
    public static double center(int contentMin, int contentMax, int viewport) {
        return viewport / 2.0 - (contentMax + contentMin) / 2.0;
    }

    /**
     * Keeps the content on screen. Content smaller than the viewport does not scroll and stays centred;
     * larger content may travel until its edges meet the viewport edges.
     */
    public static double clamp(double scroll, int contentMin, int contentMax, int viewport) {
        if (contentMax - contentMin <= viewport) {
            return center(contentMin, contentMax, viewport);
        }
        double low = viewport - contentMax;
        double high = -contentMin;
        return Math.max(low, Math.min(high, scroll));
    }
}
