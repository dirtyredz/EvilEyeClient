package io.github.dirtyredz.evileyeclient.inventory.equipment.navigation;

import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentTab;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.PanelTab;

/**
 * The client's side of a tab switch that needs a new server menu. While one is pending the strip refuses further
 * switches (no storage slots are ever shown before the server's menu arrives). The pending switch ends when the
 * target's screen opens, the server refuses it, the connection ends, or {@value #TIMEOUT_TICKS} ticks pass. The
 * equipment view the player asked for (Cosmetics, say, from a storage tab) is kept until the equipment screen takes
 * it, and dropped with a refusal. Pure state; {@link #CLIENT} is the one instance the game uses.
 */
public final class PanelTransitions {
    public static final int TIMEOUT_TICKS = 40;
    public static final PanelTransitions CLIENT = new PanelTransitions();

    private PanelTab pending;
    private long since;
    private EquipmentTab preferred;

    public boolean pending() {
        return pending != null;
    }

    public PanelTab pendingTab() {
        return pending;
    }

    /** A request for {@code to} went to the server at {@code now}. */
    public void started(PanelTab to, long now) {
        pending = to;
        since = now;
        preferred = to.equipmentTab();
    }

    /** A panel screen showing {@code target} ("equipment", "backpack", "ender") opened. */
    public void opened(String target) {
        if (pending != null && pending.target().equals(target)) {
            pending = null;
        }
    }

    /** The server refused the switch to {@code target}. */
    public void rejected(String target) {
        if (pending != null && pending.target().equals(target)) {
            pending = null;
            preferred = null;
        }
    }

    /** Ends a switch the server never answered. */
    public void tick(long now) {
        if (pending != null && now - since > TIMEOUT_TICKS) {
            pending = null;
            preferred = null;
        }
    }

    /** The equipment view to show first, once; null for the default. */
    public EquipmentTab takePreferred() {
        EquipmentTab tab = preferred;
        preferred = null;
        return tab;
    }

    /** Forgets everything (disconnect). */
    public void reset() {
        pending = null;
        preferred = null;
    }
}
