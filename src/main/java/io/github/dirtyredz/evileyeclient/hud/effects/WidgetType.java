package io.github.dirtyredz.evileyeclient.hud.effects;

/**
 * Widget kinds and their fixed geometry (unscaled GUI pixels). Texture columns refer to
 * {@code evileye_client:textures/gui/effect_widgets.png}: four 24-pixel-tall variants (plain, ambient,
 * beneficial, harmful) stacked per column.
 */
public enum WidgetType {
    NONE(0, 0, 0, 0),
    /** Icon and a short duration ("5m"), 24x24. */
    GUI_SMALL(24, 24, 32, 3),
    /** Icon and a full duration ("4:59"), 29x24; falls back to {@link #GUI_SMALL}. */
    GUI_COMPACT(29, 24, 0, 5);

    public static final int VARIANT_HEIGHT = 24;

    private final int width;
    private final int height;
    private final int textureX;
    private final int spriteX;

    WidgetType(int width, int height, int textureX, int spriteX) {
        this.width = width;
        this.height = height;
        this.textureX = textureX;
        this.spriteX = spriteX;
    }

    public int width() {
        return width;
    }

    public int height() {
        return height;
    }

    public int textureX() {
        return textureX;
    }

    /** Icon x offset inside the widget. */
    public int spriteX() {
        return spriteX;
    }

    /** Icon y offset: one pixel lower when no duration line is drawn. */
    public int spriteY(boolean withoutDuration) {
        return withoutDuration ? 3 : 2;
    }

    /** Duration text baseline offset from the widget top. */
    public int durationY() {
        return height - 10;
    }

    /** The smaller kind to try when this one does not fit, or {@link #NONE}. */
    public WidgetType fallback() {
        return this == GUI_COMPACT ? GUI_SMALL : NONE;
    }

    /** Whether durations are always shortened ("5m"). */
    public boolean alwaysCompactDuration() {
        return this == GUI_SMALL;
    }
}
