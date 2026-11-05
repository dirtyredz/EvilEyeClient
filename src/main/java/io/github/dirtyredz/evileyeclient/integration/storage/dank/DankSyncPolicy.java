package io.github.dirtyredz.evileyeclient.integration.storage.dank;

/** Client slot writes must preserve server indices throughout a sync batch. */
public final class DankSyncPolicy {
    private DankSyncPolicy() { }

    public static boolean autoSort(boolean requested, boolean clientThread) {
        return requested && !clientThread;
    }
}
