package io.github.dirtyredz.evileyeclient.hud.health;

import io.github.dirtyredz.evileyeclient.hud.health.HeartSprites.Drawing;
import io.github.dirtyredz.evileyeclient.hud.health.HeartSprites.Status;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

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

    /** Every heart sprite vanilla 1.21.1 registers in the GUI atlas (assets/minecraft/textures/gui/sprites/hud/heart). */
    private static final Set<String> VANILLA = vanillaHearts();

    private static Set<String> vanillaHearts() {
        Set<String> ids = new HashSet<>();
        for (String family : new String[]{"", "absorbing_", "poisoned_", "withered_", "frozen_"}) {
            for (String variant : HeartSprites.VARIANTS) {
                ids.add("minecraft:hud/heart/" + family + variant);
            }
        }
        for (String container : new String[]{"container", "container_blinking", "container_hardcore", "container_hardcore_blinking"}) {
            ids.add("minecraft:hud/heart/" + container);
        }
        return ids;
    }

    @Test
    void everyRequestedHeartHasAVanillaRegisteredFallback() {
        for (boolean health : new boolean[]{true, false}) {
            HealthSettings.Palette palette = health ? PACK.health() : PACK.absorption();
            List<Drawing> drawings = new ArrayList<>(HeartSprites.rows(palette, health));
            for (Status status : Status.values()) {
                drawings.addAll(HeartSprites.status(palette, health, status));
            }
            for (Drawing drawing : drawings) {
                for (boolean half : new boolean[]{false, true}) {
                    for (boolean hardcore : new boolean[]{false, true}) {
                        for (boolean blinking : new boolean[]{false, true}) {
                            String fallback = drawing.fallback(half, hardcore, blinking).toString();
                            assertTrue(VANILLA.contains(fallback), "no vanilla sprite " + fallback + " for " + drawing);
                        }
                    }
                }
            }
        }
    }

    @Test
    void absorptionTintsFallBackToAbsorbingHeartsNotHealthHearts() {
        Drawing tinted = HeartSprites.tinted(false, Status.NORMAL, 0xE1FA9B);
        assertEquals("minecraft:hud/heart/absorbing_hardcore_half_blinking", tinted.fallback(true, true, true).toString());
        Drawing poisoned = HeartSprites.tinted(true, Status.POISONED, 0x739B00);
        assertEquals("minecraft:hud/heart/poisoned_full", poisoned.fallback(false, false, false).toString());
    }

    @Test
    void everyTintSourceIsVanillaRegistered() {
        for (boolean health : new boolean[]{true, false}) {
            for (Status status : Status.values()) {
                for (String variant : HeartSprites.VARIANTS) {
                    String id = HeartSprites.tintSource(health, status, variant).toString();
                    assertTrue(VANILLA.contains(id), id);
                }
            }
        }
    }

    @Test
    void spriteIdsResolveToFilesUnderTheGuiSpriteFolder() {
        // The 0.3.0 bug: files were looked up under textures/hud/heart (the plain texture folder), so every
        // tinted heart was skipped and drew as the missing texture.
        assertEquals("minecraft:textures/gui/sprites/hud/heart/absorbing_full.png",
                HeartSprites.spriteFile(ResourceLocation.withDefaultNamespace("hud/heart/absorbing_full")).toString());
    }
}
