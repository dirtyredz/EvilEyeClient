package io.github.dirtyredz.evileyeclient.integration.railways;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Collection;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;

class NonConflictingKeysTest {
    /** Stand-in for Railways' CRKeys: a public static collection field, like the real one. */
    public static final class FakeKeys {
        public static final Set<Object> SET = Set.of("a", "b");
        public static final String NOT_A_COLLECTION = "x";
    }

    @Test
    void pairIsExemptOnlyWhenBothAreListed() {
        Set<String> listed = Set.of("a", "b");
        assertTrue(NonConflictingKeys.bothIn(listed, "a", "b"));
        assertFalse(NonConflictingKeys.bothIn(listed, "a", "vanilla"));
        assertFalse(NonConflictingKeys.bothIn(listed, "vanilla", "b"));
        assertFalse(NonConflictingKeys.bothIn(listed, "vanilla", "other"));
    }

    @Test
    void noRailwaysMeansNoExemption() {
        assertFalse(NonConflictingKeys.bothIn(null, "a", "b"));
        assertFalse(NonConflictingKeys.exempt(null, null));
    }

    @Test
    void lookupReadsTheStaticCollection() {
        Optional<Collection<?>> found = NonConflictingKeys.lookup(FakeKeys.class.getName(), "SET", getClass().getClassLoader());
        assertEquals(Set.of("a", "b"), found.orElseThrow());
    }

    @Test
    void lookupFailuresMeanNoExemption() {
        ClassLoader loader = getClass().getClassLoader();
        assertTrue(NonConflictingKeys.lookup("no.such.Class", "SET", loader).isEmpty());
        assertTrue(NonConflictingKeys.lookup(FakeKeys.class.getName(), "MISSING", loader).isEmpty());
        assertTrue(NonConflictingKeys.lookup(FakeKeys.class.getName(), "NOT_A_COLLECTION", loader).isEmpty());
    }

}
