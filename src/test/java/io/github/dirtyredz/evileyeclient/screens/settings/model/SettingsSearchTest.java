package io.github.dirtyredz.evileyeclient.screens.settings.model;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class SettingsSearchTest {
    @Test void matchesAcrossProviderSectionPathAndDescription(){
        assertTrue(SettingsSearch.matches("evileye_tweaks",SettingsSessionTest.SETTING,"tweaks group description"));
        assertFalse(SettingsSearch.matches("evileye_client",SettingsSessionTest.SETTING,"missing"));
        assertEquals(java.util.List.of(new SettingsSearch.Span(0,5),new SettingsSearch.Span(6,11)),SettingsSearch.spans("Value value","VALUE"));
    }
}

