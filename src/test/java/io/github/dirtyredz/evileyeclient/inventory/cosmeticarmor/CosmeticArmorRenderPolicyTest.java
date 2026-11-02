package io.github.dirtyredz.evileyeclient.inventory.cosmeticarmor;

import io.github.dirtyredz.evileyeclient.inventory.cosmeticarmor.CosmeticArmorRenderPolicy.Choice;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Precedence: skin hides, then cosmetic (when shown), then the real armour. */
class CosmeticArmorRenderPolicyTest {
    @Test
    void skinHidesRegardless() {
        for (boolean cosmetic : new boolean[]{true, false}) {
            for (boolean show : new boolean[]{true, false}) {
                assertEquals(Choice.HIDDEN, CosmeticArmorRenderPolicy.choose(cosmetic, true, show));
            }
        }
    }

    @Test
    void cosmeticShowsWhenEnabled() {
        assertEquals(Choice.COSMETIC, CosmeticArmorRenderPolicy.choose(true, false, true));
    }

    @Test
    void cosmeticFallsBackToRealWhenDisplayIsOff() {
        assertEquals(Choice.REAL, CosmeticArmorRenderPolicy.choose(true, false, false));
    }

    @Test
    void noCosmeticShowsReal() {
        assertEquals(Choice.REAL, CosmeticArmorRenderPolicy.choose(false, false, true));
        assertEquals(Choice.REAL, CosmeticArmorRenderPolicy.choose(false, false, false));
    }
}
