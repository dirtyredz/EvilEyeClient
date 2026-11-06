package io.github.dirtyredz.evileyeclient.inventory.actionrail.sorting;

/** A consumed snapshot stays consumed until the server publishes a different token. */
public final class SortRequestState {
    private long submitted;

    public boolean begin(long token) {
        if (token == 0 || token == submitted) return false;
        submitted = token;
        return true;
    }

    public void rejected() { submitted = 0; }
}
