package io.github.dirtyredz.evileyeclient.inventory.actionrail.refill;

import io.github.dirtyredz.evileyeclient.inventory.actionrail.refill.AutoRefillClientState.Preferences;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AutoRefillClientStateTest {
    @Test void sendsOnlyNegotiatedChangesAndSuspendsForEveryGui() {
        var state = new AutoRefillClientState();
        assertTrue(state.update(false, true, false).isEmpty());
        assertEquals(new Preferences(true, false), state.update(true, true, false).orElseThrow());
        assertTrue(state.update(true, true, false).isEmpty());
        assertEquals(new Preferences(true, true), state.update(true, true, true).orElseThrow());
        assertEquals(new Preferences(false, true), state.update(true, false, true).orElseThrow());
        assertEquals(new Preferences(false, false), state.update(true, false, false).orElseThrow());
    }

    @Test void reconnectResendsEvenUnchangedPreferences() {
        var state = new AutoRefillClientState();
        state.update(true, true, false);
        state.reset();
        assertTrue(state.update(true, true, false).isPresent());
        state.update(false, true, false);
        assertTrue(state.update(true, true, false).isPresent());
    }
}
