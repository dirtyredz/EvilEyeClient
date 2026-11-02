package io.github.dirtyredz.evileyeclient.screens.settings.layout;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class SettingsLayoutTest {
    @Test void referenceAndCompactRegionsStayInsideViewport(){
        var wide=SettingsLayout.of(640,360);
        assertEquals(new SettingsLayout.Rect(60,84,364,228),wide.list());
        assertEquals(new SettingsLayout.Rect(432,52,192,260),wide.description());
        assertTrue(SettingsLayout.of(320,240).list().height()>=8+24+48+26,"Compact viewport must fit a group, control row and navigation");
        for(int[] size:new int[][]{{320,240},{480,320},{640,360},{1920,1080}}){
            var l=SettingsLayout.of(size[0],size[1]);
            assertTrue(l.list().x()+l.list().width()<=size[0]-8);
            assertTrue(l.list().y()+l.list().height()<=l.footer());
            assertFalse(l.list().intersects(l.description()));
            var row=l.row(116,false);
            assertFalse(row.label().intersects(row.control()));
            assertFalse(row.control().intersects(row.reset()));
            assertTrue(row.reset().x()+row.reset().width()<=l.list().x()+l.list().width());
            assertTrue(l.tabCapacity()>=1);
        }
    }
}
