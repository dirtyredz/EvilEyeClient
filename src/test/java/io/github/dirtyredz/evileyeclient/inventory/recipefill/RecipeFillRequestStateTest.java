package io.github.dirtyredz.evileyeclient.inventory.recipefill;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RecipeFillRequestStateTest {
    private final Object menu = new Object();
    private final Object connection = new Object();

    @Test
    void onePendingRequestAtATime() {
        var state = new RecipeFillRequestState();
        assertTrue(state.begin(menu, connection, 0));
        assertFalse(state.begin(menu, connection, 10), "a second click while pending is refused, never sent");
        assertTrue(state.pending(menu, connection, 10));
        state.resolve("filled");
        assertFalse(state.pending(menu, connection, 20));
        assertTrue(state.begin(menu, connection, 30));
    }

    @Test
    void refusalIsKeptForItsMenuUntilTheNextAttempt() {
        var state = new RecipeFillRequestState();
        state.begin(menu, connection, 0);
        state.resolve("no_space");
        assertEquals("no_space", state.refusal(menu));
        assertNull(state.refusal(new Object()), "another menu shows no stale refusal");
        state.begin(menu, connection, 5);
        assertNull(state.refusal(menu), "a new attempt clears it");
    }

    @Test
    void menuReplacementReconnectAndTimeoutEndPending() {
        var state = new RecipeFillRequestState();
        state.begin(menu, connection, 0);
        assertFalse(state.pending(new Object(), connection, 1), "menu replaced");
        state.begin(menu, connection, 0);
        assertFalse(state.pending(menu, new Object(), 1), "reconnected");
        state.begin(menu, connection, 0);
        assertTrue(state.pending(menu, connection, RecipeFillRequestState.TIMEOUT_NANOS));
        assertFalse(state.pending(menu, connection, RecipeFillRequestState.TIMEOUT_NANOS + 1), "a lost status times out");
    }

    @Test
    void staleReplyAfterCancelIsHarmless() {
        var state = new RecipeFillRequestState();
        state.begin(menu, connection, 0);
        state.cancel();
        state.resolve("stale");
        assertFalse(state.pending(menu, connection, 1));
        assertEquals("stale", state.refusal(menu));
    }
}
