package io.github.dirtyredz.evileyeclient.screens.settings.model;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class SettingsValidationTest {
    @Test void typedValuesAreNotClampedOrTruncated(){
        var setting=SettingsSessionTest.SETTING;
        assertThrows(NumberFormatException.class,()->SettingsValidation.parse(setting,"1.5"));
        assertFalse(SettingsValidation.error(setting,11).isEmpty());
        assertFalse(SettingsValidation.error(setting,1d).isEmpty());
        assertEquals("",SettingsValidation.error(setting,0));assertEquals("",SettingsValidation.error(setting,10));
    }
}

