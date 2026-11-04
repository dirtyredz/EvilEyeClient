package io.github.dirtyredz.evileyeclient.config.sections;

import io.github.dirtyredz.evileyeclient.config.ConfigColors;
import io.github.dirtyredz.evileyeclient.hud.health.HealthSettings;
import io.github.dirtyredz.evileyeclient.hud.health.HealthSettings.Palette;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

/** {@code [health]}: heart colours per row and status. Colours are {@code #RRGGBB}. */
public final class HealthSection {
    private final PaletteValues health;
    private final PaletteValues absorption;

    public HealthSection(ModConfigSpec.Builder builder) {
        builder.comment("Coloured hearts. Changing colours takes effect after a resource reload (F3+T).").push("health");
        builder.push("hearts");
        health = new PaletteValues(builder, HealthSettings.DEFAULT.health(), true);
        builder.pop();
        builder.push("absorption");
        absorption = new PaletteValues(builder, HealthSettings.DEFAULT.absorption(), false);
        builder.pop();
        builder.pop();
    }

    public HealthSettings read() {
        return new HealthSettings(health.read(), absorption.read());
    }

    private static final class PaletteValues {
        private final ModConfigSpec.BooleanValue vanillaFirst;
        private final ModConfigSpec.ConfigValue<List<? extends String>> rows;
        private final ModConfigSpec.ConfigValue<List<? extends String>> poisoned;
        private final ModConfigSpec.ConfigValue<List<? extends String>> withered;
        private final ModConfigSpec.ConfigValue<List<? extends String>> frozen;

        PaletteValues(ModConfigSpec.Builder builder, Palette d, boolean health) {
            String status = health
                    ? "One or two colours; with one, the first row keeps the resource pack's own heart (extra colours are ignored)."
                    : "Two alternating colours (extra colours are ignored).";
            vanillaFirst = builder.comment("The first row uses the resource pack's own hearts.").define("vanillaHearts", d.vanillaFirst());
            rows = colors(builder, "colors", "One colour per further row of 10 hearts.", d.rows());
            poisoned = colors(builder, "poisonedColors", "While poisoned. " + status, d.poisoned());
            withered = colors(builder, "witheredColors", "While withered. " + status, d.withered());
            frozen = colors(builder, "frozenColors", "While freezing. " + status, d.frozen());
        }

        private static ModConfigSpec.ConfigValue<List<? extends String>> colors(ModConfigSpec.Builder builder, String key,
                                                                             String comment, List<Integer> defaults) {
            return builder.comment(comment).defineList(key, ConfigColors.toHexList(defaults), () -> "#FFFFFF", ConfigColors::isHex);
        }

        Palette read() {
            return new Palette(vanillaFirst.get(), ConfigColors.parseHexList(rows.get()),
                    ConfigColors.parseHexList(poisoned.get()), ConfigColors.parseHexList(withered.get()),
                    ConfigColors.parseHexList(frozen.get()));
        }
    }
}
