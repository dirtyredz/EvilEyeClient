package io.github.dirtyredz.evileyeclient.screens.settings.model;

import io.github.dirtyredz.evileyeclient.screens.settings.catalog.SettingDescriptor;
import java.util.List;

public final class SettingsValidation {
    private SettingsValidation() {}
    public static Object parse(SettingDescriptor setting, String text) {
        return switch (setting.type()) {
            case "integer" -> Integer.valueOf(text);
            case "long" -> Long.valueOf(text);
            case "double" -> Double.valueOf(text);
            case "boolean" -> {
                if (!text.equals("true") && !text.equals("false")) throw new IllegalArgumentException("Expected true or false");
                yield Boolean.valueOf(text);
            }
            default -> text;
        };
    }
    public static String error(SettingDescriptor s, Object value) {
        boolean type = switch (s.type()) {
            case "boolean" -> value instanceof Boolean;
            case "integer" -> value instanceof Integer;
            case "long" -> value instanceof Long;
            case "double" -> value instanceof Double;
            case "list" -> value instanceof List<?> list && list.size() <= 1024
                    && list.stream().allMatch(v -> v instanceof String text && text.getBytes(java.nio.charset.StandardCharsets.UTF_8).length <= 4096);
            default -> value instanceof String text && text.getBytes(java.nio.charset.StandardCharsets.UTF_8).length <= 4096;
        };
        if (!type) return "Invalid " + s.type() + " value";
        if (value instanceof Number n && (!Double.isFinite(n.doubleValue())
                || s.min() != null && n.doubleValue() < s.min()
                || s.max() != null && n.doubleValue() > s.max())) return "Outside allowed range";
        if (!s.choices().isEmpty() && !s.choices().contains(value)) return "Choose an allowed value";
        return s.validator().test(value) ? "" : "Rejected by config rule";
    }
}

