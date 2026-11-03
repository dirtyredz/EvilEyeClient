package io.github.dirtyredz.evileyeclient.screens.settings.layout;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class SettingsLayoutTest {
    @Test void referenceAndCompactRegionsStayInsideViewport(){
        var wide=SettingsLayout.of(640,360);
        assertEquals(new SettingsLayout.Rect(164,70,300,246),wide.list());
        assertEquals(new SettingsLayout.Rect(472,40,160,276),wide.description());
        assertTrue(SettingsLayout.of(320,240).list().height()>=8+24+44,"Compact viewport must fit a group and control row");
        for(int[] size:new int[][]{{320,240},{480,320},{640,360},{1920,1080}}){
            var l=SettingsLayout.of(size[0],size[1]);
            assertTrue(l.list().x()+l.list().width()<=size[0]-8);
            assertTrue(l.list().y()+l.list().height()<=l.footer());
            assertFalse(l.list().intersects(l.description()));
            var row=l.row(116,false);
            assertFalse(row.label().intersects(row.control()));
            assertFalse(row.control().intersects(row.reset()));
            assertTrue(row.reset().x()+row.reset().width()<=l.list().x()+l.list().width());
            assertTrue(row.control().width()>0);
            assertFalse(l.rail().intersects(l.list()));
            assertTrue(l.tabCapacity()>=1);
        }
    }
    @Test void sidebarHitboxesRespectProviderAndSectionSizes(){
        var entries=java.util.List.of(new SidebarLayout.Entry("client",""),new SidebarLayout.Entry("client","fps"),new SidebarLayout.Entry("tweaks",""));
        var visible=SidebarLayout.visible(entries,SettingsLayout.of(640,360).rail(),0);
        assertEquals(3,visible.size());assertEquals(36,visible.getFirst().bounds().height());
        assertEquals(20,visible.get(1).bounds().height());
        assertFalse(visible.getFirst().bounds().intersects(visible.get(1).bounds()));
        assertEquals("fps",SidebarLayout.visible(entries,SettingsLayout.of(640,360).rail(),1).getFirst().entry().section());
    }
}
