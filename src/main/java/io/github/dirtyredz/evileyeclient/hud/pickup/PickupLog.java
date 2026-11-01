package io.github.dirtyredz.evileyeclient.hud.pickup;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;

/**
 * The bounded, indexed pick-up log, oldest entry first. Merging is a hash lookup and moving the merged
 * entry to the newest position is O(1) (Pick Up Notifier scanned the list and removed from its front).
 * Holds no rendering state beyond what each {@link PickupEntry} caches.
 */
public final class PickupLog {
    private final LinkedHashMap<Object, PickupEntry> entries = new LinkedHashMap<>();

    /**
     * Records a pick-up.
     *
     * @param mergeKey    entries with an equal key merge; {@code null} never merges
     * @param visual      what to draw (opaque to the log)
     * @param amount      items or experience gained
     * @param displayTime ticks the entry stays
     * @param capacity    most entries kept; the oldest go first
     */
    public void add(Object mergeKey, Object visual, int amount, int displayTime, int capacity) {
        if (mergeKey != null) {
            PickupEntry existing = entries.remove(mergeKey);
            if (existing != null) {
                existing.merge(amount, displayTime);
                entries.put(mergeKey, existing);
                return;
            }
        }
        Object key = mergeKey != null ? mergeKey : new Object();
        int limit = Math.max(1, capacity);
        Iterator<PickupEntry> oldest = entries.values().iterator();
        while (entries.size() >= limit && oldest.hasNext()) {
            oldest.next();
            oldest.remove();
        }
        entries.put(key, new PickupEntry(visual, amount, displayTime));
    }

    /** Advances every timer and drops expired entries; untimed logs ({@code displayTime} 0) never expire. */
    public void tick(boolean timed) {
        if (!timed || entries.isEmpty()) {
            return;
        }
        Iterator<PickupEntry> it = entries.values().iterator();
        while (it.hasNext()) {
            if (it.next().tick()) {
                it.remove();
            }
        }
    }

    /** Oldest first. A copy, so callers may iterate while the log changes. */
    public List<PickupEntry> entries() {
        return new ArrayList<>(entries.values());
    }

    public boolean isEmpty() {
        return entries.isEmpty();
    }

    public int size() {
        return entries.size();
    }

    public void clear() {
        entries.clear();
    }
}
