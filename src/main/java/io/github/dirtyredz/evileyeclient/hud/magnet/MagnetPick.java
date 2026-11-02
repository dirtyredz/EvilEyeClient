package io.github.dirtyredz.evileyeclient.hud.magnet;

import java.util.List;

/** Which magnet the HUD shows when the player carries several: the active one with the least energy. */
public final class MagnetPick {
    /** Below this percentage the widget uses its low-energy colour. */
    public static final int LOW_PERCENT = 15;

    private MagnetPick() {
    }

    /** One magnet stack found on the player. */
    public record Candidate(boolean active, int stored, int max) {
    }

    /** @return index of the active candidate with the lowest stored/max (first wins ties), or -1 when none is active */
    public static int select(List<Candidate> candidates) {
        int best = -1;
        for (int i = 0; i < candidates.size(); i++) {
            Candidate c = candidates.get(i);
            if (!c.active()) {
                continue;
            }
            // Compare stored/max fractions by cross-multiplication; an empty capacity counts as 0.
            if (best < 0 || fraction(c) < fraction(candidates.get(best))) {
                best = i;
            }
        }
        return best;
    }

    private static double fraction(Candidate c) {
        return c.max() <= 0 ? 0.0 : Math.min(1.0, (double) c.stored() / c.max());
    }

    /** Whole-number percentage, rounded down so "100%" means actually full. */
    public static int percent(int stored, int max) {
        return max <= 0 ? 0 : (int) Math.min(100L, Math.max(0L, (long) stored * 100L / max));
    }

    public static boolean isLow(int stored, int max) {
        return percent(stored, max) < LOW_PERCENT;
    }
}
