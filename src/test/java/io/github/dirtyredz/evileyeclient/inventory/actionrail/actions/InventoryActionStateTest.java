package io.github.dirtyredz.evileyeclient.inventory.actionrail.actions;

import io.github.dirtyredz.evileyeclient.inventory.actionrail.actions.InventoryActionState.Descriptor;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InventoryActionStateTest {
    @Test void requiresNegotiatedDescriptorAndSuppressesDuplicateSubmission() {
        var state = new InventoryActionState();
        assertTrue(state.begin(1).isEmpty());
        state.describe(new Descriptor(2, 1, 23, 0));
        assertTrue(state.begin(1).isEmpty());
        state.describe(new Descriptor(1, 1, 23, 0));
        assertTrue(state.begin(2).isEmpty());
        var request = state.begin(1).orElseThrow();
        assertTrue(state.pending());
        state.describe(new Descriptor(1, 1, 23, 0));
        assertTrue(state.begin(1).isEmpty());
        assertTrue(state.complete(request));
        assertFalse(state.complete(request));
        assertTrue(state.begin(1).isEmpty());
    }

    @Test void oldResultCannotUnlockNewSessionOrRevision() {
        var state = new InventoryActionState();
        state.describe(new Descriptor(1, 1, 23, 0));
        var old = state.begin(1).orElseThrow();
        state.describe(new Descriptor(1, 1, 23, 1));
        var current = state.begin(1).orElseThrow();
        state.describe(new Descriptor(1, 1, 23, 0));
        assertFalse(state.complete(old));
        assertTrue(state.pending());
        state.reset();
        state.describe(new Descriptor(1, 1, 24, 0));
        var reopened = state.begin(1).orElseThrow();
        assertFalse(state.complete(current));
        assertTrue(state.complete(reopened));
        assertTrue(reopened.sequence() > current.sequence());
    }

    @Test void lifecycleResetDropsCapabilityAndPendingWork() {
        var state = new InventoryActionState();
        state.describe(new Descriptor(1, 0, 1, 0));
        var old = state.begin(0).orElseThrow();
        state.reset();
        assertFalse(state.pending());
        assertFalse(state.complete(old));
        assertTrue(state.begin(0).isEmpty());
    }
}
