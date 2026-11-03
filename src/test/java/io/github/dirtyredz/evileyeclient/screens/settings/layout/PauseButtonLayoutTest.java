package io.github.dirtyredz.evileyeclient.screens.settings.layout;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
class PauseButtonLayoutTest {
    @Test void identifiedCreateAnchorWinsOverOtherButtonsInItsColumn(){
        var create=new SettingsLayout.Rect(194,140,20,20);
        var occupied=List.of(new SettingsLayout.Rect(194,188,20,20),create);
        assertEquals(new SettingsLayout.Rect(194,164,20,20),PauseButtonLayout.place(640,360,occupied,create).orElseThrow());
        var shifted=new SettingsLayout.Rect(160,120,20,20);
        assertEquals(new SettingsLayout.Rect(160,144,20,20),PauseButtonLayout.place(640,360,List.of(shifted),shifted).orElseThrow());
    }
    @Test void stableFeedbackPreviewUsesLeftCompactColumn() {
        var r = new java.util.ArrayList<SettingsLayout.Rect>();
        r.add(new SettingsLayout.Rect(218,92,204,20));
        for(int y : new int[]{116,140,164}) {
            r.add(new SettingsLayout.Rect(218,y,98,20));
            r.add(new SettingsLayout.Rect(324,y,98,20));
        }
        r.addAll(List.of(new SettingsLayout.Rect(218,188,204,20),new SettingsLayout.Rect(218,212,204,20),
            new SettingsLayout.Rect(0,40,640,9),new SettingsLayout.Rect(426,212,98,20),
            new SettingsLayout.Rect(403,124,0,0),new SettingsLayout.Rect(426,188,20,20),
            new SettingsLayout.Rect(426,164,20,20),new SettingsLayout.Rect(194,140,20,20)));
        assertEquals(new SettingsLayout.Rect(194,164,20,20),PauseButtonLayout.place(640,360,r).orElseThrow());
        assertFalse(PauseButtonLayout.safe(new SettingsLayout.Rect(428,92,76,20),640,360,r));
        r.add(new SettingsLayout.Rect(194,164,20,20));
        assertEquals(new SettingsLayout.Rect(194,188,20,20),PauseButtonLayout.place(640,360,r).orElseThrow());
    }
    @Test void fallbackFindsInteriorGapMissedByEdgeAndNeighborCandidates(){
        var occupied=List.of(new SettingsLayout.Rect(0,0,320,80),new SettingsLayout.Rect(0,100,320,140),
            new SettingsLayout.Rect(0,80,101,20),new SettingsLayout.Rect(121,80,199,20));
        assertEquals(new SettingsLayout.Rect(101,80,20,20),PauseButtonLayout.place(320,240,occupied).orElseThrow());
    }
    @Test void laterFreedSpaceCanRevealAnInitiallyInertEntry(){
        assertTrue(PauseButtonLayout.place(320,240,List.of(new SettingsLayout.Rect(0,0,320,240))).isEmpty());
        assertTrue(PauseButtonLayout.place(320,240,List.of(new SettingsLayout.Rect(60,50,200,160))).isPresent());
    }
    @Test void diagnosticsDistinguishBoundsAndCollisions(){
        assertEquals("outside GUI margin",PauseButtonLayout.rejection(new SettingsLayout.Rect(0,0,20,20),320,240,List.of()));
        assertTrue(PauseButtonLayout.rejection(new SettingsLayout.Rect(8,8,20,20),320,240,List.of(new SettingsLayout.Rect(8,8,20,20))).startsWith("intersects"));
    }
    @Test void usesActualBoundsAndFailsClosed(){
        var buttons=List.of(new SettingsLayout.Rect(60,40,200,160));
        var result=PauseButtonLayout.place(320,240,buttons).orElseThrow();
        assertTrue(PauseButtonLayout.safe(result,320,240,buttons));
        assertTrue(PauseButtonLayout.place(320,240,List.of(new SettingsLayout.Rect(0,0,320,240))).isEmpty());
        var compact=PauseButtonLayout.place(40,40,List.of()).orElseThrow();
        assertEquals(20,compact.width());
    }
}

