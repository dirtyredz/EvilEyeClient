package io.github.dirtyredz.evileyeclient.options.defaults;

import io.github.dirtyredz.evileyeclient.options.defaults.KeyDefaults.Binding;
import io.github.dirtyredz.evileyeclient.options.defaults.KeyDefaults.Decision;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/** First-install key rules against lines in the pack's real keybindings.txt and instance options.txt syntax. */
class KeyDefaultsTest {
    private static final Map<String, Binding> PACK = KeyDefaults.parse(List.of(
            "key_chloride.zoom:key.keyboard.z",
            "key_key.evileye_client.crafting.compress_stack:key.keyboard.k",
            "key_key.mca.skin_library:key.keyboard.unknown",
            "not a key line",
            "key_broken"));

    @Test
    void parsesKeysAndModifiersAndSkipsOtherLines() {
        Map<String, Binding> saved = KeyDefaults.parse(List.of(
                "version:3955",
                "key_key.craftingtweaks.compress_one:key.keyboard.k:CONTROL",
                "resourcePacks:[\"vanilla\"]"));
        assertEquals(Map.of("key.craftingtweaks.compress_one", new Binding("key.keyboard.k", "CONTROL")), saved);
        assertEquals(3, PACK.size());
        assertEquals(new Binding("key.keyboard.unknown", null), PACK.get("key.mca.skin_library"));
    }

    @Test
    void aFreshInstanceGetsThePackKeyAsDefaultAndValue() {
        Decision decision = KeyDefaults.decide("chloride.zoom", PACK, Map.of(), null);
        assertEquals(new Binding("key.keyboard.z", null), decision.packDefault());
        assertEquals(new Binding("key.keyboard.z", null), decision.applyNow());
    }

    @Test
    void aSavedChoiceIsNeverOverwrittenButResetStillRestoresThePackKey() {
        Map<String, Binding> saved = Map.of("chloride.zoom", new Binding("key.keyboard.c", null));
        Decision decision = KeyDefaults.decide("chloride.zoom", PACK, saved, null);
        assertEquals(new Binding("key.keyboard.z", null), decision.packDefault());
        assertNull(decision.applyNow());
    }

    @Test
    void aLegacySavedBindingCarriesOverOnceAndBeatsThePackDefault() {
        Map<String, Binding> saved = Map.of("key.craftingtweaks.compress_stack", new Binding("key.keyboard.j", "ALT"));
        Decision decision = KeyDefaults.decide("key.evileye_client.crafting.compress_stack", PACK, saved,
                "key.craftingtweaks.compress_stack");
        assertEquals(new Binding("key.keyboard.k", null), decision.packDefault());
        assertEquals(new Binding("key.keyboard.j", "ALT"), decision.applyNow());

        Map<String, Binding> afterSave = Map.of("key.evileye_client.crafting.compress_stack", new Binding("key.keyboard.j", "ALT"),
                "key.craftingtweaks.compress_stack", new Binding("key.keyboard.k", null));
        assertNull(KeyDefaults.decide("key.evileye_client.crafting.compress_stack", PACK, afterSave,
                "key.craftingtweaks.compress_stack").applyNow());
    }

    @Test
    void aLegacyBindingAloneStillApplies() {
        Map<String, Binding> saved = Map.of("key.craftingtweaks.refill_last", new Binding("key.keyboard.tab", "CONTROL"));
        Decision decision = KeyDefaults.decide("key.evileye_client.crafting.refill_last", PACK, saved, "key.craftingtweaks.refill_last");
        assertNull(decision.packDefault());
        assertEquals(new Binding("key.keyboard.tab", "CONTROL"), decision.applyNow());
    }

    @Test
    void unlistedKeysAreLeftToTheirMod() {
        assertEquals(Decision.NONE, KeyDefaults.decide("key.jump", PACK, Map.of(), null));
    }
}
