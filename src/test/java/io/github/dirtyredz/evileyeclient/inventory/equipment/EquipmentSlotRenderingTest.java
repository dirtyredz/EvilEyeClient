package io.github.dirtyredz.evileyeclient.inventory.equipment;

import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentLayout;
import io.github.dirtyredz.evileyeclient.inventory.equipment.paint.EquipmentPainter;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/** Headless regression guard; active resource-pack appearance is verified in game. */
class EquipmentSlotRenderingTest {
    private static final Path SOURCES = Path.of(
            "src/main/java/io/github/dirtyredz/evileyeclient/inventory/equipment");

    @Test void groupPainterSamplesThemedInventoryTextureWithoutProceduralFills() throws Exception {
        String painter = Files.readString(Path.of(
                "src/main/java/io/github/dirtyredz/evileyeclient/inventory/equipment/slotgrid/SlotGroupPainter.java"));
        String art = Files.readString(Path.of(
                "src/main/java/io/github/dirtyredz/evileyeclient/inventory/equipment/slotgrid/SlotGroupArt.java"));
        assertFalse(painter.contains("g.fill("), "Slot grids must not paint fixed-color bevels");
        assertTrue(painter.contains("textures/gui/container/inventory.png"));
        assertTrue(art.contains("LIGHT_CELL = {25, 101}"));
        assertTrue(art.contains("DARK_CELL = {7, 101}"));
        assertTrue(painter.contains("TEX = 256"));
    }

    @Test void fixedAndCurioSlotsBothUseTheSharedGroupPainter() throws Exception {
        String screen = Files.readString(SOURCES.resolve("EquipmentScreen.java"));
        assertEquals(2, screen.split("SlotGroupPainter[.]cells[(]", -1).length - 1);
        assertEquals(1, screen.split("SlotGroupPainter[.]outline[(]", -1).length - 1);
        assertEquals(1, screen.split("SlotGroupPainter[.]arrow[(]", -1).length - 1);
        assertTrue(screen.contains("EquipmentPainter.placeholder("));
        assertTrue(screen.contains("EquipmentPainter.inactive("));
        assertEquals(18, EquipmentLayout.SLOT);
    }
}
