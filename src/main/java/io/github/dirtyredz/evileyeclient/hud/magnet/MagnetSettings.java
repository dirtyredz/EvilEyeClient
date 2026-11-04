package io.github.dirtyredz.evileyeclient.hud.magnet;

import io.github.dirtyredz.evileyeclient.hud.ScreenCorner;

/**
 * Validated Electromagnet HUD settings.
 *
 * @param enabled draw the widget at all
 * @param anchor  where the widget sits
 * @param offsetX nudge in GUI pixels: from the side edge for corners, rightwards for {@link Anchor#HOTBAR_RIGHT}
 * @param offsetY nudge in GUI pixels: from the top or bottom edge for corners, upwards for {@link Anchor#HOTBAR_RIGHT}
 * @param scale   0.5 to 3.0 times the GUI scale
 */
public record MagnetSettings(boolean enabled, Anchor anchor, int offsetX, int offsetY, double scale) {
    public static final MagnetSettings DEFAULT = new MagnetSettings(true, Anchor.HOTBAR_RIGHT, 0, 0, 1.0);

    /** Widget placement: beside the hotbar, or one of the four screen corners. */
    public enum Anchor {
        HOTBAR_RIGHT(null), TOP_LEFT(ScreenCorner.TOP_LEFT), TOP_RIGHT(ScreenCorner.TOP_RIGHT),
        BOTTOM_LEFT(ScreenCorner.BOTTOM_LEFT), BOTTOM_RIGHT(ScreenCorner.BOTTOM_RIGHT);

        private final ScreenCorner corner;

        Anchor(ScreenCorner corner) {
            this.corner = corner;
        }

        /** The screen corner for the four corner anchors; null for {@link #HOTBAR_RIGHT}. */
        public ScreenCorner corner() {
            return corner;
        }
    }
}
