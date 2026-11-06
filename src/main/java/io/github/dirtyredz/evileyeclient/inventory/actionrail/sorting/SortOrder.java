package io.github.dirtyredz.evileyeclient.inventory.actionrail.sorting;

import java.text.Collator;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Immutable ordering facts; stable list sorting supplies encounter order for true ties. */
public final class SortOrder implements Comparator<SortOrder.Facts> {
    public record Enchantment(int rank, int level) { }
    public record Effect(String id, int amplifier, int duration) { }
    public record Facts(boolean empty, String customName, int creativeRank, List<Enchantment> enchantments,
                        int damage, String displayName, List<Effect> effects, Map<String, Object> components) { }
    private final Collator text;
    private final Comparator<Object> component;
    public SortOrder(Locale locale, Comparator<Object> component) {
        text = Collator.getInstance(locale);
        text.setStrength(Collator.PRIMARY);
        this.component = component;
    }
    @Override public int compare(Facts a, Facts b) {
        int c = Boolean.compare(a.empty(), b.empty());
        if (c != 0 || a.empty()) return c;
        c = Boolean.compare(a.customName().isBlank(), b.customName().isBlank());
        if (c == 0) c = text.compare(a.customName(), b.customName());
        if (c == 0) c = Integer.compare(a.creativeRank(), b.creativeRank());
        if (c == 0) c = enchantments(a.enchantments(), b.enchantments());
        if (c == 0) c = Integer.compare(a.damage(), b.damage());
        if (c == 0) c = text.compare(a.displayName(), b.displayName());
        if (c == 0) c = effects(a.effects(), b.effects());
        if (c == 0) c = components(a.components(), b.components());
        return c;
    }
    public static int enchantments(List<Enchantment> a, List<Enchantment> b) {
        for (int i=0;i<Math.min(a.size(),b.size());i++) {
            int c = Integer.compare(a.get(i).rank(), b.get(i).rank());
            if (c == 0) c = Integer.compare(b.get(i).level(), a.get(i).level());
            if (c != 0) return c;
        }
        return Integer.compare(b.size(), a.size());
    }
    public static int effects(List<Effect> a, List<Effect> b) {
        for (int i=0;i<Math.min(a.size(),b.size());i++) {
            int c = a.get(i).id().compareTo(b.get(i).id());
            if (c == 0) c = Integer.compare(b.get(i).amplifier(), a.get(i).amplifier());
            if (c == 0) c = Integer.compare(b.get(i).duration(), a.get(i).duration());
            if (c != 0) return c;
        }
        return Integer.compare(a.size(), b.size());
    }
    private int components(Map<String,Object> a, Map<String,Object> b) {
        for (String key : a.keySet().stream().filter(b::containsKey).sorted().toList()) {
            int c = component.compare(a.get(key), b.get(key));
            if (c != 0) return c;
        }
        return Integer.compare(a.size(), b.size());
    }
}
