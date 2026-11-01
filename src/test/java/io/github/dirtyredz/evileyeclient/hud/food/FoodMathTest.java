package io.github.dirtyredz.evileyeclient.hud.food;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** AppleSkin's estimates of vanilla's food rules. */
class FoodMathTest {
    @Test
    void noNaturalRegenerationBelowEighteenHunger() {
        assertEquals(0F, FoodMath.naturalRegen(17, 10F, 0F));
        assertEquals(0F, FoodMath.healthFromFood(10, 0F, 0F, 4, 2F, true, 0, 0));
    }

    @Test
    void slowRegenerationGivesOneHealthPerSixExhaustionWithoutSaturation() {
        // 18 hunger, no saturation: one heal (6 exhaustion), then one hunger point is spent at 4: down to 17.
        assertEquals(1F, FoodMath.naturalRegen(18, 0F, 0F));
    }

    @Test
    void fullStomachWithSaturationHealsMore() {
        float withSaturation = FoodMath.naturalRegen(20, 10F, 0F);
        float without = FoodMath.naturalRegen(20, 0F, 0F);
        assertTrue(withSaturation > without, withSaturation + " > " + without);
        assertTrue(Float.isFinite(withSaturation));
    }

    @Test
    void nonFiniteInputsEstimateNothing() {
        assertEquals(0F, FoodMath.naturalRegen(20, Float.NaN, 0F));
        assertEquals(0F, FoodMath.naturalRegen(20, 5F, Float.POSITIVE_INFINITY));
    }

    @Test
    void regenerationEffectAddsItsHealing() {
        // Golden apple: Regeneration II for 100 ticks heals every 25 ticks: 4 health.
        assertEquals(4F, FoodMath.healthFromFood(16, 0F, 0F, 4, 9.6F, false, 100, 1));
    }

    @Test
    void gameRuleOffSkipsNaturalRegeneration() {
        assertEquals(0F, FoodMath.healthFromFood(20, 5F, 0F, 8, 12.8F, false, 0, 0));
        assertTrue(FoodMath.healthFromFood(20, 5F, 0F, 8, 12.8F, true, 0, 0) > 0F);
    }

    @Test
    void saturationGainIsCappedByResultingHunger() {
        assertEquals(7.2F, FoodMath.saturationGain(10, 2F, 6, 7.2F), 1e-6);
        assertEquals(7F, FoodMath.saturationGain(18, 15F, 4, 9.6F), 1e-6);
    }

    @Test
    void saturationFrames() {
        assertEquals(3, FoodMath.saturationFrame(5F, 0));
        assertEquals(3, FoodMath.saturationFrame(5F, 1));
        assertEquals(1, FoodMath.saturationFrame(5F, 2));
        assertEquals(-1, FoodMath.saturationFrame(5F, 3));
        assertEquals(2, FoodMath.saturationFrame(1.2F, 0));
        assertEquals(0, FoodMath.saturationFrame(0.4F, 0));
    }

    @Test
    void tooltipBars() {
        assertEquals(new FoodMath.Bars(4, null), FoodMath.Bars.of(8));
        assertEquals(new FoodMath.Bars(1, "x15"), FoodMath.Bars.of(30));
        assertEquals(new FoodMath.Bars(0, null), FoodMath.Bars.of(0));
        assertEquals(new FoodMath.Bars(1, "x0"), FoodMath.Bars.saturation(0F));
        assertEquals(new FoodMath.Bars(2, null), FoodMath.Bars.saturation(-3F));
        assertEquals(new FoodMath.Bars(1, "x13"), FoodMath.Bars.saturation(25F));
        assertNull(FoodMath.Bars.of(20).label());
    }

    @Test
    void flashRampsUpPausesAndRampsDown() {
        FlashAlpha flash = new FlashAlpha();
        assertEquals(0F, flash.alpha(0.65));
        for (int i = 0; i < 8; i++) {
            flash.tick();
        }
        assertEquals(0.65F, flash.alpha(0.65), 1e-6);
        for (int i = 0; i < 4; i++) {
            flash.tick();
        }
        assertEquals(0.65F, flash.alpha(0.65), 1e-6, "held at the top for a moment");
        for (int i = 0; i < 8; i++) {
            flash.tick();
        }
        assertEquals(0.5F * 0.65F, flash.alpha(0.65), 1e-6);
        flash.reset();
        assertEquals(0F, flash.alpha(1.0));
    }

    @Test
    void debugNumbersDropTrailingZeros() {
        assertEquals("3.2", FoodDebugText.trim(3.2F));
        assertEquals("4", FoodDebugText.trim(4F));
        assertEquals("0.25", FoodDebugText.trim(0.25F));
    }
}
