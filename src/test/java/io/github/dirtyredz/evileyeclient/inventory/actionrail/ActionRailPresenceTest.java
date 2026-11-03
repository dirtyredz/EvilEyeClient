package io.github.dirtyredz.evileyeclient.inventory.actionrail;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ActionRailPresenceTest {
    @Test void consumedTokensDoNotRemoveOrReflowButtons() {
        var state = new ActionRailPresence();
        assertFalse(state.visible(2, true, false));
        for (int action = 0; action < 3; action++) assertTrue(state.visible(action, true, true));
        for (int action = 0; action < 3; action++) assertTrue(state.visible(action, true, false));
        assertFalse(state.visible(2, false, false));
        assertFalse(new ActionRailPresence().visible(2, true, false));
    }
}
