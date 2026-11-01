package io.github.dirtyredz.evileyeclient.hud.effects;

import java.util.Locale;

/** Pure widget arithmetic: duration text, the running-out blink, menu matching and colour lifting. */
public final class EffectWidgetMath {
    /** Durations from one hour up show the infinity symbol in compact widgets. */
    public static final int LONG_DURATION = 72_000;
    public static final String INFINITY = "∞";

    private EffectWidgetMath() {
    }

    /** "m:ss", or "h:mm:ss" from one hour. */
    public static String clock(int ticks) {
        int seconds = ticks / 20;
        int minutes = seconds / 60;
        int hours = minutes / 60;
        return hours > 0
                ? String.format(Locale.ROOT, "%d:%02d:%02d", hours, minutes % 60, seconds % 60)
                : String.format(Locale.ROOT, "%d:%02d", minutes, seconds % 60);
    }

    /** The largest whole unit: "2d", "3h", "5m" or "40s". */
    public static String shortClock(int ticks) {
        int seconds = ticks / 20;
        int minutes = seconds / 60;
        int hours = minutes / 60;
        int days = hours / 24;
        if (days > 0) {
            return days + "d";
        }
        if (hours > 0) {
            return hours % 24 + "h";
        }
        return minutes > 0 ? minutes % 60 + "m" : seconds % 60 + "s";
    }

    /**
     * Icon opacity: steady, then blinking ever faster during the last 10 seconds (200 ticks) of a
     * timed, non-ambient effect.
     */
    public static float blink(int duration, boolean ambient, boolean infinite) {
        if (ambient || infinite || duration > 200) {
            return 1F;
        }
        int countdown = 10 - duration / 20;
        float base = clamp(duration / 10F / 5F * 0.5F, 0F, 0.5F);
        float wave = (float) Math.cos(duration * Math.PI / 5.0) * clamp(countdown / 10F * 0.25F, 0F, 0.25F);
        return base + wave;
    }

    /**
     * Whether a menu id matches a blacklist entry: an exact {@code namespace:path}, or
     * {@code namespace:*} for every menu of a mod.
     */
    public static boolean menuMatches(String menuId, Iterable<String> patterns) {
        int colon = menuId.indexOf(':');
        String namespace = colon < 0 ? "minecraft" : menuId.substring(0, colon);
        for (String pattern : patterns) {
            if (pattern.equals(menuId) || pattern.endsWith(":*") && pattern.substring(0, pattern.length() - 2).equals(namespace)) {
                return true;
            }
        }
        return false;
    }

    /** Lifts very dark effect colours so text in that colour stays readable. 0xRRGGBB in and out. */
    public static int readable(int rgb) {
        int r = rgb >> 16 & 0xFF;
        int g = rgb >> 8 & 0xFF;
        int b = rgb & 0xFF;
        if (r + g + b >= 128) {
            return rgb & 0xFFFFFF;
        }
        int lift = 128 - Math.min(r, Math.min(g, b));
        return Math.min(255, r + lift) << 16 | Math.min(255, g + lift) << 8 | Math.min(255, b + lift);
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }
}
