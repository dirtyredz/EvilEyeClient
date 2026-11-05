package io.github.dirtyredz.evileyeclient.inventory.storagetabs;

import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A tab shows only when its target exists; a modal editor hides both. */
class StorageTabPolicyTest {
    @Test
    void nothingAvailableShowsNothing() {
        assertTrue(StorageTabPolicy.visible(Set.of(), false).isEmpty());
    }

    @Test
    void onlyTabsWithATargetShow() {
        assertEquals(List.of(StorageTab.POUCH), StorageTabPolicy.visible(EnumSet.of(StorageTab.POUCH), false));
        assertEquals(List.of(StorageTab.BACKPACK), StorageTabPolicy.visible(EnumSet.of(StorageTab.BACKPACK), false));
    }

    @Test
    void bothShowInDeclaredOrderWhateverTheSetOrder() {
        assertEquals(List.of(StorageTab.BACKPACK, StorageTab.POUCH),
                StorageTabPolicy.visible(EnumSet.of(StorageTab.POUCH, StorageTab.BACKPACK), false));
    }

    @Test
    void modalEditorHidesEverything() {
        assertTrue(StorageTabPolicy.visible(EnumSet.allOf(StorageTab.class), true).isEmpty());
    }
}
