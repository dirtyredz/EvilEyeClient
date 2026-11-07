package io.github.dirtyredz.evileyeclient.inventory.equipment.navigation;

import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentTab;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.PanelTab;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The pending switch: arrival, refusal, stale answers, timeout and the preferred equipment view. */
class PanelTransitionsTest {
    @Test
    void theTargetScreenEndsThePendingSwitch() {
        PanelTransitions transitions = new PanelTransitions();
        transitions.started(PanelTab.ENDER, 100);
        assertTrue(transitions.pending());
        transitions.opened("backpack");
        assertTrue(transitions.pending(), "another screen does not answer it");
        transitions.opened("ender");
        assertFalse(transitions.pending());
    }

    @Test
    void aRefusalClearsTheSwitchAndThePreferredView() {
        PanelTransitions transitions = new PanelTransitions();
        transitions.started(PanelTab.COSMETICS, 0);
        transitions.rejected("ender");
        assertTrue(transitions.pending(), "a stale refusal for another target is ignored");
        transitions.rejected("equipment");
        assertFalse(transitions.pending());
        assertNull(transitions.takePreferred());
    }

    @Test
    void thePreferredViewIsTakenOnce() {
        PanelTransitions transitions = new PanelTransitions();
        transitions.started(PanelTab.COSMETICS, 0);
        transitions.opened("equipment");
        assertEquals(EquipmentTab.COSMETICS, transitions.takePreferred());
        assertNull(transitions.takePreferred());
        transitions.started(PanelTab.BACKPACK, 0);
        assertNull(transitions.takePreferred(), "storage tabs have no equipment view");
    }

    @Test
    void anUnansweredSwitchTimesOut() {
        PanelTransitions transitions = new PanelTransitions();
        transitions.started(PanelTab.BACKPACK, 10);
        transitions.tick(10 + PanelTransitions.TIMEOUT_TICKS);
        assertTrue(transitions.pending());
        transitions.tick(11 + PanelTransitions.TIMEOUT_TICKS);
        assertFalse(transitions.pending());
    }

    @Test
    void disconnectForgetsEverything() {
        PanelTransitions transitions = new PanelTransitions();
        transitions.started(PanelTab.INFO, 0);
        transitions.reset();
        assertFalse(transitions.pending());
        assertNull(transitions.takePreferred());
    }

    @Test
    void theScreenAFinishedSwitchOpenedHasAUsableStrip() {
        // Regression (0.12.0): the strip was built before the arrival ended the switch, so every tab was inactive.
        PanelTransitions transitions = new PanelTransitions();
        transitions.started(PanelTab.BACKPACK, 0);
        assertTrue(PanelShell.settle(transitions, "backpack"));
        assertFalse(transitions.pending());
    }

    @Test
    void theTrashIsADestinationLikeAStorageTab() {
        PanelTransitions transitions = new PanelTransitions();
        transitions.started(PanelTab.TRASH, 0);
        assertFalse(PanelShell.settle(transitions, "equipment"), "another screen does not end the trash switch");
        assertTrue(PanelShell.settle(transitions, "trash"), "the Trash Can arriving does");
        transitions.started(PanelTab.TRASH, 0);
        transitions.rejected("trash");
        assertFalse(transitions.pending(), "a refusal frees the strip");
        assertNull(transitions.takePreferred(), "no equipment view is remembered for the trash");
        transitions.started(PanelTab.TRASH, 0);
        transitions.tick(PanelTransitions.TIMEOUT_TICKS + 1);
        assertFalse(transitions.pending(), "an unanswered request times out");
        transitions.started(PanelTab.TRASH, 0);
        transitions.reset();
        assertFalse(transitions.pending(), "a disconnect forgets it");
    }

    @Test
    void aScreenForAnotherTargetLeavesTheStripInactiveWhileSwitching() {
        PanelTransitions transitions = new PanelTransitions();
        transitions.started(PanelTab.ENDER, 0);
        assertFalse(PanelShell.settle(transitions, "backpack"));
    }
}
