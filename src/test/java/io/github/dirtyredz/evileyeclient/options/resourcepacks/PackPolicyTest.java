package io.github.dirtyredz.evileyeclient.options.resourcepacks;

import io.github.dirtyredz.evileyeclient.options.resourcepacks.PackPolicy.PackOverride;
import net.minecraft.server.packs.repository.Pack;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Resource Pack Overrides' schema 2 as the pack writes it. */
class PackPolicyTest {
    private static final String PACK_POLICY = """
            {
              "schema_version": 2,
              "default_packs": [
                "file/FreshAnimations_v1.11.1_1.20+.zip",
                "file/Eat Quiet 1.0.0_1.20-1.21.zip",
                "file/New Hearts 1.9-15w49b.zip",
                "mod/towntalk:respack",
                "file/evil-eye-cozy-overrides"
              ],
              "pack_overrides": {
                "file/Eat Quiet 1.0.0_1.20-1.21.zip": { "required": true },
                "file/New Hearts 1.9-15w49b.zip": { "force_compatible": true }
              }
            }
            """;

    @Test
    void keepsTheDefaultOrderAndPerPackOverrides() {
        PackPolicy policy = PackPolicy.parse(PACK_POLICY);
        assertEquals(List.of("file/FreshAnimations_v1.11.1_1.20+.zip", "file/Eat Quiet 1.0.0_1.20-1.21.zip",
                "file/New Hearts 1.9-15w49b.zip", "mod/towntalk:respack", "file/evil-eye-cozy-overrides"), policy.defaultPacks());
        assertEquals(new PackOverride(true, null, null, null), policy.overrideFor("file/Eat Quiet 1.0.0_1.20-1.21.zip"));
        assertEquals(new PackOverride(null, true, null, null), policy.overrideFor("file/New Hearts 1.9-15w49b.zip"));
        assertTrue(policy.overrideFor("vanilla").isEmpty());
        assertEquals(5, policy.failedReloads());
    }

    @Test
    void falseSwitchesMeanUnchangedAndGroupsExpand() {
        PackPolicy policy = PackPolicy.parse("""
                { "failed_reloads_per_session": 2,
                  "default_overrides": { "default_position": "top" },
                  "pack_overrides": {
                    "cozy": ["file/a", "file/b"],
                    "$$cozy": { "fixed_position": true, "required": false },
                    "file/c": { "default_position": "sideways" } } }
                """);
        assertEquals(new PackOverride(null, null, true, null), policy.overrideFor("file/a"));
        assertEquals(new PackOverride(null, null, true, null), policy.overrideFor("file/b"));
        assertEquals(PackOverride.NONE, policy.overrideFor("file/c"));
        assertEquals(new PackOverride(null, null, null, Pack.Position.TOP), policy.overrideFor("file/other"));
        assertEquals(2, policy.failedReloads());
        assertTrue(policy.defaultPacks().isEmpty());
    }

    @Test
    void anUnknownGroupOrNonObjectIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> PackPolicy.parse("{\"pack_overrides\": {\"$$missing\": {}}}"));
        assertThrows(IllegalArgumentException.class, () -> PackPolicy.parse("[]"));
        assertThrows(IllegalArgumentException.class, () -> PackPolicy.parse("{"));
    }
}
