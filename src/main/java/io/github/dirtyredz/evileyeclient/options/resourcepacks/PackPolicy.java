package io.github.dirtyredz.evileyeclient.options.resourcepacks;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.server.packs.repository.Pack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * The pack's resource-pack policy ({@code config/evileye_client/resourcepacks.json}, Resource Pack
 * Overrides' schema 2): packs selected on a first launch, in order (first = lowest), and per-pack overrides.
 * Pure parsing; applying it is {@link PackOverrides}'s job. Not supported (the pack uses none): {@code title},
 * {@code description} and {@code hidden}; they are ignored.
 *
 * <pre>{@code
 * { "schema_version": 2,
 *   "default_packs": ["file/A.zip", "file/B"],
 *   "failed_reloads_per_session": 5,
 *   "default_overrides": { ... },
 *   "pack_overrides": { "file/A.zip": { "required": true }, "$$group": { ... }, "group": ["file/x", "file/y"] } }
 * }</pre>
 *
 * @param defaultPacks   first-launch selection, lowest priority first
 * @param overrides      per pack id
 * @param fallback       override for packs without their own entry
 * @param failedReloads  how many resource-reload failures per session fall back to {@link #defaultPacks}
 *                       instead of an empty selection
 */
public record PackPolicy(List<String> defaultPacks, Map<String, PackOverride> overrides, PackOverride fallback,
                         int failedReloads) {
    public static final PackPolicy EMPTY = new PackPolicy(List.of(), Map.of(), PackOverride.NONE, 0);
    private static final String GROUP_PREFIX = "$$";

    public PackPolicy {
        defaultPacks = List.copyOf(defaultPacks);
        overrides = Map.copyOf(overrides);
    }

    public PackOverride overrideFor(String packId) {
        return overrides.getOrDefault(packId, fallback);
    }

    /**
     * One pack's overrides; {@code null} leaves the pack's own value.
     *
     * @param required        always selected, cannot be removed
     * @param forceCompatible treated as compatible whatever its pack format
     * @param fixedPosition   cannot be moved in the list
     * @param defaultPosition where it is inserted (TOP or BOTTOM)
     */
    public record PackOverride(@Nullable Boolean required, @Nullable Boolean forceCompatible,
                               @Nullable Boolean fixedPosition, @Nullable Pack.Position defaultPosition) {
        public static final PackOverride NONE = new PackOverride(null, null, null, null);

        public boolean isEmpty() {
            return equals(NONE);
        }
    }

    /** Parses the policy file's text; malformed parts throw {@link IllegalArgumentException}. */
    public static PackPolicy parse(String json) {
        JsonElement root;
        try {
            root = JsonParser.parseString(json);
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("not JSON: " + e.getMessage(), e);
        }
        if (!root.isJsonObject()) {
            throw new IllegalArgumentException("the policy must be a JSON object");
        }
        JsonObject object = root.getAsJsonObject();
        List<String> defaults = new ArrayList<>();
        if (object.has("default_packs")) {
            for (JsonElement id : array(object, "default_packs")) {
                defaults.add(id.getAsString());
            }
        }
        int failed = object.has("failed_reloads_per_session") ? object.get("failed_reloads_per_session").getAsInt() : 5;
        PackOverride fallback = object.has("default_overrides") ? override(object.get("default_overrides")) : PackOverride.NONE;
        Map<String, PackOverride> overrides = new LinkedHashMap<>();
        if (object.has("pack_overrides")) {
            JsonObject entries = object.getAsJsonObject("pack_overrides");
            Map<String, List<String>> groups = new HashMap<>();
            for (Map.Entry<String, JsonElement> entry : entries.entrySet()) {
                if (entry.getValue().isJsonArray()) {
                    List<String> ids = new ArrayList<>();
                    for (JsonElement id : entry.getValue().getAsJsonArray()) {
                        ids.add(id.getAsString());
                    }
                    groups.put(entry.getKey(), ids);
                }
            }
            for (Map.Entry<String, JsonElement> entry : entries.entrySet()) {
                if (!entry.getValue().isJsonObject()) {
                    continue;
                }
                PackOverride parsed = override(entry.getValue());
                String key = entry.getKey();
                if (key.startsWith(GROUP_PREFIX)) {
                    List<String> ids = groups.get(key.substring(GROUP_PREFIX.length()));
                    if (ids == null) {
                        throw new IllegalArgumentException("unknown pack group " + key);
                    }
                    ids.forEach(id -> overrides.put(id, parsed));
                } else {
                    overrides.put(key, parsed);
                }
            }
        }
        return new PackPolicy(defaults, overrides, fallback, Math.max(0, failed));
    }

    private static JsonArray array(JsonObject object, String key) {
        JsonElement element = object.get(key);
        if (!element.isJsonArray()) {
            throw new IllegalArgumentException(key + " must be an array");
        }
        return element.getAsJsonArray();
    }

    private static PackOverride override(JsonElement element) {
        if (!element.isJsonObject()) {
            throw new IllegalArgumentException("a pack override must be an object");
        }
        JsonObject object = element.getAsJsonObject();
        Pack.Position position = null;
        if (object.has("default_position")) {
            try {
                position = Pack.Position.valueOf(object.get("default_position").getAsString().toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException ignored) {
                // Unknown positions are ignored, as Resource Pack Overrides did.
            }
        }
        // Resource Pack Overrides only honoured "true" for these switches; false meant "unchanged".
        Boolean required = flagTrue(object, "required");
        Boolean compatible = flagTrue(object, "force_compatible");
        Boolean fixed = object.has("fixed_position") ? object.get("fixed_position").getAsBoolean() : null;
        return new PackOverride(required, compatible, fixed, position);
    }

    @Nullable
    private static Boolean flagTrue(JsonObject object, String key) {
        return object.has(key) && object.get(key).getAsBoolean() ? Boolean.TRUE : null;
    }
}
