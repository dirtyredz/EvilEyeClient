package io.github.dirtyredz.evileyeclient.inventory.crafting;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.dirtyredz.evileyeclient.options.defaults.FirstInstallDefaults;
import net.minecraft.client.KeyMapping;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.client.settings.KeyModifier;
import org.lwjgl.glfw.GLFW;

import java.util.List;

/**
 * The crafting keys. They act only inside container screens (GUI conflict context). Defaults are Crafting
 * Tweaks 21.1.11's as saved in the pack's instances (K with Ctrl, none or Shift compresses one, a stack or
 * all; Ctrl+Tab and Tab refill the last recipe; the rest unbound). A binding saved under Crafting Tweaks'
 * name carries over once.
 */
public final class CraftingKeys {
    private static final String CATEGORY = "key.categories.evileye_client.crafting";
    private static final String LEGACY_PREFIX = "key.craftingtweaks.";
    private static final int UNBOUND = InputConstants.UNKNOWN.getValue();

    /**
     * One key.
     *
     * @param action    the server action id it requests
     * @param needsSlot acts on the hovered inventory slot rather than the grid
     * @param mapping   the key mapping
     */
    public record CraftingKey(String action, boolean needsSlot, KeyMapping mapping) {
    }

    /** Checked in this order, so a modified binding (Ctrl+K) wins over the bare key (K). */
    public static final List<CraftingKey> KEYS = List.of(
            key("compress_all", true, KeyModifier.SHIFT, GLFW.GLFW_KEY_K),
            key("compress_one", true, KeyModifier.CONTROL, GLFW.GLFW_KEY_K),
            key("compress_stack", true, KeyModifier.NONE, GLFW.GLFW_KEY_K),
            key("decompress_all", true, KeyModifier.NONE, UNBOUND),
            key("decompress_one", true, KeyModifier.NONE, UNBOUND),
            key("decompress_stack", true, KeyModifier.NONE, UNBOUND),
            key("refill_last", false, KeyModifier.CONTROL, GLFW.GLFW_KEY_TAB),
            key("refill_last_stack", false, KeyModifier.NONE, GLFW.GLFW_KEY_TAB),
            key("rotate", false, KeyModifier.NONE, UNBOUND),
            key("rotate_counter_clockwise", false, KeyModifier.NONE, UNBOUND),
            key("balance", false, KeyModifier.NONE, UNBOUND),
            key("spread", false, KeyModifier.NONE, UNBOUND),
            key("clear", false, KeyModifier.NONE, UNBOUND),
            key("force_clear", false, KeyModifier.NONE, UNBOUND));

    private CraftingKeys() {
    }

    private static CraftingKey key(String action, boolean needsSlot, KeyModifier modifier, int code) {
        KeyMapping mapping = new KeyMapping("key.evileye_client.crafting." + action, KeyConflictContext.GUI, modifier,
                InputConstants.Type.KEYSYM, code, CATEGORY);
        return new CraftingKey(action, needsSlot, mapping);
    }

    public static void register(RegisterKeyMappingsEvent event) {
        for (CraftingKey key : KEYS) {
            event.register(key.mapping());
            FirstInstallDefaults.legacyName(key.mapping().getName(), LEGACY_PREFIX + key.action());
        }
    }
}
