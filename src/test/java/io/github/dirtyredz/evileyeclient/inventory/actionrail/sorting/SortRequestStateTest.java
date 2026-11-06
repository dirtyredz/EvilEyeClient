package io.github.dirtyredz.evileyeclient.inventory.actionrail.sorting;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SortRequestStateTest {
    @Test void repeatedClicksWaitForFreshServerSnapshotWithoutTimeout() {
        var state = new SortRequestState();
        assertFalse(state.begin(0));
        assertTrue(state.begin(123));
        for (int click = 0; click < 1000; click++) assertFalse(state.begin(123));
        assertFalse(state.begin(0));
        assertTrue(state.begin(124));
        assertFalse(state.begin(124));
    }

    @Test void rejectedSubmissionAndNewSessionCanRetry() {
        var state = new SortRequestState();
        assertTrue(state.begin(123));
        state.rejected();
        assertTrue(state.begin(123));
        assertTrue(new SortRequestState().begin(123));
    }
}
