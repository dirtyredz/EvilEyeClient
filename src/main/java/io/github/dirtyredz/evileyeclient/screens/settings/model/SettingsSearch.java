package io.github.dirtyredz.evileyeclient.screens.settings.model;
import io.github.dirtyredz.evileyeclient.screens.settings.catalog.SettingDescriptor;
import java.util.*;

public final class SettingsSearch {
    public record Span(int start, int end) {}
    private SettingsSearch() {}
    public static boolean matches(String provider, SettingDescriptor setting, String query) {
        String haystack = (provider + " " + setting.path() + " " + setting.label() + " " + setting.description()).toLowerCase(Locale.ROOT);
        return Arrays.stream(query.toLowerCase(Locale.ROOT).strip().split("\\s+")).allMatch(haystack::contains);
    }
    public static List<Span> spans(String text, String query) {
        List<Span> out = new ArrayList<>();
        if (query.isBlank()) return out;
        String lower = text.toLowerCase(Locale.ROOT);
        for (String word : query.toLowerCase(Locale.ROOT).strip().split("\\s+"))
            for (int at = lower.indexOf(word); at >= 0; at = lower.indexOf(word, at + word.length()))
                out.add(new Span(at, at + word.length()));
        return out;
    }
}

