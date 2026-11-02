package io.github.dirtyredz.evileyeclient.hud.magnet;

import io.github.dirtyredz.evileyeclient.hud.magnet.MagnetSettings.Anchor;

import java.util.Locale;
import java.util.function.ToIntFunction;

/** Pure geometry and text for the Electromagnet widget: icon at the left, percentage and amount over an energy bar. */
public final class MagnetLayout {
    public static final int PADDING = 3;
    public static final int ICON = 16;
    public static final int GAP = 3;
    /** Width of the text-and-bar column. */
    public static final int COLUMN = 56;
    public static final int BAR_HEIGHT = 4;
    public static final int HEIGHT = ICON + 4;
    public static final int WIDTH = PADDING + ICON + GAP + COLUMN + PADDING;
    public static final String UNIT = "µI";

    private static final int HOTBAR_HALF = 91;
    private static final int HOTBAR_HEIGHT = 22;
    private static final int HOTBAR_GAP = 6;
    private static final int OFFHAND_RESERVE = 29;
    private static final int ATTACK_INDICATOR_RESERVE = 22;

    private MagnetLayout() {
    }

    /** Top-left corner of the widget in GUI pixels, kept on screen. */
    public static int[] position(Anchor anchor, int guiWidth, int guiHeight, int offsetX, int offsetY, double scale,
                                 int hotbarReserve) {
        int w = (int) Math.ceil(WIDTH * scale);
        int h = (int) Math.ceil(HEIGHT * scale);
        int x;
        int y;
        switch (anchor) {
            case TOP_LEFT -> {
                x = offsetX;
                y = offsetY;
            }
            case TOP_RIGHT -> {
                x = guiWidth - offsetX - w;
                y = offsetY;
            }
            case BOTTOM_LEFT -> {
                x = offsetX;
                y = guiHeight - offsetY - h;
            }
            case BOTTOM_RIGHT -> {
                x = guiWidth - offsetX - w;
                y = guiHeight - offsetY - h;
            }
            default -> {
                x = guiWidth / 2 + HOTBAR_HALF + HOTBAR_GAP + hotbarReserve + offsetX;
                y = guiHeight - HOTBAR_HEIGHT + (HOTBAR_HEIGHT - h) / 2 - offsetY;
            }
        }
        return new int[] {Math.max(0, Math.min(x, guiWidth - w)), Math.max(0, Math.min(y, guiHeight - h))};
    }

    /** Space right of the hotbar already taken by the offhand slot (left-handed) or the hotbar attack indicator. */
    public static int hotbarReserve(boolean rightHanded, boolean offhandFilled, boolean attackIndicatorOnHotbar) {
        if (rightHanded) {
            return attackIndicatorOnHotbar ? ATTACK_INDICATOR_RESERVE : 0;
        }
        return offhandFilled ? OFFHAND_RESERVE : 0;
    }

    /** Width in pixels of the filled part of the bar. */
    public static int filledWidth(int percent) {
        return Math.max(0, Math.min(100, percent)) * COLUMN / 100;
    }

    /** "999", "1.2k", "12.3k", "123k", "1.2M"... never rounded up, never wider than 5 characters. */
    public static String compact(long value) {
        if (value < 1000) {
            return Long.toString(Math.max(0, value));
        }
        String[] suffixes = {"k", "M", "G", "T"};
        double scaled = value;
        int index = -1;
        while (scaled >= 1000 && index < suffixes.length - 1) {
            scaled /= 1000;
            index++;
        }
        double floored = Math.floor(scaled * 10) / 10;
        String number = floored >= 100 ? String.format(Locale.ROOT, "%d", (long) floored)
                : String.format(Locale.ROOT, "%.1f", floored);
        return number + suffixes[index];
    }

    /** The amount line that fits beside the percentage: with unit, without, or empty when neither fits. */
    public static String amountText(int stored, String percentText, ToIntFunction<String> width) {
        int room = COLUMN - width.applyAsInt(percentText) - GAP;
        String number = compact(stored);
        String withUnit = number + " " + UNIT;
        if (width.applyAsInt(withUnit) <= room) {
            return withUnit;
        }
        return width.applyAsInt(number) <= room ? number : "";
    }
}
