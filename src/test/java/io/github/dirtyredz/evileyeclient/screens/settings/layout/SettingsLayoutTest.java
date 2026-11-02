package io.github.dirtyredz.evileyeclient.screens.settings.layout;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class SettingsLayoutTest {
    @Test void referenceAndCompactRegionsStayInsideViewport(){
        var wide=SettingsLayout.of(640,360);
        assertEquals(new SettingsLayout.Rect(60,84,364,228),wide.list());
        assertEquals(new SettingsLayout.Rect(432,52,192,260),wide.description());
        for(int[] size:new int[][]{{320,240},{480,320},{640,360},{1920,1080}}){
            var l=SettingsLayout.of(size[0],size[1]);
            assertTrue(l.list().x()+l.list().width()<=size[0]-8);
            assertTrue(l.list().y()+l.list().height()<=l.footer());
            assertFalse(l.list().intersects(l.description()));
        }
    }
}

