package io.github.dirtyredz.evileyeclient.inventory.actionrail;
import io.github.dirtyredz.evileyeclient.hud.ScreenCorner;
import io.github.dirtyredz.evileyeclient.inventory.actionrail.ActionRailLayout.Rect;
import io.github.dirtyredz.evileyeclient.hud.effects.EffectSettings;
import io.github.dirtyredz.evileyeclient.inventory.sidebar.*;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
class ActionRailLayoutTest {
    private static final Rect PANEL = new Rect(100, 50, 176, 166), SCREEN = new Rect(0, 0, 400, 300);
    @Test void exactViewerRectangleContainsEveryButtonAndGap() {
        var p = ActionRailLayout.place(PANEL, SCREEN, 4, ActionRailSettings.DEFAULT, List.of(), List.of()).orElseThrow();
        assertEquals(new Rect(278, 50, 18, 78), p.bounds());
        for (int i = 0; i < 4; i++) {
            assertEquals(new Rect(278, 50 + i * 20, 18, 18), p.buttons().get(i));
            assertTrue(p.bounds().contains(p.buttons().get(i)));
            assertFalse(PANEL.overlaps(p.buttons().get(i)));
        }
    }
    @Test void sameGeometryForEveryPanelWidthIncludingDank() {
        for (int width : new int[]{176, 200, 248, 304}) {
            var p = ActionRailLayout.place(new Rect(20, 10, width, 200), SCREEN, 2, ActionRailSettings.DEFAULT, List.of(), List.of()).orElseThrow();
            assertEquals(22 + width, p.bounds().x());
            assertEquals(10, p.bounds().y());
        }
    }
    @Test void ironChestsRailFitsBesideEveryPlainStorageTier() {
        // Iron Chests 16.0.7: copper, iron, gold, diamond/crystal/obsidian.
        // Negotiation belongs to Tweaks; this guards the Client geometry once authorized.
        for (int[] tier : new int[][]{{45,9,184,204}, {54,9,184,222},
                {81,9,184,276}, {108,12,238,276}}) {
            var panel = new Rect(80, 10, tier[2], tier[3]);
            var occupied = new java.util.ArrayList<Rect>();
            for (int i = 0; i < tier[0]; i++)
                occupied.add(new Rect(panel.x() + 11 + i % tier[1] * 18,
                        panel.y() + 17 + i / tier[1] * 18, 18, 18));
            var rail = ActionRailLayout.place(panel, SCREEN, 4,
                    ActionRailSettings.DEFAULT, occupied, List.of()).orElseThrow();
            assertEquals(panel.x() + panel.width() + 2, rail.bounds().x());
            assertEquals(4, rail.buttons().size());
            occupied.forEach(slot -> assertFalse(slot.overlaps(rail.bounds())));
            assertTrue(SCREEN.contains(rail.bounds()));
        }
    }
    @Test void hidesWhenClippedOccupiedDisabledOrEmpty() {
        assertTrue(ActionRailLayout.place(PANEL, new Rect(0,0,295,300), 4, ActionRailSettings.DEFAULT, List.of(), List.of()).isEmpty());
        assertTrue(ActionRailLayout.place(PANEL, new Rect(0,0,400,127), 4, ActionRailSettings.DEFAULT, List.of(), List.of()).isEmpty());
        assertTrue(ActionRailLayout.place(PANEL, SCREEN, 4, ActionRailSettings.DEFAULT, List.of(new Rect(278,69,1,1)), List.of()).isEmpty());
        assertTrue(ActionRailLayout.place(PANEL, SCREEN, 0, ActionRailSettings.DEFAULT, List.of(), List.of()).isEmpty());
        assertTrue(ActionRailLayout.place(PANEL, SCREEN, 4, new ActionRailSettings(false, ActionRailSettings.Side.RIGHT,0,0), List.of(), List.of()).isEmpty());
        assertTrue(ActionRailLayout.place(new Rect(Integer.MAX_VALUE,0,176,166), SCREEN, 4, ActionRailSettings.DEFAULT,List.of(),List.of()).isEmpty());
    }
    @Test void attachedTabsPushTheColumnBelowThemInsteadOfHidingIt() {
        // Sophisticated Backpacks: the settings tab hangs off the panel's right edge at the top.
        var tab = new Rect(276, 50, 24, 30);
        var p = ActionRailLayout.place(PANEL, SCREEN, 1, ActionRailSettings.DEFAULT, List.of(), List.of(tab)).orElseThrow();
        assertEquals(new Rect(278, 82, 18, 18), p.bounds());
        assertFalse(tab.overlaps(p.bounds()));
        // Stacked tabs are all cleared; tabs elsewhere (or none) change nothing.
        var tabs = List.of(tab, new Rect(276, 82, 24, 30), new Rect(276, 250, 24, 30));
        assertEquals(114, ActionRailLayout.place(PANEL, SCREEN, 2, ActionRailSettings.DEFAULT, List.of(), tabs).orElseThrow().bounds().y());
        assertEquals(50, ActionRailLayout.place(PANEL, SCREEN, 1, ActionRailSettings.DEFAULT, List.of(), List.of(new Rect(10, 50, 24, 30))).orElseThrow().bounds().y());
        assertEquals(50, ActionRailLayout.place(PANEL, SCREEN, 1, ActionRailSettings.DEFAULT, List.of(), List.of()).orElseThrow().bounds().y());
    }
    @Test void aTabColumnTooTallToClearStillHidesTheRail() {
        var wall = new Rect(276, 0, 24, 300);
        assertTrue(ActionRailLayout.place(PANEL, SCREEN, 1, ActionRailSettings.DEFAULT, List.of(), List.of(wall)).isEmpty());
    }
    @Test void leftSideAndOffsetsAreExplicitAndStillCollisionChecked() {
        var settings = new ActionRailSettings(true, ActionRailSettings.Side.LEFT, 3, 5);
        var p = ActionRailLayout.place(PANEL, SCREEN, 1, settings, List.of(), List.of()).orElseThrow();
        assertEquals(new Rect(77,55,18,18),p.bounds());
        assertTrue(ActionRailLayout.place(PANEL, SCREEN, 1, settings, List.of(p.bounds()), List.of()).isEmpty());
    }
    @Test void defaultEffectsAndOperatorSidebarStayClearAndReservationsHideConflicts() {
        assertFalse(EffectSettings.DEFAULT.inventory().right());
        var sidebar = SidebarLayout.place(List.of(SidebarButton.GAMEMODE,SidebarButton.DAY,SidebarButton.NIGHT,SidebarButton.RAIN),4,ScreenCorner.TOP_LEFT,400,300);
        var occupied = new java.util.ArrayList<Rect>();
        sidebar.forEach(p -> occupied.add(new Rect(p.x(),p.y(),18,18)));
        var effects = io.github.dirtyredz.evileyeclient.hud.effects.EffectGridLayout.layout(
                EffectSettings.DEFAULT.inventory().type(), 4.0,
                new io.github.dirtyredz.evileyeclient.hud.effects.EffectGridLayout.Area(100,50,97,166,false),
                5,255,1,1,1,new boolean[]{true,true,true},false);
        assertTrue(effects.fits());
        for (int i = 0; i < effects.xs().length; i++)
            occupied.add(new Rect(effects.xs()[i],effects.ys()[i],effects.width(),effects.height()));
        var rail = ActionRailLayout.place(PANEL,SCREEN,4,ActionRailSettings.DEFAULT,occupied,List.of()).orElseThrow();
        occupied.forEach(r -> assertFalse(r.overlaps(rail.bounds())));
        occupied.add(rail.bounds()); // saved right-side effects or another mod's button
        assertTrue(ActionRailLayout.place(PANEL,SCREEN,4,ActionRailSettings.DEFAULT,occupied,List.of()).isEmpty());
    }
    @Test void insidePlacementUsesThePanelColumnFromItsTop() {
        var area = new Rect(414, 154, 18, 150);
        var p = ActionRailLayout.placeInside(area, 3, ActionRailSettings.DEFAULT, List.of()).orElseThrow();
        assertEquals(new Rect(414, 154, 18, 58), p.bounds());
        for (int i = 0; i < 3; i++) assertEquals(new Rect(414, 154 + i * 20, 18, 18), p.buttons().get(i));
        var offset = new ActionRailSettings(true, ActionRailSettings.Side.LEFT, 30, 40);
        assertEquals(p.bounds(), ActionRailLayout.placeInside(area, 3, offset, List.of()).orElseThrow().bounds(), "settings offsets do not move it");
    }
    @Test void insidePlacementHidesWhenItDoesNotFitOrIsOccupied() {
        assertTrue(ActionRailLayout.placeInside(new Rect(0, 0, 18, 30), 2, ActionRailSettings.DEFAULT, List.of()).isEmpty());
        assertTrue(ActionRailLayout.placeInside(new Rect(0, 0, 16, 100), 1, ActionRailSettings.DEFAULT, List.of()).isEmpty());
        assertTrue(ActionRailLayout.placeInside(new Rect(0, 0, 18, 100), 2, ActionRailSettings.DEFAULT, List.of(new Rect(0, 25, 18, 18))).isEmpty());
        assertTrue(ActionRailLayout.placeInside(new Rect(0, 0, 18, 100), 2, new ActionRailSettings(false, ActionRailSettings.Side.RIGHT, 0, 0), List.of()).isEmpty());
    }
}
