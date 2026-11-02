package io.github.dirtyredz.evileyeclient.hud.effects;

import java.util.List;

/**
 * Status-effect widget settings. Defaults are the pack's {@code stylisheffects-client.toml}
 * (Stylish Effects 21.1.3): compact HUD widgets on the right, container widgets on the left since 0.6.1.
 *
 * @param hud       the in-world widgets
 * @param inventory the widgets beside container screens
 * @param screens   which screens show widgets, and their tooltips
 * @param compact   style of the compact (29x24) widget
 * @param small     style of the small (24x24) widget, the compact one's fallback
 */
public record EffectSettings(Renderer hud, Renderer inventory, ScreenOptions screens, WidgetStyle compact,
                             WidgetStyle small) {
    public static final int WHITE = 0xFFFFFF;
    public static final int GRAY = 0xAAAAAA;
    /** Colour value meaning "use the effect's own colour". */
    public static final int EFFECT_COLOR = -1;

    public static final EffectSettings DEFAULT = new EffectSettings(
            new Renderer(WidgetType.GUI_COMPACT, true, 3, 3, 5, 255, 1, 1, 0.85, 4.0, true, false, false),
            new Renderer(WidgetType.GUI_COMPACT, false, 3, 0, 5, 255, 1, 1, 1.0, 4.0, false, false, true),
            new ScreenOptions(true, List.of("curios:curios_container", "tconstruct:*", "mekanism:*"), true, true),
            new WidgetStyle(WHITE, true, false, false, false, AmplifierCorner.TOP_LEFT, true, false, GRAY, false),
            new WidgetStyle(WHITE, true, true, false, false, AmplifierCorner.TOP_LEFT, true, false, GRAY, false));

    /**
     * One placement of widgets.
     *
     * @param type                 widget kind, or {@link WidgetType#NONE}
     * @param right                HUD: widgets grow from the right edge; screens: they sit right of the menu
     * @param offsetX              HUD: distance from the side edge; screens: minimum distance from the screen border
     * @param offsetY              HUD: distance from the top (unused beside screens)
     * @param maxColumns           widgets per row
     * @param maxRows              rows before widgets start to overlap
     * @param spaceX               horizontal gap between widgets
     * @param spaceY               vertical gap between rows
     * @param alpha                widget opacity
     * @param scale                1 to 12; 4 is unscaled
     * @param respectHideParticles hide effects applied without particles/icon
     * @param hideInfinite         hide effects with infinite duration
     * @param allowFallback        fall back to the smaller widget when there is no room
     */
    public record Renderer(WidgetType type, boolean right, int offsetX, int offsetY, int maxColumns, int maxRows,
                           int spaceX, int spaceY, double alpha, double scale, boolean respectHideParticles,
                           boolean hideInfinite, boolean allowFallback) {
        public Renderer withType(WidgetType newType) {
            return new Renderer(newType, right, offsetX, offsetY, maxColumns, maxRows, spaceX, spaceY, alpha, scale,
                    respectHideParticles, hideInfinite, allowFallback);
        }
    }

    /**
     * @param everywhere      show widgets beside every container screen, not only the inventory
     * @param menuBlacklist   menu type ids ({@code namespace:path} or {@code namespace:*}) that never show widgets
     * @param hoverTooltip    hovering a widget shows the effect's name and description
     * @param tooltipDuration the tooltip includes the remaining time
     */
    public record ScreenOptions(boolean everywhere, List<String> menuBlacklist, boolean hoverTooltip,
                                boolean tooltipDuration) {
        public ScreenOptions {
            menuBlacklist = List.copyOf(menuBlacklist);
        }
    }

    /**
     * @param amplifierColor       0xRRGGBB, or {@link #EFFECT_COLOR}
     * @param blinking             the icon blinks during the last 10 seconds
     * @param compactDuration      durations like "5m" instead of "4:59" (the small widget always uses this)
     * @param qualityBorder        blue border for beneficial, red for harmful effects
     * @param ambientDuration      show the duration of ambient (beacon) effects
     * @param amplifier            corner for the amplifier digit
     * @param ambientBorder        cyan border for ambient effects
     * @param separateEffects      harmful effects start a new row
     * @param durationColor        0xRRGGBB, or {@link #EFFECT_COLOR}
     * @param hideInfiniteDuration no symbol for infinite durations
     */
    public record WidgetStyle(int amplifierColor, boolean blinking, boolean compactDuration, boolean qualityBorder,
                              boolean ambientDuration, AmplifierCorner amplifier, boolean ambientBorder,
                              boolean separateEffects, int durationColor, boolean hideInfiniteDuration) {
    }

    public enum AmplifierCorner {
        NONE, TOP_LEFT, TOP_RIGHT
    }
}
