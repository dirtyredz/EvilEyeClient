package io.github.dirtyredz.evileyeclient.hud.fps;
import io.github.dirtyredz.evileyeclient.hud.ScreenCorner;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class FpsMathTest {
    @Test void formattingAndBoundedWindow(){
        var h=new FpsMath();var s=new FpsSettings(true,ScreenCorner.TOP_LEFT,4,4,true,true);
        assertEquals("0 FPS | min 0 | avg 0",h.format(-1,s));
        h.add(30);h.add(61);assertEquals("61 FPS | min 30 | avg 46",h.format(61,s));
        assertEquals("61 FPS",h.format(61,FpsSettings.DEFAULT));
        for(int i=0;i<60;i++)h.add(120);
        assertEquals(120,h.minimum());assertEquals(120,h.average());h.clear();assertEquals(0,h.average());
    }
    @Test void settingsVisibilityAndCorners(){
        assertFalse(FpsSettings.DEFAULT.enabled());
        for(var corner:ScreenCorner.values()){
            var s=new FpsSettings(true,corner,4,6,false,false);
            assertTrue(s.visible(false,false,true));assertFalse(s.visible(true,false,true));
            assertFalse(s.visible(false,true,true));assertFalse(s.visible(false,false,false));
            int[] at=FpsMath.position(s,320,240,40,9);
            assertEquals(corner.name().endsWith("RIGHT")?276:4,at[0]);
            assertEquals(corner.name().startsWith("BOTTOM")?225:6,at[1]);
        }
        var bounded=new FpsSettings(true,null,-5,999,false,false);
        assertEquals(0,bounded.offsetX());assertEquals(512,bounded.offsetY());
        assertArrayEquals(new int[]{0,0},FpsMath.position(bounded,10,5,40,9));
    }
}
