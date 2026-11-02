package io.github.dirtyredz.evileyeclient.screens.settings.model;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class SettingsSearchTest {
    @Test void searchBypassesNavigationAndCollapsedGroups(){
        var session=new SettingsSession();session.add(new SettingsSessionTest.Provider("evileye_tweaks"));
        var rows=io.github.dirtyredz.evileyeclient.screens.settings.widgets.SettingsList.rows(session,"evileye_client","other","description");
        assertEquals(1,rows.size());
        String group=io.github.dirtyredz.evileyeclient.screens.settings.widgets.SettingsList.group(rows.getFirst());
        assertEquals(1,io.github.dirtyredz.evileyeclient.screens.settings.widgets.SettingsList.grouped(rows,java.util.Set.of(group),false).size());
        assertEquals(2,io.github.dirtyredz.evileyeclient.screens.settings.widgets.SettingsList.grouped(rows,java.util.Set.of(group),true).size());
    }
    @Test void matchesAcrossProviderSectionPathAndDescription(){
        assertTrue(SettingsSearch.matches("evileye_tweaks",SettingsSessionTest.SETTING,"tweaks group description"));
        assertFalse(SettingsSearch.matches("evileye_client",SettingsSessionTest.SETTING,"missing"));
        assertEquals(java.util.List.of(new SettingsSearch.Span(0,5),new SettingsSearch.Span(6,11)),SettingsSearch.spans("Value value","VALUE"));
    }
}
