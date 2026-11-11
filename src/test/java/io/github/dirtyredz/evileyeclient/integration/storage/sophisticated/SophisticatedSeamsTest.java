package io.github.dirtyredz.evileyeclient.integration.storage.sophisticated;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Headless guards for the Backpack tab's Sophisticated Core seams: registered, gated, loud on a missed target, and
 * scoped to the panel's host so native Sophisticated screens never change. Whether the injections apply is checked by
 * the pack's client transformation audit, not here.
 */
class SophisticatedSeamsTest {
    private static final Path MIXINS = Path.of("src/main/java/io/github/dirtyredz/evileyeclient/integration/storage/sophisticated/mixin");

    @Test
    void theConfigIsRegisteredGatedAndRequired() throws Exception {
        String config = Files.readString(Path.of("src/main/resources/evileye_client.sophisticated.mixins.json"));
        assertTrue(config.contains("\"plugin\": \"io.github.dirtyredz.evileyeclient.integration.storage.sophisticated.SophisticatedMixinGate\""));
        assertTrue(config.contains("\"defaultRequire\": 1"));
        assertTrue(config.contains("\"client\""));
        assertFalse(config.contains("\"mixins\""), "client only: a dedicated server never loads Sophisticated screens");
        for (String mixin : new String[]{"SettingsScreenAccess", "SettingsScreenMixin", "SettingsTabBaseAccess", "StorageScreenBaseAccess", "StorageScreenBaseMixin", "UpgradeSettingsTabAccess"}) {
            assertTrue(config.contains("\"" + mixin + "\""), mixin + " is listed");
            assertTrue(Files.exists(MIXINS.resolve(mixin + ".java")), mixin + " exists");
        }
        String mods = Files.readString(Path.of("src/main/resources/META-INF/neoforge.mods.toml"));
        assertTrue(mods.contains("config=\"evileye_client.sophisticated.mixins.json\""));
        String gate = Files.readString(Path.of("src/main/java/io/github/dirtyredz/evileyeclient/integration/storage/sophisticated/SophisticatedMixinGate.java"));
        assertTrue(gate.contains("extends OptionalClientMixinGate") && gate.contains("\"sophisticatedcore\""), "Sophisticated Core only");
        String base = Files.readString(Path.of("src/main/java/io/github/dirtyredz/evileyeclient/integration/OptionalClientMixinGate.java"));
        assertTrue(base.contains("Dist.CLIENT"), "the shared gate keeps every optional mixin client-only");
    }

    @Test
    void everyInjectionActsOnlyOnThePanelHost() throws Exception {
        String mixin = Files.readString(MIXINS.resolve("StorageScreenBaseMixin.java"));
        int injections = mixin.split("@Inject\\(|@WrapWithCondition\\(", -1).length - 1;
        int scoped = mixin.split("instanceof BackpackPanelHost", -1).length - 1;
        assertEquals(4, injections);
        assertEquals(injections, scoped, "each seam checks the host before changing anything");
        String settings = Files.readString(MIXINS.resolve("SettingsScreenMixin.java"));
        assertEquals(4, settings.split("@Inject\\(|@WrapWithCondition\\(", -1).length - 1);
        assertEquals(4, settings.split("instanceof BackpackSettingsPanelHost", -1).length - 1);
    }
}
