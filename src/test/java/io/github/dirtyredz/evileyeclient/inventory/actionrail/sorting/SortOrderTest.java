package io.github.dirtyredz.evileyeclient.inventory.actionrail.sorting;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
class SortOrderTest {
    private static SortOrder.Facts f(String name,int rank,int damage,String display) {
        return new SortOrder.Facts(false,name,rank,List.of(),damage,display,List.of(),Map.of());
    }
    @Test void localeAndNamedItemsPrecedeCreativeRankAndDamage() {
        var en=new SortOrder(Locale.ENGLISH,(a,b)->0);
        assertTrue(en.compare(f("Named",100,5,"Z"),f("",-1,0,"A"))<0);
        assertTrue(en.compare(f("",-1,5,"Z"),f("",0,0,"A"))<0);
        assertTrue(en.compare(f("",0,1,"Z"),f("",0,2,"A"))<0);
        assertEquals(0,en.compare(f("\u00c9",0,0,"A"),f("e",0,0,"a")));
        var sv=new SortOrder(Locale.forLanguageTag("sv"),(a,b)->0);
        assertTrue(sv.compare(f("\u00e4",0,0,"A"),f("z",0,0,"A"))>0);
    }
    @Test void enchantmentsPreferLevelsThenLongerPrefixAndEffectsPreferShorterPrefix() {
        var e=new SortOrder.Enchantment(0,3); var low=new SortOrder.Enchantment(0,1);
        assertTrue(SortOrder.enchantments(List.of(e),List.of(low))<0);
        assertTrue(SortOrder.enchantments(List.of(e,low),List.of(e))<0);
        var fx=new SortOrder.Effect("minecraft:speed",2,100); var weak=new SortOrder.Effect("minecraft:speed",1,200);
        assertTrue(SortOrder.effects(List.of(fx),List.of(weak))<0);
        assertTrue(SortOrder.effects(List.of(fx),List.of(fx,weak))<0);
        assertTrue(SortOrder.effects(List.of(new SortOrder.Effect("minecraft:speed",2,200)),List.of(fx))<0);
    }
    @Test void sharedComponentsCompareBeforeMapSizeAndTiesRemainStable() {
        var order=new SortOrder(Locale.ENGLISH,(a,b)->Integer.compare((Integer)a,(Integer)b));
        var a=new SortOrder.Facts(false,"",0,List.of(),0,"x",List.of(),Map.of("b",1,"a",9));
        var b=new SortOrder.Facts(false,"",0,List.of(),0,"x",List.of(),Map.of("b",2));
        assertTrue(order.compare(a,b)<0);
        var list=new ArrayList<>(List.of(f("",0,0,"a"),f("",0,0,"A")));
        var first=list.getFirst();list.sort(order);assertSame(first,list.getFirst());
    }
}
