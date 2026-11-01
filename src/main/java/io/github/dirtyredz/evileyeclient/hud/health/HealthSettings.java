package io.github.dirtyredz.evileyeclient.hud.health;

import java.util.List;

/**
 * Heart palettes. Defaults and the pack's {@code colorfulhearts.toml} values are Colorful Hearts
 * 10.5.9's.
 *
 * @param health     palette for health hearts
 * @param absorption palette for absorption hearts
 */
public record HealthSettings(Palette health, Palette absorption) {
    public static final HealthSettings DEFAULT = new HealthSettings(
            new Palette(true,
                    List.of(0xF06E14, 0xF5DC23, 0x2DB928, 0x1EAFBE, 0x7346E1, 0xFA7DEB, 0xEB375A, 0xFF8278, 0xAAFFFA, 0xEBEBFF),
                    List.of(0x739B00), List.of(0x0F0F0F), List.of(0x3E70E6)),
            new Palette(true,
                    List.of(0xE1FA9B, 0xA0FFAF, 0xAAFFFA, 0xAACDFF, 0xD7B4FF, 0xFAA5FF, 0xFFB4B4, 0xFFAA7D, 0xD7F0FF, 0xEBFFFA),
                    List.of(0xBFF230, 0x7AA15A), List.of(0x787061, 0x73625C), List.of(0x90D136, 0x36D183)));

    /**
     * One heart family's colours, 0xRRGGBB.
     *
     * @param vanillaFirst the first row uses the active resource pack's own hearts
     * @param rows         one colour per further row of 10 hearts
     * @param poisoned     colours while poisoned (one colour: the first row keeps the pack's poisoned heart)
     * @param withered     colours while withered (same rule)
     * @param frozen       colours while freezing (same rule)
     */
    public record Palette(boolean vanillaFirst, List<Integer> rows, List<Integer> poisoned, List<Integer> withered,
                          List<Integer> frozen) {
        public Palette {
            rows = List.copyOf(rows);
            poisoned = List.copyOf(poisoned);
            withered = List.copyOf(withered);
            frozen = List.copyOf(frozen);
        }

        /** Every colour this palette needs a tinted sprite for. */
        public List<Integer> allColors() {
            java.util.LinkedHashSet<Integer> all = new java.util.LinkedHashSet<>(rows);
            all.addAll(poisoned);
            all.addAll(withered);
            all.addAll(frozen);
            return List.copyOf(all);
        }
    }
}
