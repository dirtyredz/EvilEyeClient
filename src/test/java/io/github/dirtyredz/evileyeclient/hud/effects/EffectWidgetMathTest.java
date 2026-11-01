package io.github.dirtyredz.evileyeclient.hud.effects;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EffectWidgetMathTest {
    @Test
    void clockFormats() {
        assertEquals("0:05", EffectWidgetMath.clock(100));
        assertEquals("4:59", EffectWidgetMath.clock(5980));
        assertEquals("1:00:00", EffectWidgetMath.clock(72000));
    }

    @Test
    void shortClockUsesTheLargestUnit() {
        assertEquals("40s", EffectWidgetMath.shortClock(800));
        assertEquals("5m", EffectWidgetMath.shortClock(20 * 60 * 5 + 20 * 30));
        assertEquals("3h", EffectWidgetMath.shortClock(20 * 3600 * 3));
        assertEquals("2d", EffectWidgetMath.shortClock(20 * 3600 * 49));
    }

    @Test
    void blinkOnlyInTheLastTenSeconds() {
        assertEquals(1F, EffectWidgetMath.blink(201, false, false));
        assertEquals(1F, EffectWidgetMath.blink(100, true, false), "ambient effects never blink");
        assertEquals(1F, EffectWidgetMath.blink(100, false, true), "infinite effects never blink");
        float early = EffectWidgetMath.blink(200, false, false);
        assertTrue(early > 0.4F && early < 1F);
        float late = EffectWidgetMath.blink(5, false, false);
        assertTrue(late >= -0.25F && late < 0.5F);
    }

    @Test
    void menuBlacklistMatchesIdsAndWholeMods() {
        List<String> patterns = List.of("curios:curios_container", "tconstruct:*", "mekanism:*");
        assertTrue(EffectWidgetMath.menuMatches("curios:curios_container", patterns));
        assertTrue(EffectWidgetMath.menuMatches("tconstruct:crafting_station", patterns));
        assertFalse(EffectWidgetMath.menuMatches("curios:other", patterns));
        assertFalse(EffectWidgetMath.menuMatches("minecraft:generic_9x3", patterns));
        assertFalse(EffectWidgetMath.menuMatches("mekanismgenerators:x", patterns));
    }

    @Test
    void darkEffectColoursAreLifted() {
        assertEquals(0x123456, EffectWidgetMath.readable(0x123456));
        int lifted = EffectWidgetMath.readable(0x101010);
        assertEquals(0x808080, lifted);
    }
}
