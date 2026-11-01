package io.github.dirtyredz.evileyeclient.screens.controls;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Header retention, toggle modes and sorting over a record snapshot. */
class KeyEntryFilterTest {
    private static final List<KeyRecord> RECORDS = List.of(
            new KeyRecord("Jump", "Movement", "Space", false, true),      // 0
            new KeyRecord("Sneak", "Movement", "Left Shift", false, false), // 1
            new KeyRecord("Attack", "Gameplay", "Left Button", false, false), // 2
            new KeyRecord("Drop Item", "Gameplay", "", true, false),      // 3
            new KeyRecord("Chat", "Multiplayer", "T", false, true));      // 4

    private static List<KeyEntryFilter.Row> run(String query, KeyEntryFilter.Options options) {
        return KeyEntryFilter.filter(RECORDS, KeySearchQuery.parse(query), options);
    }

    private static KeyEntryFilter.Row header(int first) {
        return new KeyEntryFilter.Row(true, first);
    }

    private static KeyEntryFilter.Row key(int index) {
        return new KeyEntryFilter.Row(false, index);
    }

    @Test
    void emptyQueryShowsEverythingWithHeaders() {
        assertEquals(List.of(header(0), key(0), key(1), header(2), key(2), key(3), header(4), key(4)),
                run("", KeyEntryFilter.Options.DEFAULT));
    }

    @Test
    void headerStaysAboveItsVisibleEntriesOnly() {
        assertEquals(List.of(header(2), key(3)), run("drop", KeyEntryFilter.Options.DEFAULT));
        assertEquals(List.of(header(0), key(1)), run("sneak", KeyEntryFilter.Options.DEFAULT));
    }

    @Test
    void headersDisappearWhenNothingMatches() {
        assertEquals(List.of(), run("nothing-like-this", KeyEntryFilter.Options.DEFAULT));
    }

    @Test
    void categoryTermKeepsWholeGroup() {
        assertEquals(List.of(header(2), key(2), key(3)), run("category:gameplay", KeyEntryFilter.Options.DEFAULT));
    }

    @Test
    void unboundMode() {
        assertEquals(List.of(header(2), key(3)),
                run("", new KeyEntryFilter.Options(true, false, SortOrder.NONE)));
    }

    @Test
    void conflictMode() {
        assertEquals(List.of(header(0), key(0), header(4), key(4)),
                run("", new KeyEntryFilter.Options(false, true, SortOrder.NONE)));
    }

    @Test
    void modesAndSearchCombine() {
        assertEquals(List.of(header(4), key(4)),
                run("chat", new KeyEntryFilter.Options(false, true, SortOrder.NONE)));
        assertEquals(List.of(), run("chat", new KeyEntryFilter.Options(true, false, SortOrder.NONE)));
    }

    @Test
    void sortedViewsDropHeaders() {
        assertEquals(List.of(key(2), key(4), key(3), key(0), key(1)),
                run("", new KeyEntryFilter.Options(false, false, SortOrder.A_Z)));
        assertEquals(List.of(key(1), key(0), key(3), key(4), key(2)),
                run("", new KeyEntryFilter.Options(false, false, SortOrder.Z_A)));
    }

    @Test
    void sortCyclesThroughAllOrders() {
        assertEquals(SortOrder.A_Z, SortOrder.NONE.next());
        assertEquals(SortOrder.Z_A, SortOrder.A_Z.next());
        assertEquals(SortOrder.NONE, SortOrder.Z_A.next());
    }
}
