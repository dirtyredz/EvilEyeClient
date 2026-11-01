package io.github.dirtyredz.evileyeclient.options.defaults;

import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Pure rules for first-install key bindings (Default Options replacement). Inputs are the lines of the
 * pack's {@code config/defaultoptions/keybindings.txt} and of the player's {@code options.txt} as it was
 * at startup; both use options.txt syntax: {@code key_<mapping name>:<key>[:<modifier>]}.
 *
 * <p>For each mapping the decision is: its pack default (also what "Reset" restores), and the value to set
 * now. A value is set now only when options.txt had no saved value for the mapping, so an existing
 * player's choice is never overwritten; a saved value under the mapping's legacy name (an upstream mod
 * this one replaced) wins over the pack default.
 */
public final class KeyDefaults {
    private static final String PREFIX = "key_";

    private KeyDefaults() {
    }

    /** A key in options.txt form: {@code key.keyboard.k} plus an optional NeoForge modifier name. */
    public record Binding(String key, @Nullable String modifier) {
        static Binding parse(String value) {
            int colon = value.indexOf(':');
            return colon < 0 ? new Binding(value, null) : new Binding(value.substring(0, colon), value.substring(colon + 1));
        }
    }

    /**
     * What to do for one mapping.
     *
     * @param packDefault the pack's default, or {@code null} to keep the mod's own
     * @param applyNow    the value to set now, or {@code null} to leave the loaded value
     */
    public record Decision(@Nullable Binding packDefault, @Nullable Binding applyNow) {
        static final Decision NONE = new Decision(null, null);
    }

    /** {@code key_<name>} lines as name to binding; other lines are ignored. Later duplicates win. */
    public static Map<String, Binding> parse(List<String> lines) {
        Map<String, Binding> out = new LinkedHashMap<>();
        for (String raw : lines) {
            String line = raw.strip();
            if (!line.startsWith(PREFIX)) {
                continue;
            }
            int colon = line.indexOf(':');
            if (colon <= PREFIX.length() || colon == line.length() - 1) {
                continue;
            }
            out.put(line.substring(PREFIX.length(), colon), Binding.parse(line.substring(colon + 1)));
        }
        return out;
    }

    /**
     * @param name       the mapping's name
     * @param packKeys   parsed keybindings.txt
     * @param savedKeys  parsed options.txt as it was at startup
     * @param legacyName the name an upstream mod saved this mapping under, or {@code null}
     */
    public static Decision decide(String name, Map<String, Binding> packKeys, Map<String, Binding> savedKeys,
                                  @Nullable String legacyName) {
        Binding packDefault = packKeys.get(name);
        if (savedKeys.containsKey(name)) {
            return packDefault == null ? Decision.NONE : new Decision(packDefault, null);
        }
        Binding legacy = legacyName == null ? null : savedKeys.get(legacyName);
        Binding now = legacy != null ? legacy : packDefault;
        return packDefault == null && now == null ? Decision.NONE : new Decision(packDefault, now);
    }
}
