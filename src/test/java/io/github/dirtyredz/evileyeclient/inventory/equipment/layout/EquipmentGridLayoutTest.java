package io.github.dirtyredz.evileyeclient.inventory.equipment.layout;
import io.github.dirtyredz.evileyeclient.inventory.equipment.info.EquipmentInfoFormat;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class EquipmentGridLayoutTest {
    @Test void allSlotCountsGrowWithinScaleThreeBeforePaging(){
        for(int n=0;n<=1000;n++){
            var g=EquipmentGridLayout.of(640,360,n);
            assertTrue(g.width()<=632);assertTrue(g.height()<=352);
            assertTrue(g.place(640,360,List.of()).isPresent());
            if(n<=270)assertEquals(1,g.pages(n),"count "+n);
            var seen=new HashSet<EquipmentLayout.Rect>();
            for(int i=0;i<Math.min(n,g.capacity());i++){
                var r=g.cell(i);assertTrue(seen.add(r));
                assertTrue(r.right()<=g.width()-8);assertTrue(r.bottom()<=g.height()-100);
                for(int j=0;j<50;j++){
                    var fixed=g.fixed(j,EquipmentTab.EQUIPMENT);
                    if(fixed!=null)assertFalse(r.intersects(fixed));
                }
            }
        }
    }
    @Test void tabsHaveDistinctClickableBoundsAndSeparateArmor(){
        var g=EquipmentGridLayout.of(640,360,40);
        for(var tab:EquipmentTab.values()){
            var r=tab.bounds(g.width());assertTrue(r.contains(r.x(),r.y()));assertFalse(r.contains(r.right(),r.y()));
            for(var other:EquipmentTab.values())if(tab!=other)assertFalse(r.intersects(other.bounds(g.width())));
        }
        assertNotNull(g.fixed(5,EquipmentTab.EQUIPMENT));assertNull(g.fixed(46,EquipmentTab.EQUIPMENT));
        assertNull(g.fixed(5,EquipmentTab.COSMETICS));assertNotNull(g.fixed(46,EquipmentTab.COSMETICS));
        assertNull(g.fixed(5,EquipmentTab.INFO));assertNull(g.fixed(46,EquipmentTab.INFO));
        assertTrue(g.place(640,360,List.of(new EquipmentLayout.Rect(0,0,640,360))).isEmpty());
        assertTrue(EquipmentGridLayout.of(320,240,0).place(320,240,List.of()).isEmpty());
        assertTrue(g.place(640,360,List.of(new EquipmentLayout.Rect(0,0,26,360))).isPresent());
    }
    @Test void valuesAndEffectDurationsRemainReadable(){
        assertEquals("20",EquipmentInfoFormat.attribute(20));assertEquals("0.1",EquipmentInfoFormat.attribute(.1));
        assertEquals("-1.125",EquipmentInfoFormat.attribute(-1.125));
        assertEquals("∞",EquipmentInfoFormat.duration(-1));assertEquals("00:01",EquipmentInfoFormat.duration(1));
        assertEquals("60:00",EquipmentInfoFormat.duration(72000));
        assertEquals("00:00",EquipmentInfoFormat.duration(0));
        assertEquals("01:00",EquipmentInfoFormat.duration(1200));
        assertEquals("1789569:43",EquipmentInfoFormat.duration(Integer.MAX_VALUE));
        assertEquals("Spell 3 · 01:00",EquipmentInfoFormat.effect("Spell",2,1200));
    }
    @Test void informationTabHidesEveryMenuSlot(){
        var g=EquipmentGridLayout.of(640,360,40);
        for(int i=0;i<100;i++)assertNull(g.fixed(i,EquipmentTab.INFO),"slot "+i);
    }
}
