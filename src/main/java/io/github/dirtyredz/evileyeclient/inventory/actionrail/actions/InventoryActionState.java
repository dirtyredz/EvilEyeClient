package io.github.dirtyredz.evileyeclient.inventory.actionrail.actions;

import java.util.Optional;

/** Connection-local request bookkeeping. A screen/menu change must call reset before accepting a descriptor. */
public final class InventoryActionState {
    public static final int VERSION = 1;
    private Descriptor descriptor;
    private long sequence;
    private Request pending;

    public record Descriptor(int version, int container, long session, long revision) {
        public Descriptor {
            if (container < 0 || session == 0 || revision < 0) throw new IllegalArgumentException("Invalid descriptor");
        }
    }

    public record Request(int container, long session, long revision, long sequence) { }

    public void describe(Descriptor next) {
        if (next.version() != VERSION) { reset(); return; }
        if (descriptor != null && descriptor.container() == next.container()
                && descriptor.session() == next.session() && next.revision() < descriptor.revision()) return;
        if (!next.equals(descriptor)) pending = null;
        descriptor = next;
    }

    public Optional<Request> begin(int currentContainer) {
        if (descriptor == null || descriptor.container() != currentContainer || pending != null
                || sequence == Long.MAX_VALUE) return Optional.empty();
        pending = new Request(descriptor.container(), descriptor.session(), descriptor.revision(), ++sequence);
        return Optional.of(pending);
    }

    public boolean complete(Request result) {
        if (pending == null || !pending.equals(result)) return false;
        // The accepted or rejected result must be followed by a fresh descriptor; never reuse the old snapshot.
        pending = null;
        descriptor = null;
        return true;
    }

    public boolean pending() { return pending != null; }

    public void reset() {
        descriptor = null;
        pending = null;
        // Do not reuse sequence numbers when a late response crosses a screen/connection reset.
    }
}
