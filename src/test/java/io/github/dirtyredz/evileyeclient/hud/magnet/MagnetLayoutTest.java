package io.github.dirtyredz.evileyeclient.hud.magnet;

import io.github.dirtyredz.evileyeclient.hud.magnet.MagnetSettings.Anchor;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

class MagnetLayoutTest {
    private static int widthOf(String text) {
        return text.length() * 6;
    }

    @Test
    void cornersRespectOffsets() {
        int w = MagnetLayout.WIDTH;
        int h = MagnetLayout.HEIGHT;
        assertArrayEquals(new int[] {4, 5}, MagnetLayout.position(Anchor.TOP_LEFT, 400, 300, 4, 5, 1.0, 0));
        assertArrayEquals(new int[] {400 - 4 - w, 5}, MagnetLayout.position(Anchor.TOP_RIGHT, 400, 300, 4, 5, 1.0, 0));
        assertArrayEquals(new int[] {4, 300 - 5 - h}, MagnetLayout.position(Anchor.BOTTOM_LEFT, 400, 300, 4, 5, 1.0, 0));
        assertArrayEquals(new int[] {400 - 4 - w, 300 - 5 - h}, MagnetLayout.position(Anchor.BOTTOM_RIGHT, 400, 300, 4, 5, 1.0, 0));
    }

    @Test
    void hotbarRightSitsBesideTheHotbarAndCentredOnIt() {
        int[] at = MagnetLayout.position(Anchor.HOTBAR_RIGHT, 400, 300, 0, 0, 1.0, 0);
        assertEquals(200 + 91 + 6, at[0]);
        assertEquals(300 - 22 + (22 - MagnetLayout.HEIGHT) / 2, at[1]);
        int[] nudged = MagnetLayout.position(Anchor.HOTBAR_RIGHT, 400, 300, 3, 2, 1.0, 0);
        assertEquals(at[0] + 3, nudged[0]);
        assertEquals(at[1] - 2, nudged[1]);
    }

    @Test
    void hotbarReserveClearsOffhandAndAttackIndicator() {
        assertEquals(0, MagnetLayout.hotbarReserve(true, true, false));
        assertEquals(22, MagnetLayout.hotbarReserve(true, true, true));
        assertEquals(29, MagnetLayout.hotbarReserve(false, true, false));
        assertEquals(0, MagnetLayout.hotbarReserve(false, false, true));
        int[] clear = MagnetLayout.position(Anchor.HOTBAR_RIGHT, 600, 300, 0, 0, 1.0, 29);
        assertEquals(300 + 91 + 6 + 29, clear[0]);
    }

    @Test
    void widgetNeverLeavesTheScreen() {
        int[] at = MagnetLayout.position(Anchor.HOTBAR_RIGHT, 220, 100, 50, 0, 2.0, 0);
        assertEquals(220 - MagnetLayout.WIDTH * 2, at[0]);
        assertArrayEquals(new int[] {0, 0}, MagnetLayout.position(Anchor.TOP_LEFT, 400, 300, -9, -9, 1.0, 0));
    }

    @Test
    void barFillScalesWithPercent() {
        assertEquals(0, MagnetLayout.filledWidth(0));
        assertEquals(MagnetLayout.COLUMN, MagnetLayout.filledWidth(100));
        assertEquals(MagnetLayout.COLUMN, MagnetLayout.filledWidth(250));
        assertEquals(MagnetLayout.COLUMN / 2, MagnetLayout.filledWidth(50));
    }

    @Test
    void compactNumbersNeverRoundUp() {
        assertEquals("0", MagnetLayout.compact(0));
        assertEquals("999", MagnetLayout.compact(999));
        assertEquals("1.0k", MagnetLayout.compact(1000));
        assertEquals("1.9k", MagnetLayout.compact(1999));
        assertEquals("12.3k", MagnetLayout.compact(12_345));
        assertEquals("123k", MagnetLayout.compact(123_999));
        assertEquals("1.2M", MagnetLayout.compact(1_234_567));
    }

    @Test
    void amountDropsUnitThenNumberWhenItDoesNotFit() {
        // Column 56, "87%" = 18 wide, gap 3 -> 35 left; "12.3k µI" is 8 chars = 48 wide.
        assertEquals("12.3k", MagnetLayout.amountText(12_345, "87%", MagnetLayoutTest::widthOf));
        assertEquals("", MagnetLayout.amountText(12_345, "87%", text -> text.length() * 9));
        assertEquals("1.0k µI", MagnetLayout.amountText(1000, "5%", text -> text.length() * 4));
    }
}
