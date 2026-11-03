package io.github.dirtyredz.evileyeclient.inventory.actionrail;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class TransferClickTest {
    @Test void plainClickMatchesAndShiftClickMovesAll() {
        assertTrue(TransferClick.matching(false));
        assertFalse(TransferClick.matching(true));
    }
}
