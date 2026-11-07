package io.github.dirtyredz.evileyeclient.integration.emi;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RecipeFillRefreshTest {
    @Test
    void aNewRevisionRebuildsTheOpenRecipeScreenOnce() {
        RecipeFillRefresh refresh = new RecipeFillRefresh();
        assertTrue(refresh.due(3, true), "carried availability arrived while recipes are open");
        assertFalse(refresh.due(3, true), "the same revision never rebuilds twice");
        assertTrue(refresh.due(4, true), "a later change rebuilds again");
    }

    @Test
    void aRevisionSeenWithNoRecipeScreenIsNotReplayedLater() {
        RecipeFillRefresh refresh = new RecipeFillRefresh();
        assertFalse(refresh.due(5, false), "nothing to rebuild");
        assertFalse(refresh.due(5, true), "a screen opened later built its widgets from this state already");
    }

    @Test
    void withoutATweaksRevisionNothingIsRebuilt() {
        RecipeFillRefresh refresh = new RecipeFillRefresh();
        assertFalse(refresh.due(-1, true), "an older Tweaks offers no revision");
    }
}
