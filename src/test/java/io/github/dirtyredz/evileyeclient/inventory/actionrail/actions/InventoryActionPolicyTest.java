package io.github.dirtyredz.evileyeclient.inventory.actionrail.actions;

import io.github.dirtyredz.evileyeclient.inventory.actionrail.actions.InventoryActionPolicy.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class InventoryActionPolicyTest {
    private static final Context READY = new Context(true, false, false, false, false, false, false, true, true, true);

    @Test void hotbarRoutesToMainAndOtherRegionsAreExcluded() {
        assertEquals(Target.MAIN, InventoryActionPolicy.sort(READY, Hover.HOTBAR));
        assertEquals(Target.MAIN, InventoryActionPolicy.sort(READY, Hover.MAIN));
        assertEquals(Target.STORAGE, InventoryActionPolicy.sort(READY, Hover.STORAGE));
        assertEquals(Target.NONE, InventoryActionPolicy.sort(READY, Hover.OTHER));
    }

    @Test void everyInputExclusionBlocksDispatch() {
        for (Context context : List.of(new Context(false, false, false, false, false, false, false, true, true, true),
                new Context(true, true, false, false, false, false, false, true, true, true),
                new Context(true, false, true, false, false, false, false, true, true, true),
                new Context(true, false, false, true, false, false, false, true, true, true),
                new Context(true, false, false, false, true, false, false, true, true, true),
                new Context(true, false, false, false, false, true, false, true, true, true),
                new Context(true, false, false, false, false, false, true, true, true, true),
                new Context(true, false, false, false, false, false, false, false, true, true))) {
            for (Hover hover : Hover.values()) assertEquals(Target.NONE, InventoryActionPolicy.sort(context, hover));
        }
    }

    @Test void playerOnlyMenuDoesNotGrantContainerMutation() {
        var context = new Context(true, false, false, false, false, false, false, true, true, false);
        assertEquals(Target.MAIN, InventoryActionPolicy.sort(context, Hover.MAIN));
        assertEquals(Target.NONE, InventoryActionPolicy.sort(context, Hover.STORAGE));
        assertEquals(Target.NONE, InventoryActionPolicy.sort(
                new Context(true, false, false, false, false, false, false, true, false, true), Hover.HOTBAR));
    }
}
