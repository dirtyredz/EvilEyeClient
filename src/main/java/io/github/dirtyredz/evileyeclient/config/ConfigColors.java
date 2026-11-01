package io.github.dirtyredz.evileyeclient.config;

import net.minecraft.ChatFormatting;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Parsing and validation of the colour values the config files use. Pure; unit-tested. */
public final class ConfigColors {
    /** Stylish Effects' word for "the effect's own colour". */
    public static final String EFFECT = "EFFECT";

    private ConfigColors() {
    }

    /** {@code #RRGGBB} (case-insensitive). */
    public static boolean isHex(Object value) {
        return value instanceof String s && s.matches("#[0-9a-fA-F]{6}");
    }

    public static int parseHex(String value) {
        return Integer.parseInt(value.substring(1), 16);
    }

    public static String toHex(int rgb) {
        return String.format(Locale.ROOT, "#%06X", rgb & 0xFFFFFF);
    }

    public static List<Integer> parseHexList(List<? extends String> values) {
        List<Integer> colors = new ArrayList<>(values.size());
        for (String value : values) {
            colors.add(parseHex(value));
        }
        return colors;
    }

    public static List<String> toHexList(List<Integer> colors) {
        return colors.stream().map(ConfigColors::toHex).toList();
    }

    /** A Minecraft text colour name ({@code dark_gray}, {@code WHITE}) or {@code #RRGGBB}. */
    public static boolean isNamedOrHex(Object value) {
        if (!(value instanceof String s)) {
            return false;
        }
        if (isHex(s)) {
            return true;
        }
        ChatFormatting formatting = ChatFormatting.getByName(s.toLowerCase(Locale.ROOT));
        return formatting != null && formatting.isColor();
    }

    /** 0xRRGGBB for a value accepted by {@link #isNamedOrHex}. */
    public static int parseNamedOrHex(String value) {
        if (isHex(value)) {
            return parseHex(value);
        }
        Integer color = ChatFormatting.getByName(value.toLowerCase(Locale.ROOT)).getColor();
        return color == null ? 0xFFFFFF : color;
    }

    /** {@code EFFECT} or a colour name; {@code EFFECT} maps to {@code effectSentinel}. */
    public static boolean isEffectOrNamed(Object value) {
        return EFFECT.equals(value) || isNamedOrHex(value);
    }

    public static int parseEffectOrNamed(String value, int effectSentinel) {
        return EFFECT.equals(value) ? effectSentinel : parseNamedOrHex(value);
    }
}
