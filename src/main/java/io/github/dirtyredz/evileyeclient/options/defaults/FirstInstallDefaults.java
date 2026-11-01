package io.github.dirtyredz.evileyeclient.options.defaults;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.dirtyredz.evileyeclient.EvilEyeClient;
import io.github.dirtyredz.evileyeclient.options.defaults.KeyDefaults.Binding;
import io.github.dirtyredz.evileyeclient.options.defaults.KeyDefaults.Decision;
import io.github.dirtyredz.evileyeclient.options.defaults.mixin.KeyMappingAccessor;
import net.minecraft.client.KeyMapping;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.settings.KeyModifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * First-install defaults from {@code config/defaultoptions/} (Default Options replacement):
 *
 * <ul>
 *   <li>{@code options.txt} and {@code servers.dat} are copied into the game directory when it has none
 *       (a brand-new instance), before vanilla reads them;</li>
 *   <li>{@code keybindings.txt} becomes each listed mapping's default (so "Reset" restores the pack's
 *       choice) and its current value wherever options.txt had no saved value at startup.</li>
 * </ul>
 *
 * Which keys options.txt held is captured once, at the first options load of the session, so a save
 * made later during startup cannot hide a key that was never chosen. Nothing here writes options.txt.
 */
public final class FirstInstallDefaults {
    public static final String FOLDER = "defaultoptions";
    private static final Logger LOGGER = LoggerFactory.getLogger(EvilEyeClient.MOD_ID);
    private static final Map<String, String> LEGACY_NAMES = new ConcurrentHashMap<>();

    private static Map<String, Binding> savedAtStartup;
    private static Map<String, Binding> packKeys;

    private FirstInstallDefaults() {
    }

    /**
     * Declares that {@code oldName} (an upstream mod's mapping this mod replaced) holds a player's choice
     * for {@code newName}; it is used once, while options.txt has nothing saved under the new name.
     */
    public static void legacyName(String newName, String oldName) {
        LEGACY_NAMES.put(newName, oldName);
    }

    /** First options load of the session: copy missing files, then remember which keys were saved. */
    public static synchronized void beforeFirstLoad(Path gameDirectory, Path optionsFile) {
        if (savedAtStartup != null) {
            return;
        }
        Path folder = FMLPaths.CONFIGDIR.get().resolve(FOLDER);
        copyIfMissing(folder.resolve("options.txt"), optionsFile);
        copyIfMissing(folder.resolve("servers.dat"), gameDirectory.resolve("servers.dat"));
        savedAtStartup = KeyDefaults.parse(readLines(optionsFile));
        packKeys = KeyDefaults.parse(readLines(folder.resolve("keybindings.txt")));
    }

    /** After each options load: pack defaults onto every listed mapping; values where none was saved. */
    public static synchronized void afterLoad(KeyMapping[] mappings) {
        if (savedAtStartup == null || (packKeys.isEmpty() && LEGACY_NAMES.isEmpty())) {
            return;
        }
        boolean changed = false;
        for (KeyMapping mapping : mappings) {
            Decision decision = KeyDefaults.decide(mapping.getName(), packKeys, savedAtStartup, LEGACY_NAMES.get(mapping.getName()));
            if (decision.packDefault() != null) {
                KeyMappingAccessor access = (KeyMappingAccessor) mapping;
                access.evileye$setDefaultKey(key(decision.packDefault()));
                access.evileye$setDefaultModifier(modifier(decision.packDefault()));
            }
            if (decision.applyNow() != null) {
                mapping.setKeyModifierAndCode(modifier(decision.applyNow()), key(decision.applyNow()));
                changed = true;
            }
        }
        if (changed) {
            KeyMapping.resetMapping();
        }
    }

    private static InputConstants.Key key(Binding binding) {
        try {
            return InputConstants.getKey(binding.key());
        } catch (IllegalArgumentException e) {
            LOGGER.warn("Unknown key {} in {}/keybindings.txt; leaving it unbound", binding.key(), FOLDER);
            return InputConstants.UNKNOWN;
        }
    }

    private static KeyModifier modifier(Binding binding) {
        return binding.modifier() == null ? KeyModifier.NONE : KeyModifier.valueFromString(binding.modifier());
    }

    private static void copyIfMissing(Path source, Path target) {
        if (Files.isRegularFile(source) && !Files.exists(target)) {
            try {
                Files.copy(source, target, StandardCopyOption.COPY_ATTRIBUTES);
                LOGGER.info("First launch: copied {} from {}", target.getFileName(), source.getParent());
            } catch (IOException e) {
                LOGGER.error("Could not copy {} to {}: {}", source, target, e.getMessage());
            }
        }
    }

    private static List<String> readLines(Path file) {
        if (!Files.isRegularFile(file)) {
            return List.of();
        }
        try {
            return Files.readAllLines(file, StandardCharsets.UTF_8);
        } catch (IOException e) {
            LOGGER.error("Could not read {}: {}", file, e.getMessage());
            return List.of();
        }
    }
}
