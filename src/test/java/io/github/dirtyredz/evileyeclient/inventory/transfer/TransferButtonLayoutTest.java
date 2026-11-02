package io.github.dirtyredz.evileyeclient.inventory.transfer;

import io.github.dirtyredz.evileyeclient.inventory.transfer.TransferButtonLayout.Rect;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TransferButtonLayoutTest {
    private static final Rect SCREEN = new Rect(0, 0, 800, 600);

    @Test void ordinaryPlacementAndViewerExclusionsUseActualRectangles() {
        var buttons = TransferButtonLayout.place(new Rect(100, 50, 176, 166), SCREEN, "vanilla", List.of()).orElseThrow();
        assertEquals(new Rect(259, 55, 10, 10), buttons.toPlayer());
        assertEquals(new Rect(259, 121, 10, 10), buttons.toStorage());
        assertEquals(List.of(buttons.toPlayer(), buttons.toStorage()), buttons.exclusions());
    }

    @Test void correctedDankClassGetsLeftwardOffsetsAfterResize() {
        for (int width : List.of(176, 230, 350)) {
            var buttons = TransferButtonLayout.place(new Rect(100, 50, width, 200), SCREEN,
                    TransferButtonLayout.DANK_SCREEN, List.of()).orElseThrow();
            assertEquals(100 + width - 89, buttons.toPlayer().x());
            assertEquals(100 + width - 37, buttons.toStorage().x());
        }
        assertEquals(259, TransferButtonLayout.place(new Rect(100, 50, 176, 166), SCREEN,
                "tfar.dankstorage.client.screens.CDankStorageScreen", List.of()).orElseThrow().toPlayer().x());
    }

    @Test void hidesControlsThatOverlapActionableUiEachOtherOrScreenBounds() {
        var gui = new Rect(100, 50, 176, 166);
        assertTrue(TransferButtonLayout.place(gui, SCREEN, "vanilla", List.of(new Rect(260, 55, 16, 16))).isEmpty());
        assertTrue(TransferButtonLayout.place(new Rect(100, 50, 176, 100), SCREEN, "vanilla", List.of()).isEmpty());
        assertTrue(TransferButtonLayout.place(gui, new Rect(0, 0, 260, 600), "vanilla", List.of()).isEmpty());
        assertTrue(TransferButtonLayout.place(new Rect(Integer.MAX_VALUE, 0, 176, 166), SCREEN, "vanilla", List.of()).isEmpty());
        assertFalse(new Rect(0, 0, 10, 10).overlaps(new Rect(10, 0, 10, 10)));
    }
}
