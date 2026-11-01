package io.github.dirtyredz.evileyeclient.screens.controls;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Query parsing and per-field matching. */
class KeySearchQueryTest {
    private static final KeyRecord JUMP = new KeyRecord("Jump", "Movement", "Space", false, false);
    private static final KeyRecord SNEAK = new KeyRecord("Sneak", "Movement", "Left Shift", false, false);
    private static final KeyRecord DROP = new KeyRecord("Drop Item", "Gameplay", "", true, false);

    @Test
    void blankQueryMatchesEverything() {
        assertTrue(KeySearchQuery.parse("   ").isEmpty());
        assertTrue(KeySearchQuery.parse(null).matches(JUMP));
    }

    @Test
    void plainTextMatchesNameCategoryOrKeyCaseInsensitively() {
        assertTrue(KeySearchQuery.parse("JUM").matches(JUMP));
        assertTrue(KeySearchQuery.parse("movement").matches(JUMP));
        assertTrue(KeySearchQuery.parse("shift").matches(SNEAK));
        assertFalse(KeySearchQuery.parse("shift").matches(JUMP));
    }

    @Test
    void prefixRestrictsToOneField() {
        assertTrue(KeySearchQuery.parse("name:jump").matches(JUMP));
        assertFalse(KeySearchQuery.parse("name:movement").matches(JUMP));
        assertTrue(KeySearchQuery.parse("category:move").matches(SNEAK));
        assertFalse(KeySearchQuery.parse("category:jump").matches(JUMP));
        assertTrue(KeySearchQuery.parse("key:space").matches(JUMP));
        assertFalse(KeySearchQuery.parse("key:jump").matches(JUMP));
        assertTrue(KeySearchQuery.parse("KEY:Space").matches(JUMP));
    }

    @Test
    void termsAreAnded() {
        KeySearchQuery query = KeySearchQuery.parse("category:movement shift");
        assertTrue(query.matches(SNEAK));
        assertFalse(query.matches(JUMP));
        assertFalse(query.matches(DROP));
    }

    @Test
    void danglingPrefixIsIgnoredWhileTyping() {
        KeySearchQuery query = KeySearchQuery.parse("name:");
        assertTrue(query.isEmpty());
        assertEquals(1, KeySearchQuery.parse("key: jump").terms().size());
    }

    @Test
    void unknownPrefixIsPlainText() {
        KeySearchQuery query = KeySearchQuery.parse("foo:bar");
        assertEquals(KeySearchQuery.Field.ANY, query.terms().get(0).field());
        assertFalse(query.matches(JUMP));
    }
}
