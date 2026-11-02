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
            "key_key.mca.map:key.keyboard.m",
            "key_key.mca.skin_library:key.keyboard.unknown",
            "not a key line",
            "key_broken"));

    @Test
    void parsesKeysAndModifiersAndSkipsOtherLines() {
        Map<String, Binding> saved = KeyDefaults.parse(List.of(
                "version:3955",
                "key_key.mca.map:key.keyboard.m:CONTROL",
                "resourcePacks:[\"vanilla\"]"));
        assertEquals(Map.of("key.mca.map", new Binding("key.keyboard.m", "CONTROL")), saved);
        assertEquals(3, PACK.size());
        assertEquals(new Binding("key.keyboard.unknown", null), PACK.get("key.mca.skin_library"));
    }

    @Test
    void aFreshInstanceGetsThePackKeyAsDefaultAndValue() {
        Decision decision = KeyDefaults.decide("chloride.zoom", PACK, Map.of());
        assertEquals(new Binding("key.keyboard.z", null), decision.packDefault());
        assertEquals(new Binding("key.keyboard.z", null), decision.applyNow());
    }

    @Test
    void aSavedChoiceIsNeverOverwrittenButResetStillRestoresThePackKey() {
        Map<String, Binding> saved = Map.of("chloride.zoom", new Binding("key.keyboard.c", null));
        Decision decision = KeyDefaults.decide("chloride.zoom", PACK, saved);
        assertEquals(new Binding("key.keyboard.z", null), decision.packDefault());
        assertNull(decision.applyNow());
    }

    @Test
    void unlistedKeysAreLeftToTheirMod() {
        assertEquals(Decision.NONE, KeyDefaults.decide("key.jump", PACK, Map.of()));
    }

    @Test
    void placementAdoptsLegacyIncludingModifiersAndExplicitUnbinding() {
        String owned = "key.evileye_client.placement.toggle";
        Binding unbound = new Binding("key.keyboard.unknown", null);
        var pack = Map.of(owned, unbound);
        assertEquals(unbound, KeyDefaults.decide(owned, pack, Map.of()).applyNow());
        for (Binding legacy : List.of(unbound, new Binding("key.keyboard.p", "CONTROL"))) {
            assertEquals(legacy, KeyDefaults.decide(owned, pack, Map.of("key.fast_placement", legacy)).applyNow());
            assertEquals(legacy, KeyDefaults.decide(owned, Map.of(), Map.of("key.fast_placement", legacy)).applyNow());
            assertNull(KeyDefaults.decide(owned, pack, Map.of(owned, unbound, "key.fast_placement", legacy)).applyNow());
        }
    }
}
