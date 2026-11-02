package io.github.dirtyredz.evileyeclient.inventory.actionrail;
import io.github.dirtyredz.evileyeclient.inventory.actionrail.ActionRailLayout.Rect;
import io.github.dirtyredz.evileyeclient.hud.effects.EffectSettings;
import io.github.dirtyredz.evileyeclient.inventory.sidebar.*;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
class ActionRailLayoutTest {
    private static final Rect PANEL = new Rect(100, 50, 176, 166), SCREEN = new Rect(0, 0, 400, 300);
    @Test void exactViewerRectangleContainsEveryButtonAndGap() {
        var p = ActionRailLayout.place(PANEL, SCREEN, 4, ActionRailSettings.DEFAULT, List.of()).orElseThrow();
        assertEquals(new Rect(278, 50, 18, 78), p.bounds());
        for (int i = 0; i < 4; i++) {
            assertEquals(new Rect(278, 50 + i * 20, 18, 18), p.buttons().get(i));
            assertTrue(p.bounds().contains(p.buttons().get(i)));
            assertFalse(PANEL.overlaps(p.buttons().get(i)));
        }
    }
    @Test void sameGeometryForEveryPanelWidthIncludingDank() {
        for (int width : new int[]{176, 200, 248, 304}) {
            var p = ActionRailLayout.place(new Rect(20, 10, width, 200), SCREEN, 2, ActionRailSettings.DEFAULT, List.of()).orElseThrow();
            assertEquals(22 + width, p.bounds().x());
            assertEquals(10, p.bounds().y());
        }
    }
    @Test void hidesWhenClippedOccupiedDisabledOrEmpty() {
        assertTrue(ActionRailLayout.place(PANEL, new Rect(0,0,295,300), 4, ActionRailSettings.DEFAULT, List.of()).isEmpty());
        assertTrue(ActionRailLayout.place(PANEL, new Rect(0,0,400,127), 4, ActionRailSettings.DEFAULT, List.of()).isEmpty());
        assertTrue(ActionRailLayout.place(PANEL, SCREEN, 4, ActionRailSettings.DEFAULT, List.of(new Rect(278,69,1,1))).isEmpty());
        assertTrue(ActionRailLayout.place(PANEL, SCREEN, 0, ActionRailSettings.DEFAULT, List.of()).isEmpty());
        assertTrue(ActionRailLayout.place(PANEL, SCREEN, 4, new ActionRailSettings(false, ActionRailSettings.Side.RIGHT,0,0), List.of()).isEmpty());
        assertTrue(ActionRailLayout.place(new Rect(Integer.MAX_VALUE,0,176,166), SCREEN, 4, ActionRailSettings.DEFAULT,List.of()).isEmpty());
    }
    @Test void leftSideAndOffsetsAreExplicitAndStillCollisionChecked() {
        var settings = new ActionRailSettings(true, ActionRailSettings.Side.LEFT, 3, 5);
        var p = ActionRailLayout.place(PANEL, SCREEN, 1, settings, List.of()).orElseThrow();
        assertEquals(new Rect(77,55,18,18),p.bounds());
        assertTrue(ActionRailLayout.place(PANEL, SCREEN, 1, settings, List.of(p.bounds())).isEmpty());
    }
    @Test void defaultEffectsAndOperatorSidebarStayClearAndReservationsHideConflicts() {
        assertFalse(EffectSettings.DEFAULT.inventory().right());
        var sidebar = SidebarLayout.place(List.of(SidebarButton.GAMEMODE,SidebarButton.DAY,SidebarButton.NIGHT,SidebarButton.RAIN),4,SidebarLayout.Corner.TOP_LEFT,400,300);
        var occupied = new java.util.ArrayList<Rect>();
        sidebar.forEach(p -> occupied.add(new Rect(p.x(),p.y(),18,18)));
        var effects = io.github.dirtyredz.evileyeclient.hud.effects.EffectGridLayout.layout(
                EffectSettings.DEFAULT.inventory().type(), 4.0,
                new io.github.dirtyredz.evileyeclient.hud.effects.EffectGridLayout.Area(100,50,97,166,false),
                5,255,1,1,1,new boolean[]{true,true,true},false);
        assertTrue(effects.fits());
        for (int i = 0; i < effects.xs().length; i++)
            occupied.add(new Rect(effects.xs()[i],effects.ys()[i],effects.width(),effects.height()));
        var rail = ActionRailLayout.place(PANEL,SCREEN,4,ActionRailSettings.DEFAULT,occupied).orElseThrow();
        occupied.forEach(r -> assertFalse(r.overlaps(rail.bounds())));
        occupied.add(rail.bounds()); // saved right-side effects or another mod's button
        assertTrue(ActionRailLayout.place(PANEL,SCREEN,4,ActionRailSettings.DEFAULT,occupied).isEmpty());
    }
}
