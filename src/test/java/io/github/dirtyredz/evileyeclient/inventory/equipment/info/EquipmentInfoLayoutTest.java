package io.github.dirtyredz.evileyeclient.inventory.equipment.info;

import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentTab;
import org.junit.jupiter.api.Test;
import java.util.HashSet;
import static org.junit.jupiter.api.Assertions.*;

class EquipmentInfoLayoutTest {
    @Test void rowsUseFormerInventoryAreaWithoutTouchingFooterOrOtherColumn(){
        for(int height:new int[]{236,272,344}){
            var layout=new EquipmentInfoLayout(340,height);
            for(boolean effects:new boolean[]{false,true}){
                for(int i=0;i<layout.capacity(effects);i++){
                    var row=layout.row(i,effects);
                    assertTrue(row.x()>=8);assertTrue(row.right()<=332);
                    assertTrue(row.bottom()<=height-30);
                    assertEquals(i,layout.hit(row.x(),row.y(),effects));
                    assertEquals(i,layout.hit(row.right()-1,row.bottom()-1,effects));
                    assertEquals(-1,layout.hit(row.right(),row.y(),effects));
                    assertEquals(-1,layout.hit(row.x(),EquipmentInfoLayout.CONTENT_TOP-1,effects));
                    assertFalse(row.intersects(layout.row(0,!effects)));
                }
                assertTrue(layout.row(layout.capacity(effects)-1,effects).bottom()>height-82);
                assertEquals(-1,layout.hit(layout.row(0,effects).x(),height-24,effects));
            }
        }
    }

    @Test void everyEffectIsReachableExactlyOnceEvenWithLargeLists(){
        var layout=new EquipmentInfoLayout(340,236);
        for(int count:new int[]{0,1,6,7,100,1000}){
            var seen=new HashSet<Integer>();
            for(int page=0;page<layout.pages(count,true);page++){
                int first=layout.first(page,count,true);
                for(int i=first;i<Math.min(count,first+layout.capacity(true));i++)assertTrue(seen.add(i));
            }
            assertEquals(count,seen.size());
        }
    }

    @Test void shrinkingListsAndShorterColumnClampToTheirLastPage(){
        var layout=new EquipmentInfoLayout(340,236);
        assertEquals(1,layout.pages(0,0));
        assertEquals(0,layout.first(99,0,true));
        assertEquals(0,layout.first(99,1,true));
        assertEquals(6,layout.first(99,7,true));
        assertEquals(0,layout.first(-1,100,true));
        assertEquals(3,layout.pages(25,7));
        assertEquals(6,layout.first(2,7,true));
        assertEquals(24,layout.first(2,25,false));
    }

    @Test void selectedTabJoinsFrameAndOtherTabsSitLower(){
        for(var selected:EquipmentTab.values()){
            for(var tab:EquipmentTab.values()){
                var r=tab.bounds(340,tab==selected);
                assertEquals(tab==selected?0:4,r.y());
                assertEquals(EquipmentTab.FRAME_TOP+1,r.bottom());
                assertTrue(r.contains(r.x(),r.y()));
                assertFalse(r.contains(r.x(),r.bottom()));
                assertTrue(r.right()<340);
                for(var other:EquipmentTab.values())if(other!=tab)
                    assertFalse(r.intersects(other.bounds(340,other==selected)));
            }
        }
    }
}
