package io.github.dirtyredz.evileyeclient.hud.health.atlas;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tinting keeps transparency and shading and lands mid tones on the requested colour. */
class HeartTintTest {
    private static int abgr(int a, int r, int g, int b) {
        return a << 24 | b << 16 | g << 8 | r;
    }

    private static int red(int abgr) {
        return abgr & 0xFF;
    }

    private static int green(int abgr) {
        return abgr >> 8 & 0xFF;
    }

    private static int blue(int abgr) {
        return abgr >> 16 & 0xFF;
    }

    @Test
    void midToneBecomesTheColour() {
        int[] heart = {abgr(255, 128, 128, 128), abgr(255, 128, 128, 128), abgr(0, 0, 0, 0)};
        int[] out = HeartTint.tint(heart, 0x2DB928);
        assertTrue(Math.abs(red(out[0]) - 0x2D) <= 2, "red " + red(out[0]));
        assertTrue(Math.abs(green(out[0]) - 0xB9) <= 2, "green " + green(out[0]));
        assertTrue(Math.abs(blue(out[0]) - 0x28) <= 2, "blue " + blue(out[0]));
        assertEquals(0, out[2], "transparent pixels stay transparent");
    }

    @Test
    void vanillaRedHeartKeepsHighlightAndShadow() {
        // Body, shadow and highlight of a red heart.
        int body = abgr(255, 255, 19, 19);
        int shadow = abgr(255, 180, 10, 10);
        int highlight = abgr(255, 255, 200, 200);
        int[] out = HeartTint.tint(new int[]{body, body, body, shadow, highlight}, 0x1EAFBE);
        assertTrue(green(out[4]) > green(out[0]), "the highlight stays lighter than the body");
        assertTrue(green(out[3]) < green(out[0]), "the shadow stays darker than the body");
        assertTrue(blue(out[0]) > red(out[0]), "a cyan tint turns the body blue-green");
    }

    @Test
    void alphaIsPreserved() {
        int[] out = HeartTint.tint(new int[]{abgr(128, 200, 50, 50)}, 0xFFFFFF);
        assertEquals(128, out[0] >>> 24);
    }

    @Test
    void leftHalfClearsTheRightColumns() {
        int pixel = abgr(255, 1, 2, 3);
        int[] row = {pixel, pixel, pixel, pixel, pixel, pixel, pixel, pixel, pixel};
        int[] half = HeartTint.leftHalf(row, 9);
        for (int x = 0; x < 9; x++) {
            assertEquals(x < 5 ? pixel : 0, half[x], "column " + x);
        }
    }
}
