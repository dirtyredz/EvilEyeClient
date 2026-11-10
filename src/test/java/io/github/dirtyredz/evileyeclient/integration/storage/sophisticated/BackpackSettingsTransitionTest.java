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
}
