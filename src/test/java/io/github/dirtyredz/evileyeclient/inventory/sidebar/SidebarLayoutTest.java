package io.github.dirtyredz.evileyeclient.inventory.sidebar;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Grid placement from each corner; hidden buttons close up. */
class SidebarLayoutTest {
    private static final int STEP = SidebarLayout.SIZE + SidebarLayout.GAP;

    @Test
    void topLeftFillsRowsThenWraps() {
        List<SidebarLayout.Placed> placed = SidebarLayout.place(SidebarSettings.DEFAULT.buttons(), 4, SidebarLayout.Corner.TOP_LEFT, 400, 300);
        assertEquals(new SidebarLayout.Placed(SidebarButton.GAMEMODE, 2, 2), placed.get(0));
        assertEquals(new SidebarLayout.Placed(SidebarButton.RAIN, 2 + 3 * STEP, 2), placed.get(3));
        assertEquals(new SidebarLayout.Placed(SidebarButton.TRASH_CAN, 2, 2 + STEP), placed.get(4));
    }

    @Test
    void aPlayerWhoSeesOnlyTheTrashCanGetsItInTheCorner() {
        List<SidebarLayout.Placed> placed = SidebarLayout.place(List.of(SidebarButton.TRASH_CAN), 4, SidebarLayout.Corner.TOP_LEFT, 400, 300);
        assertEquals(List.of(new SidebarLayout.Placed(SidebarButton.TRASH_CAN, 2, 2)), placed);
    }

    @Test
    void bottomRightMirrorsBothAxesAndStaysOnScreen() {
        List<SidebarLayout.Placed> placed = SidebarLayout.place(SidebarSettings.DEFAULT.buttons(), 2, SidebarLayout.Corner.BOTTOM_RIGHT, 400, 300);
        assertEquals(new SidebarLayout.Placed(SidebarButton.GAMEMODE, 400 - 2 - SidebarLayout.SIZE, 300 - 2 - SidebarLayout.SIZE), placed.get(0));
        assertEquals(new SidebarLayout.Placed(SidebarButton.DAY, 400 - 2 - STEP - SidebarLayout.SIZE, 300 - 2 - SidebarLayout.SIZE), placed.get(1));
        for (SidebarLayout.Placed p : placed) {
            assertTrue(p.x() >= 0 && p.x() + SidebarLayout.SIZE <= 400 && p.y() >= 0 && p.y() + SidebarLayout.SIZE <= 300, p.toString());
        }
    }

    @Test
    void columnsBelowOneAreTreatedAsOne() {
        List<SidebarLayout.Placed> placed = SidebarLayout.place(List.of(SidebarButton.DAY, SidebarButton.NIGHT), 0, SidebarLayout.Corner.TOP_LEFT, 100, 100);
        assertEquals(2, placed.get(0).x());
        assertEquals(2, placed.get(1).x());
        assertEquals(2 + STEP, placed.get(1).y());
    }
}
