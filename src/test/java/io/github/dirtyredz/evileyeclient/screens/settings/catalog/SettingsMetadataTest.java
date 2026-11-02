package io.github.dirtyredz.evileyeclient.screens.settings.catalog;
import io.github.dirtyredz.evileyeclient.config.ClientConfig;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class SettingsMetadataTest {
    @Test void noStalePathsAndActivationContracts() {
        assertTrue(SpecCatalog.values(ClientConfig.SPEC).keySet().containsAll(SettingsMetadata.paths()));
        assertEquals("Resource reload", SettingsMetadata.activation("health.hearts.colors"));
        assertEquals("Live after Apply", SettingsMetadata.activation("effects.hud.offsetX"));
        assertEquals("Reopen relevant screen", SettingsMetadata.activation("equipment.enabled"));
    }
}
