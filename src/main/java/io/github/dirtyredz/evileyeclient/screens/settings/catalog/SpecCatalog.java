package io.github.dirtyredz.evileyeclient.screens.settings.catalog;

import com.electronwill.nightconfig.core.UnmodifiableConfig;
import net.neoforged.neoforge.common.ModConfigSpec;
import java.util.*;

/** Recursive public-API discovery; new config sections require no screen changes. */
public final class SpecCatalog {
    private SpecCatalog() {}
    public static Map<String, ModConfigSpec.ConfigValue<?>> values(ModConfigSpec spec) {
        Map<String, ModConfigSpec.ConfigValue<?>> result = new LinkedHashMap<>();
        visit(spec.getValues(), result);
        return result;
    }
    private static void visit(UnmodifiableConfig node, Map<String, ModConfigSpec.ConfigValue<?>> out) {
        for (Object value : node.valueMap().values()) {
            if (value instanceof ModConfigSpec.ConfigValue<?> leaf)
                out.put(String.join(".", leaf.getPath()), leaf);
            else if (value instanceof UnmodifiableConfig child) visit(child, out);
        }
    }
    public static List<SettingDescriptor> discover(ModConfigSpec spec) {
        List<SettingDescriptor> out = new ArrayList<>();
        values(spec).forEach((path, value) -> {
            var rule = value.getSpec();
            Object def = value.getDefault();
            if (!(def instanceof Boolean || def instanceof Integer || def instanceof Long || def instanceof Double
                    || def instanceof Enum<?> || def instanceof List<?> || def instanceof String))
                throw new IllegalArgumentException("Unsupported setting type at "+path+": "+def.getClass().getName());
            String type = def instanceof Boolean ? "boolean" : def instanceof Integer ? "integer"
                    : def instanceof Long ? "long" : def instanceof Number ? "double"
                    : def instanceof Enum<?> ? "enum" : def instanceof List<?> ? "list" : "string";
            List<String> choices = new ArrayList<>();
            if (def instanceof Enum<?> e) for (Object option : e.getDeclaringClass().getEnumConstants())
                if (rule.test(option)) choices.add(((Enum<?>) option).name());
            var stringChoices=io.github.dirtyredz.evileyeclient.config.StringChoice.choices(value);
            if (!stringChoices.isEmpty()) {
                type = "enum";
                choices.addAll(stringChoices);
            }
            var range = rule.getRange();
            Double min = range != null && range.getMin() instanceof Number n ? n.doubleValue() : null;
            Double max = range != null && range.getMax() instanceof Number n ? n.doubleValue() : null;
            StringBuilder description = new StringBuilder();
            for (int i = 1; i < value.getPath().size(); i++) {
                String comment = spec.getLevelComment(value.getPath().subList(0, i));
                if (comment != null) description.append(comment).append("\n");
            }
            if (rule.getComment() != null) description.append(rule.getComment());
            if (!SettingsMetadata.description(path).isEmpty()) description.append("\n").append(SettingsMetadata.description(path));
            if (!SettingsMetadata.unit(path).isEmpty()) description.append("\nUnit: ").append(SettingsMetadata.unit(path));
            String activation = rule.restartType() == ModConfigSpec.RestartType.NONE
                    ? SettingsMetadata.activation(path) : "Needs restart: " + rule.restartType();
            out.add(new SettingDescriptor(path, SettingsMetadata.label(path), description.toString(),
                    portable(def), type, min, max, List.copyOf(choices), activation,
                    proposed -> {
                        try {
                            if (rule instanceof ModConfigSpec.ListValueSpec listRule && proposed instanceof List<?> list
                                    && listRule.getSizeRange()!=null && !listRule.getSizeRange().test(list.size())) return false;
                            return rule.test(nativeValue(proposed, def));
                        }
                        catch (RuntimeException ex) { return false; }
                    }, rule.getTranslationKey()==null?"":rule.getTranslationKey()));
        });
        return List.copyOf(out);
    }
    public static Object portable(Object value) {
        return value instanceof Enum<?> e ? e.name() : value instanceof List<?> list ? List.copyOf(list) : value;
    }
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static Object nativeValue(Object value, Object def) {
        if (def instanceof Enum<?> e && value instanceof String s) return Enum.valueOf(e.getDeclaringClass(), s);
        return value;
    }
}
