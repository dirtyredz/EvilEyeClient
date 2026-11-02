package io.github.dirtyredz.evileyeclient.hud.pickup;

import io.github.dirtyredz.evileyeclient.hud.pickup.PickupSettings.ScreenCorner;

import java.util.ArrayList;
import java.util.List;

/**
 * Pure geometry of the pick-up log, in scaled log coordinates (GUI pixels divided by {@link #scale}).
 * The oldest entry sits at the anchor row and newer entries stack away from the corner; as entries age
 * the whole stack slides toward the edge so the oldest leaves the screen.
 */
public final class PickupLayout {
    /** Height of one entry. */
    public static final int ROW = 18;
    /** Gap between sprite and text. */
    public static final int TEXT_MARGIN = 4;
    /** Item and orb sprites. */
    public static final int SPRITE = 16;

    private PickupLayout() {
    }

    /** Rendering scale: the 0.5..3.0 setting is already a multiple of the GUI scale. */
    public static float scale(double setting) {
        return (float) setting;
    }

    /** Most entries that fit in {@code maxHeight} of the screen; never below one. */
    public static int capacity(int guiHeight, double scaleSetting, double maxHeight) {
        int scaledHeight = (int) (guiHeight / scale(scaleSetting));
        return Math.max(1, (int) (scaledHeight * maxHeight / ROW) - 1);
    }

    /**
     * How far an entry has aged into its exit: 0 while fresh, 1 once gone.
     *
     * @param remaining   ticks left
     * @param partialTick fraction of the current tick elapsed
     * @param moveTime    configured slide duration
     * @param displayTime configured lifetime (0 = untimed, never ages)
     */
    public static float age(int remaining, float partialTick, int moveTime, int displayTime) {
        if (displayTime <= 0) {
            return 0F;
        }
        float window = Math.min(moveTime, displayTime);
        float left = remaining - partialTick;
        if (window <= 0F) {
            return left > 0F ? 0F : 1F;
        }
        return 1F - clamp(left / window);
    }

    /** Width of an entry with {@code textWidth} of text. */
    public static int entryWidth(int textWidth, boolean sprite) {
        return sprite ? textWidth + (textWidth == 0 ? 0 : TEXT_MARGIN) + SPRITE : textWidth;
    }

    /**
     * Where each entry goes.
     *
     * @param guiWidth  scaled GUI width
     * @param guiHeight scaled GUI height
     * @param widths    entry widths, oldest first
     * @param ages      {@link #age} per entry, oldest first
     * @return placements for the entries that are on screen, each with its fade (0 opaque, 1 gone)
     */
    public static List<Placement> place(int guiWidth, int guiHeight, ScreenCorner corner, int offsetX, int offsetY,
                                        double scaleSetting, boolean move, int[] widths, float[] ages) {
        float scale = scale(scaleSetting);
        int width = (int) (guiWidth / scale);
        int height = (int) (guiHeight / scale);
        int edgeX = (int) (offsetX / scale);
        int edgeY = (int) (offsetY / scale);
        int anchor = corner.bottom() ? height - ROW - edgeY : edgeY;
        int step = corner.bottom() ? ROW : -ROW;

        float totalAge = 0F;
        if (move) {
            for (float a : ages) {
                totalAge += a;
            }
        }
        int slide = (int) (totalAge * ROW);
        int y = anchor + (corner.bottom() ? slide : -slide);

        List<Placement> placements = new ArrayList<>(widths.length);
        for (int i = 0; i < widths.length; i++) {
            boolean visible = corner.bottom() ? y < anchor + step : y > anchor + step;
            if (visible) {
                int x = corner.right() ? width - widths[i] - edgeX : edgeX;
                float fade = move ? clamp((float) (y - anchor) / step) : ages[i];
                placements.add(new Placement(i, x, y, fade));
            }
            y -= step;
        }
        return placements;
    }

    /** Text alpha (0..255) for a fade; {@code fadeAway} off keeps text opaque until it leaves. */
    public static int textAlpha(float fade, boolean fadeAway) {
        return fadeAway ? 255 - (int) (255F * fade) : 255;
    }

    private static float clamp(float value) {
        return Math.max(0F, Math.min(1F, value));
    }

    /**
     * @param index entry index (oldest first)
     * @param x     scaled x of the entry's left edge
     * @param y     scaled y of the entry's top edge
     * @param fade  0 opaque to 1 gone
     */
    public record Placement(int index, int x, int y, float fade) {
    }
}
