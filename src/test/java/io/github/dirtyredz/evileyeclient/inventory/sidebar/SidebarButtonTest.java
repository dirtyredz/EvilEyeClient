package io.github.dirtyredz.evileyeclient.inventory.sidebar;

import io.github.dirtyredz.evileyeclient.hud.ScreenCorner;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Commands per state, the config id round trip and the pack defaults. */
class SidebarButtonTest {
    private static final SidebarButton.World SURVIVAL_DRY = new SidebarButton.World(false, false);
    private static final SidebarButton.World CREATIVE_RAIN = new SidebarButton.World(true, true);

    @Test
    void togglesFollowTheCurrentState() {
        assertEquals("gamemode creative", SidebarButton.GAMEMODE.command(SURVIVAL_DRY));
        assertEquals("gamemode survival", SidebarButton.GAMEMODE.command(CREATIVE_RAIN));
        assertEquals("weather rain", SidebarButton.RAIN.command(SURVIVAL_DRY));
        assertEquals("weather clear", SidebarButton.RAIN.command(CREATIVE_RAIN));
        assertEquals("time set day", SidebarButton.DAY.command(CREATIVE_RAIN));
        assertEquals("time set night", SidebarButton.NIGHT.command(SURVIVAL_DRY));
        assertEquals("trashcan", SidebarButton.TRASH_CAN.command(SURVIVAL_DRY));
    }

    @Test
    void everyCommandStartsWithTheLiteralThatGatesIt() {
        for (SidebarButton button : SidebarButton.values()) {
            for (SidebarButton.World world : List.of(SURVIVAL_DRY, CREATIVE_RAIN)) {
                assertEquals(button.rootCommand(), button.command(world).split(" ")[0], button.id());
            }
        }
    }

    @Test
    void parseKeepsOrderAndSkipsUnknownAndRepeatedIds() {
        assertEquals(List.of(SidebarButton.TRASH_CAN, SidebarButton.DAY),
                SidebarButton.parse(List.of(" Trash_Can", "config", "day", "trash_can")));
        assertEquals(SidebarSettings.DEFAULT.buttons(), SidebarButton.parse(SidebarButton.ids(SidebarSettings.DEFAULT.buttons())));
    }

    @Test
    void defaultsMatchThePacksFtbLayout() {
        // ftblibrary-client.snbt: gamemode (0,0), day (1,0), night (2,0), rain (3,0), trash can (0,1), top_left.
        assertEquals(List.of("gamemode", "day", "night", "rain"), SidebarButton.ids(SidebarSettings.DEFAULT.buttons()));
        assertEquals(4, SidebarSettings.DEFAULT.columns());
        assertEquals(ScreenCorner.TOP_LEFT, SidebarSettings.DEFAULT.corner());
    }

    @Test
    void everyButtonHasExactlyOneIconSourceAndTheTrashCanDrawsItsOwnTexture() {
        for (SidebarButton button : SidebarButton.values()) {
            assertEquals(1, (button.icon() != null ? 1 : 0) + (button.texture() != null ? 1 : 0), button.id());
        }
        assertEquals("evileye_client:textures/gui/sidebar/trash_can.png", SidebarButton.TRASH_CAN.texture());
        java.io.File file = new java.io.File("src/main/resources/assets/evileye_client/textures/gui/sidebar/trash_can.png");
        org.junit.jupiter.api.Assertions.assertTrue(file.isFile(), "trash can texture must ship: " + file);
    }
}
