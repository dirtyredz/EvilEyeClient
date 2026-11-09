package io.github.dirtyredz.evileyeclient.integration.storage.sophisticated;

import java.util.UUID;

/** One short-lived request, bound to the exact panel, connection and backpack contents identity. Pure. */
public final class BackpackSettingsTransition {
    private Object source;
    private Object connection;
    private UUID backpack;
    private long started;

    public boolean begin(Object source, Object connection, UUID backpack, long tick) {
        if (backpack == null || source == null || connection == null) return false;
        if (this.source != null && tick - started <= 40 && this.connection == connection) return false;
        this.source = source;
        this.connection = connection;
        this.backpack = backpack;
        started = tick;
        return true;
    }

    public boolean consume(Object source, Object connection, UUID backpack, long tick) {
        boolean match = this.source != null && this.source == source && this.connection == connection
                && this.backpack.equals(backpack) && tick >= started && tick - started <= 40;
        reset();
        return match;
    }

    public void reset() { source = null; connection = null; backpack = null; }
}
