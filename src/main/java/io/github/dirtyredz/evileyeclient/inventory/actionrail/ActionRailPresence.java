package io.github.dirtyredz.evileyeclient.inventory.actionrail;

/** Menu-lifetime capability memory, independent of a single-use request token. */
public final class ActionRailPresence {
    private final boolean[] seen = new boolean[3];

    public boolean visible(int action, boolean enabled, boolean ready) {
        seen[action] |= ready;
        return enabled && seen[action];
    }
}
