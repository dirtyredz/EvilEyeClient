package io.github.dirtyredz.evileyeclient.tooltips.enchantments;

import java.util.ArrayList;
import java.util.List;

/**
 * Pure: the translation keys that may hold an enchantment's description, in lookup order. Mods and
 * resource packs ship these keys themselves (the convention Enchantment Descriptions established), so
 * any registered enchantment can be described; nothing here lists enchantments.
 *
 * <p>For each base ({@code enchantment.<namespace>.<path>}, then the enchantment's own name key when it
 * differs) and each suffix ({@code desc}, {@code description}, {@code info}): the plain key, then the
 * level-specific key ({@code <key>.<level>}).
 */
public final class DescriptionKeys {
    private static final String[] SUFFIXES = {"desc", "description", "info"};

    private DescriptionKeys() {
    }

    /**
     * @param namespace registry namespace
     * @param path      registry path ({@code /} becomes {@code .})
     * @param nameKey   the enchantment's own name translation key, or {@code null}
     * @param level     the level shown
     */
    public static List<String> candidates(String namespace, String path, String nameKey, int level) {
        List<String> keys = new ArrayList<>(12);
        String registryBase = "enchantment." + namespace + "." + path.replace('/', '.');
        add(keys, registryBase, level);
        if (nameKey != null && !nameKey.equals(registryBase)) {
            add(keys, nameKey, level);
        }
        return keys;
    }

    private static void add(List<String> keys, String base, int level) {
        for (String suffix : SUFFIXES) {
            String key = base + "." + suffix;
            keys.add(key);
            keys.add(key + "." + level);
        }
    }
}
