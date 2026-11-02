package io.github.dirtyredz.evileyeclient.inventory.cosmeticarmor;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The armour swap is visible only while the body runs, and always undone. */
class CosmeticArmorRenderScopeTest {
    private final CosmeticArmorRenderScope<String> scope = new CosmeticArmorRenderScope<>();
    private final Object player = new Object();

    private static List<String> worn() {
        return new ArrayList<>(List.of("boots", "legs", "chest", "head"));
    }

    @Test
    void substitutionIsVisibleInsideAndRestoredAfter() {
        List<String> armor = worn();
        List<String> seen = new ArrayList<>();
        scope.run(player, armor, slot -> slot == 1 ? "fancy legs" : null, () -> seen.addAll(armor));
        assertEquals(List.of("boots", "fancy legs", "chest", "head"), seen);
        assertEquals(worn(), armor);
    }

    @Test
    void nullFromDisplayLeavesTheSlot() {
        List<String> armor = worn();
        List<String> seen = new ArrayList<>();
        scope.run(player, armor, slot -> null, () -> seen.addAll(armor));
        assertEquals(worn(), seen);
    }

    @Test
    void exceptionStillRestoresAndPropagates() {
        List<String> armor = worn();
        IllegalStateException boom = new IllegalStateException("boom");
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () ->
                scope.run(player, armor, slot -> "x" + slot, () -> {
                    throw boom;
                }));
        assertSame(boom, thrown);
        assertEquals(worn(), armor);
        assertFalse(scope.active(player));
    }

    @Test
    void nestedRunWithTheSameKeyDoesNotSubstituteAgain() {
        List<String> armor = worn();
        List<String> inner = new ArrayList<>();
        List<String> afterNested = new ArrayList<>();
        scope.run(player, armor, slot -> "outer" + slot, () -> {
            scope.run(player, armor, slot -> "inner" + slot, () -> inner.addAll(armor));
            afterNested.addAll(armor);
            assertTrue(scope.active(player));
        });
        assertEquals(List.of("outer0", "outer1", "outer2", "outer3"), inner);
        assertEquals(inner, afterNested);
        assertEquals(worn(), armor);
        assertFalse(scope.active(player));
    }

    @Test
    void activeIsTrueOnlyInside() {
        List<String> armor = worn();
        assertFalse(scope.active(player));
        scope.run(player, armor, slot -> null, () -> assertTrue(scope.active(player)));
        assertFalse(scope.active(player));
    }

    @Test
    void aDifferentKeyIsIndependent() {
        Object other = new Object();
        List<String> armor = worn();
        List<String> otherArmor = worn();
        scope.run(player, armor, slot -> "a" + slot, () -> {
            assertFalse(scope.active(other));
            scope.run(other, otherArmor, slot -> "b" + slot, () -> {
                assertEquals("b0", otherArmor.get(0));
                assertEquals("a0", armor.get(0));
                assertTrue(scope.active(other));
            });
            assertEquals(worn(), otherArmor);
            assertEquals("a0", armor.get(0));
            assertTrue(scope.active(player));
        });
        assertEquals(worn(), armor);
    }
}
