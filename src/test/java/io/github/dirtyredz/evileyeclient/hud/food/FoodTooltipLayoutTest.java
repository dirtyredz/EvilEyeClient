package io.github.dirtyredz.evileyeclient.hud.food;

import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Text and geometry of the one-line food and drink tooltips. */
class FoodTooltipLayoutTest {
    private static List<FoodTooltipLayout.Segment> food(int nutrition, float saturation) {
        return FoodTooltipLayout.food(nutrition, saturation, "Hunger", "Saturation", String::length);
    }

    @Test
    void breadRendersAsOneLine() {
        assertEquals("[hunger icon] +5 Hunger   [saturation icon] +6 Saturation", FoodTooltipLayout.plain(food(5, 6F)));
    }

    @Test
    void goldenCarrotShowsOneDecimal() {
        assertEquals("[hunger icon] +6 Hunger   [saturation icon] +14.4 Saturation", FoodTooltipLayout.plain(food(6, 14.4F)));
    }

    @Test
    void waterBottleRendersThirstAndQuenched() {
        assertEquals("[thirst icon] +4 Thirst   [quenched icon] +2 Quenched",
                FoodTooltipLayout.plain(FoodTooltipLayout.drink(4, 2F, "Thirst", "Quenched", String::length)));
    }

    @Test
    void numbersDropTrailingZeroAndRoundToOneDecimal() {
        assertEquals("+6", FoodTooltipLayout.number(6.0F));
        assertEquals("+1.3", FoodTooltipLayout.number(1.25F));
        assertEquals("+0.4", FoodTooltipLayout.number(0.36F));
        assertEquals("-2.5", FoodTooltipLayout.number(-2.5F));
        assertEquals("0", FoodTooltipLayout.number(0F));
        assertEquals("0", FoodTooltipLayout.number(0.04F));
    }

    @Test
    void negativeFoodIsFlaggedAndSigned() {
        List<FoodTooltipLayout.Segment> segments = food(-3, -1.5F);
        assertEquals("[hunger icon] -3 Hunger   [saturation icon] -1.5 Saturation", FoodTooltipLayout.plain(segments));
        assertTrue(segments.get(0).negative());
        assertTrue(segments.get(1).negative());
    }

    @Test
    void zeroStatsAreOmitted() {
        assertEquals("[saturation icon] +2 Saturation", FoodTooltipLayout.plain(food(0, 2F)));
        assertEquals("[hunger icon] +4 Hunger", FoodTooltipLayout.plain(food(4, 0F)));
        assertEquals("", FoodTooltipLayout.plain(food(0, 0F)));
        assertFalse(FoodTooltipLayout.shown(0.04F));
        assertTrue(FoodTooltipLayout.shown(-1F));
    }

    @Test
    void geometryPlacesTextAfterIconAndGroupsApart() {
        List<FoodTooltipLayout.Segment> segments = food(5, 6F);
        assertEquals(0, segments.get(0).x());
        assertEquals(9 + 2, segments.get(0).textX());
        // "+5 Hunger" is 9 wide in the test measure; the next group starts after a gap.
        assertEquals(9 + 2 + 9 + 8, segments.get(1).x());
        assertEquals(segments.get(1).x() + 7 + 2 + "+6 Saturation".length(), FoodTooltipLayout.width(segments, String::length));
    }
}
