package io.github.dirtyredz.evileyeclient.integration.storage.dank;

import java.util.Arrays;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DankSyncPolicyTest {
    @Test void slotPacketsDoNotReorderPartiallyReceivedLargeStacks() {
        // Distinct items represented by their large counts. Server order differs
        // from the client's native order. Sorting after each update overwrites
        // the 4096 entry with a later packet, ending at [1024,1024,2048].
        int[] client = {1024, 2048, 4096};
        int[] server = {4096, 2048, 1024};
        for (int slot = 0; slot < server.length; slot++) {
            client[slot] = server[slot];
            if (DankSyncPolicy.autoSort(true, true)) Arrays.sort(client);
        }
        assertArrayEquals(server, client);
    }

    @Test void serverAutoSortAndExplicitDisabledStateArePreserved() {
        assertTrue(DankSyncPolicy.autoSort(true, false));
        assertFalse(DankSyncPolicy.autoSort(false, false));
        assertFalse(DankSyncPolicy.autoSort(false, true));
    }
}
