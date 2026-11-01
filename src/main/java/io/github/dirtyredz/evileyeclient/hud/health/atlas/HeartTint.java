package io.github.dirtyredz.evileyeclient.hud.health.atlas;

import java.util.Arrays;

/**
 * Pure pixel arithmetic that recolours a heart sprite. The sprite is reduced to brightness, the brightness
 * is scaled so the sprite's typical (median) tone becomes mid grey, and an overlay blend applies the
 * colour: mid tones take the colour, highlights stay light and shadows stay dark. This keeps the shading
 * of whatever heart the active resource pack draws. Pixels are ABGR (NativeImage order); alpha is kept.
 */
public final class HeartTint {
    private static final double MID = 128.0;

    private HeartTint() {
    }

    /** Returns tinted ABGR pixels; transparent pixels are copied unchanged. */
    public static int[] tint(int[] abgr, int rgb) {
        double[] luma = new double[abgr.length];
        double[] opaque = new double[abgr.length];
        int count = 0;
        for (int i = 0; i < abgr.length; i++) {
            int a = abgr[i] >>> 24;
            luma[i] = luminance(abgr[i]);
            if (a > 0) {
                opaque[count++] = luma[i];
            }
        }
        if (count == 0) {
            return abgr.clone();
        }
        double[] sorted = Arrays.copyOf(opaque, count);
        Arrays.sort(sorted);
        double median = Math.max(1.0, sorted[count / 2]);
        double gain = MID / median;
        int cr = rgb >> 16 & 0xFF;
        int cg = rgb >> 8 & 0xFF;
        int cb = rgb & 0xFF;
        int[] out = new int[abgr.length];
        for (int i = 0; i < abgr.length; i++) {
            int a = abgr[i] >>> 24;
            if (a == 0) {
                out[i] = abgr[i];
                continue;
            }
            int base = (int) Math.round(Math.min(255.0, luma[i] * gain));
            int r = overlay(base, cr);
            int g = overlay(base, cg);
            int b = overlay(base, cb);
            out[i] = a << 24 | b << 16 | g << 8 | r;
        }
        return out;
    }

    /** Overlay blend of a grey base with one colour channel. */
    static int overlay(int base, int color) {
        int value = base < 128 ? 2 * base * color / 255 : 255 - 2 * (255 - base) * (255 - color) / 255;
        return Math.max(0, Math.min(255, value));
    }

    static double luminance(int abgr) {
        int r = abgr & 0xFF;
        int g = abgr >> 8 & 0xFF;
        int b = abgr >> 16 & 0xFF;
        return 0.299 * r + 0.587 * g + 0.114 * b;
    }

    /** Keeps only the left half (rounded up) of an image; used for half containers. */
    public static int[] leftHalf(int[] abgr, int width) {
        int[] out = abgr.clone();
        int keep = (width + 1) / 2;
        for (int i = 0; i < out.length; i++) {
            if (i % width >= keep) {
                out[i] = 0;
            }
        }
        return out;
    }
}
