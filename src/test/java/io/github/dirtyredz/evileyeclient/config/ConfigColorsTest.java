package io.github.dirtyredz.evileyeclient.config;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The colour formats the pack's translated settings use. */
class ConfigColorsTest {
    @Test
    void hexColours() {
        assertTrue(ConfigColors.isHex("#F06E14"));
        assertTrue(ConfigColors.isHex("#0f0f0f"));
        assertFalse(ConfigColors.isHex("F06E14"));
        assertFalse(ConfigColors.isHex("#F06E1"));
        assertEquals(0xF06E14, ConfigColors.parseHex("#F06E14"));
        assertEquals("#0F0F0F", ConfigColors.toHex(0x0F0F0F));
        assertEquals(List.of(0x739B00, 0x0F0F0F), ConfigColors.parseHexList(List.of("#739B00", "#0F0F0F")));
    }

    @Test
    void namedColours() {
        assertTrue(ConfigColors.isNamedOrHex("dark_gray"));
        assertTrue(ConfigColors.isNamedOrHex("WHITE"));
        assertFalse(ConfigColors.isNamedOrHex("bold"), "formatting codes are not colours");
        assertEquals(0x555555, ConfigColors.parseNamedOrHex("dark_gray"));
        assertEquals(0xAAAAAA, ConfigColors.parseNamedOrHex("GRAY"));
    }

    @Test
    void effectColourSentinel() {
        assertTrue(ConfigColors.isEffectOrNamed("EFFECT"));
        assertEquals(-1, ConfigColors.parseEffectOrNamed("EFFECT", -1));
        assertEquals(0xFFFFFF, ConfigColors.parseEffectOrNamed("WHITE", -1));
    }
}
