package io.github.dirtyredz.evileyeclient.hud.pickup;
import java.util.List;
/** Invalidation changes only presentation, never lifetime or merge history. */
public final class PickupPresentationPolicy {
    private int generation = Integer.MIN_VALUE;
    public void refresh(int current, List<PickupEntry> entries) {
        if (current != generation) {
            entries.forEach(PickupEntry::invalidate);
            generation = current;
        }
    }
}
