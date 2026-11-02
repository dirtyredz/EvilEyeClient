package io.github.dirtyredz.evileyeclient.placement;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class PlacementSettingsTest {
    @Test void observedDefaultsAndExactExclusions() {
        var settings = PlacementSettings.DEFAULT;
        assertTrue(settings.reachAround());
        assertTrue(settings.fastPlacement());
        assertFalse(settings.bypassUseBlock());
        assertTrue(settings.excluded("minecraft:scaffolding"));
        assertFalse(settings.excluded("other:scaffolding"));
        assertFalse(settings.excluded("minecraft:stone"));
    }

    @Test void rejectsUnusedMatcherGrammarAndKeepsListImmutable() {
        for (String id : List.of("minecraft:*", "#minecraft:stairs", "!minecraft:stone", "stone", "Minecraft:Stone")) {
            assertFalse(PlacementSettings.validBlockId(id));
            assertThrows(IllegalArgumentException.class, () -> new PlacementSettings(true, true, false, List.of(id)));
        }
        assertTrue(PlacementSettings.validBlockId("mod:block/path"));
        assertThrows(UnsupportedOperationException.class, () -> PlacementSettings.DEFAULT.normalPlacementBlocks().clear());
    }
}
