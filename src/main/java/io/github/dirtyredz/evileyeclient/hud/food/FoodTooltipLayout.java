package io.github.dirtyredz.evileyeclient.hud.food;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.function.ToIntFunction;

/**
 * Pure text and geometry of the one-line food and drink tooltips:
 * {@code [icon] +5 Hunger   [icon] +6 Saturation}. Hunger is the food's nutrition points; saturation is
 * the saturation points it restores, which in 1.21 is the stored absolute value (nutrition x
 * saturationModifier x 2 for vanilla foods: bread 5 x 0.6 x 2 = 6). Thirst Was Taken drinks use the same
 * layout with Thirst and Quenched.
 */
public final class FoodTooltipLayout {
    public static final int HEIGHT = 10;
    /** Pixels between an icon and its text. */
    public static final int ICON_GAP = 2;
    /** Pixels between the two stat groups. */
    public static final int GROUP_GAP = 8;

    private FoodTooltipLayout() {
    }

    /** The four stats the tooltips show, with the icon size each is drawn at and its plain-text icon name. */
    public enum Stat {
        HUNGER(9, "hunger"), SATURATION(7, "saturation"), THIRST(9, "thirst"), QUENCHED(7, "quenched");

        public final int iconSize;
        final String iconName;

        Stat(int iconSize, String iconName) {
            this.iconSize = iconSize;
            this.iconName = iconName;
        }
    }

    /** One icon-number-label group: where it starts and what text follows its icon. */
    public record Segment(Stat stat, int x, String text, boolean negative) {
        public int textX() {
            return x + stat.iconSize + ICON_GAP;
        }
    }

    /** Signed number, one decimal at most, no trailing ".0"; zero is plain "0". */
    public static String number(float value) {
        BigDecimal rounded = new BigDecimal(Float.toString(value)).setScale(1, RoundingMode.HALF_UP).stripTrailingZeros();
        if (rounded.signum() == 0) {
            return "0";
        }
        return (rounded.signum() > 0 ? "+" : "") + rounded.toPlainString();
    }

    /** True when the value shows as something other than zero. */
    public static boolean shown(float value) {
        return number(value).charAt(0) != '0';
    }

    /** Hunger / saturation line. A zero stat is omitted. */
    public static List<Segment> food(int nutrition, float saturation, String hungerLabel, String saturationLabel,
                                     ToIntFunction<String> textWidth) {
        return line(Stat.HUNGER, nutrition, hungerLabel, Stat.SATURATION, saturation, saturationLabel, textWidth);
    }

    /** Thirst / quenched line. A zero stat is omitted. */
    public static List<Segment> drink(int thirst, float quenched, String thirstLabel, String quenchedLabel,
                                      ToIntFunction<String> textWidth) {
        return line(Stat.THIRST, thirst, thirstLabel, Stat.QUENCHED, quenched, quenchedLabel, textWidth);
    }

    private static List<Segment> line(Stat first, float firstValue, String firstLabel, Stat second, float secondValue,
                                      String secondLabel, ToIntFunction<String> textWidth) {
        List<Segment> out = new ArrayList<>(2);
        int x = 0;
        if (shown(firstValue)) {
            String text = number(firstValue) + " " + firstLabel;
            out.add(new Segment(first, x, text, firstValue < 0F));
            x += first.iconSize + ICON_GAP + textWidth.applyAsInt(text) + GROUP_GAP;
        }
        if (shown(secondValue)) {
            out.add(new Segment(second, x, number(secondValue) + " " + secondLabel, secondValue < 0F));
        }
        return out;
    }

    /** Total width of laid-out segments. */
    public static int width(List<Segment> segments, ToIntFunction<String> textWidth) {
        if (segments.isEmpty()) {
            return 0;
        }
        Segment last = segments.get(segments.size() - 1);
        return last.textX() + textWidth.applyAsInt(last.text());
    }

    /** Plain-text rendering with {@code [x icon]} standing for the icons (tests, docs). */
    public static String plain(List<Segment> segments) {
        StringBuilder sb = new StringBuilder();
        for (Segment s : segments) {
            if (sb.length() > 0) {
                sb.append("   ");
            }
            sb.append('[').append(s.stat().iconName).append(" icon] ").append(s.text());
        }
        return sb.toString();
    }
}
