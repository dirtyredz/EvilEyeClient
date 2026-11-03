package io.github.dirtyredz.evileyeclient.inventory.equipment;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/** Headless regression guard; active resource-pack appearance is verified in game. */
class EquipmentSlotRenderingTest {
    private static final Path SOURCES = Path.of(
            "src/main/java/io/github/dirtyredz/evileyeclient/inventory/equipment");

    @Test void sharedSlotPainterUsesThemedInventoryCellWithoutProceduralBevels() throws Exception {
        String painter = Files.readString(SOURCES.resolve("EquipmentPainter.java"));
        String slot = painter.substring(painter.indexOf("static void slot("),
                painter.indexOf("static void placeholder("));
        assertFalse(slot.contains("g.fill("), "Slot backgrounds must not paint fixed-color bevels");
        assertTrue(painter.contains("textures/gui/container/inventory.png"));
        assertTrue(slot.contains("g.blit(INVENTORY_TEXTURE, x, y, 25, 101,"));
        assertTrue(slot.contains("EquipmentLayout.SLOT, EquipmentLayout.SLOT, 256, 256)"));
        assertTrue(slot.contains("left + r.x()"));
        assertTrue(slot.contains("top + r.y()"));
    }

    @Test void fixedAndCurioSlotsBothUseTheSharedPainter() throws Exception {
        String screen = Files.readString(SOURCES.resolve("EquipmentScreen.java"));
        assertEquals(2, screen.split("EquipmentPainter\\.slot\\(", -1).length - 1);
        assertTrue(screen.contains("EquipmentPainter.placeholder("));
        assertTrue(screen.contains("EquipmentPainter.inactive("));
        assertEquals(18, EquipmentLayout.SLOT);
    }
}
