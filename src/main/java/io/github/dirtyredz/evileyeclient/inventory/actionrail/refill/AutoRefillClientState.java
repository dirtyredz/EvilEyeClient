package io.github.dirtyredz.evileyeclient.inventory.actionrail.refill;

import java.util.Optional;

/** Change-only preferences. Connection changes must reset this state even if the GUI did not change. */
public final class AutoRefillClientState {
    public record Preferences(boolean enabled, boolean suspended) { }
    private Preferences sent;

    public Optional<Preferences> update(boolean negotiated, boolean enabled, boolean anyScreenOpen) {
        if (!negotiated) { reset(); return Optional.empty(); }
        Preferences next = new Preferences(enabled, anyScreenOpen);
        if (next.equals(sent)) return Optional.empty();
        sent = next;
        return Optional.of(next);
    }

    public void reset() { sent = null; }
}
