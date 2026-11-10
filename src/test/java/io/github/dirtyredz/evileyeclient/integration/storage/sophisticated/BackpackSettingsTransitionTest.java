package io.github.dirtyredz.evileyeclient.integration.storage.sophisticated;

import org.junit.jupiter.api.Test;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class BackpackSettingsTransitionTest {
    @Test void onlyMatchingSourceConnectionAndBackpackConsumeRequest() {
        Object source = new Object(), connection = new Object();
        UUID backpack = UUID.randomUUID();
        var state = new BackpackSettingsTransition();
        assertFalse(state.consume(source, connection, backpack, 0));
        assertTrue(state.begin(source, connection, backpack, 1));
        assertFalse(state.begin(source, connection, backpack, 2));
        assertTrue(state.consume(source, connection, backpack, 2));
        assertFalse(state.consume(source, connection, backpack, 3));
        state.begin(source, connection, backpack, 4);
        assertFalse(state.consume(new Object(), connection, backpack, 5));
        state.begin(source, connection, backpack, 6);
        assertFalse(state.consume(source, new Object(), backpack, 7));
        state.begin(source, connection, backpack, 8);
        assertFalse(state.consume(source, connection, UUID.randomUUID(), 9));
    }

    @Test void timeoutResetAndMissingIdentityFailClosed() {
        var state = new BackpackSettingsTransition();
        Object source = new Object(), connection = new Object();
        UUID backpack = UUID.randomUUID();
        assertFalse(state.begin(source, connection, null, 0));
        state.begin(source, connection, backpack, 0);
        assertFalse(state.consume(source, connection, backpack, 41));
        state.begin(source, connection, backpack, 42);
        state.reset();
        assertFalse(state.consume(source, connection, backpack, 43));
        state.begin(source, connection, backpack, 44);
        assertFalse(state.consume(source, connection, backpack, 43));
        assertTrue(state.begin(source, connection, backpack, 50));
        assertTrue(state.begin(source, connection, backpack, 91), "timeout allows retry");
        assertTrue(state.consume(source, connection, backpack, 92));
    }

    /** Settings -> back: the native stand-in menu opens a tick or two after the request and is swapped for the panel once. */
    @Test void settingsReturnSwapsTheNativeOpeningOnceWithinTheWindow() {
        Object key = new Object(), connection = new Object();
        UUID backpack = UUID.randomUUID();
        var state = new BackpackSettingsTransition();
        assertFalse(state.consume(key, connection, backpack, 0), "a native opening with no settings exit is left alone");
        assertTrue(state.begin(key, connection, backpack, 100));
        assertTrue(state.consume(key, connection, backpack, 102), "the native screen is replaced before it renders");
        assertFalse(state.consume(key, connection, backpack, 103), "a later native opening is not touched");
        state.begin(key, connection, backpack, 200);
        assertFalse(state.consume(key, connection, UUID.randomUUID(), 201), "another backpack's native screen is not touched");
        state.begin(key, connection, backpack, 300);
        assertFalse(state.consume(key, connection, backpack, 341), "a stale request expires");
    }
}
