package io.github.dirtyredz.evileyeclient.hud.food;

/**
 * Food overlay settings; names and defaults follow AppleSkin 3.0.9, values are the pack's
 * {@code appleskin-client.toml} (all switches on, flash alpha 0.65).
 *
 * @param hungerPreview      held food: the hunger it would restore, flashing on the hunger bar
 * @param exhaustionUnderlay exhaustion as a bar behind the hunger icons
 * @param maxFlashAlpha      peak opacity of the flashing previews
 * @param vanillaAnimation   overlays shake with the vanilla icons
 * @param debugText          hunger, saturation and exhaustion line in F3
 * @param tooltipOnShift     food values in tooltips while Shift is held
 * @param tooltipAlways      food values in tooltips always
 * @param healthPreview      held food: estimated health it would restore, on the health bar
 * @param saturationOverlay  current saturation over the hunger bar
 * @param offhand            previews also use food in the off hand
 */
public record FoodSettings(boolean hungerPreview, boolean exhaustionUnderlay, double maxFlashAlpha,
                           boolean vanillaAnimation, boolean debugText, boolean tooltipOnShift, boolean tooltipAlways,
                           boolean healthPreview, boolean saturationOverlay, boolean offhand) {
    public static final FoodSettings DEFAULT = new FoodSettings(true, true, 0.65, true, true, true, true, true, true, true);
}
