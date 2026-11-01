package io.github.dirtyredz.evileyeclient.screens.controls;

/** How the Key Binds list is ordered. Sorted views drop category headers. */
public enum SortOrder {
    NONE,
    A_Z,
    Z_A;

    public SortOrder next() {
        SortOrder[] all = values();
        return all[(ordinal() + 1) % all.length];
    }
}
