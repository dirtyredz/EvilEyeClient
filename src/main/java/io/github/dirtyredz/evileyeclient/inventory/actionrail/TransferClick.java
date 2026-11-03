package io.github.dirtyredz.evileyeclient.inventory.actionrail;

/** Click intent is independent of transfer direction. */
public final class TransferClick {
    private TransferClick() { }
    public static boolean matching(boolean shiftDown) { return !shiftDown; }
}
