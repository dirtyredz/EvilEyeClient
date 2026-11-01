package io.github.dirtyredz.evileyeclient.hud.health;

import io.github.dirtyredz.evileyeclient.hud.health.HeartSprites.Drawing;
import io.github.dirtyredz.evileyeclient.hud.health.HeartSprites.Status;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Palettes become sprite ids: the pack's own hearts where configured, derived tints otherwise. */
class HeartSpritesTest {
    private static final HealthSettings PACK = HealthSettings.DEFAULT;

    @Test
    void healthRowsStartWithThePacksOwnHearts() {
        List<Drawing> rows = HeartSprites.rows(PACK.health(), true);
        assertEquals(11, rows.size());
        assertEquals("minecraft:hud/heart/full", rows.get(0).sprite(false, false, false).toString());
        assertEquals("evileye_client:heart/health/normal/f06e14/hardcore_half_blinking",
                rows.get(1).sprite(true, true, true).toString());
    }

    @Test
    void absorptionRowsUseTheAbsorbingFamily() {
        List<Drawing> rows = HeartSprites.rows(PACK.absorption(), false);
        assertEquals("minecraft:hud/heart/absorbing_half", rows.get(0).sprite(true, false, false).toString());
        assertEquals("evileye_client:heart/absorbing/normal/e1fa9b/full", rows.get(1).sprite(false, false, false).toString());
    }

    @Test
    void singleHealthStatusColourKeepsThePacksStatusHeartFirst() {
        List<Drawing> poisoned = HeartSprites.status(PACK.health(), true, Status.POISONED);
        assertEquals("minecraft:hud/heart/poisoned_full", poisoned.get(0).sprite(false, false, false).toString());
        assertEquals("evileye_client:heart/health/poisoned/739b00/full", poisoned.get(1).sprite(false, false, false).toString());
    }

    @Test
    void absorptionStatusUsesTwoTints() {
        List<Drawing> frozen = HeartSprites.status(PACK.absorption(), false, Status.FROZEN);
        assertEquals("evileye_client:heart/absorbing/frozen/90d136/full", frozen.get(0).sprite(false, false, false).toString());
        assertEquals("evileye_client:heart/absorbing/frozen/36d183/full", frozen.get(1).sprite(false, false, false).toString());
    }

    @Test
    void tintsDeriveFromTheMatchingVanillaSprite() {
        assertEquals("minecraft:hud/heart/withered_hardcore_full",
                HeartSprites.tintSource(true, Status.WITHERED, "hardcore_full").toString());
        assertEquals("minecraft:hud/heart/absorbing_half",
                HeartSprites.tintSource(false, Status.POISONED, "half").toString());
    }

    @Test
    void emptyRowsFallBackToThePacksHearts() {
        HealthSettings.Palette bare = new HealthSettings.Palette(false, List.of(), List.of(), List.of(), List.of());
        assertEquals(1, HeartSprites.rows(bare, true).size());
        assertEquals(2, HeartSprites.status(bare, true, Status.WITHERED).size());
    }
}
