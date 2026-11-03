package io.github.dirtyredz.evileyeclient.screens.settings.catalog;
import io.github.dirtyredz.evileyeclient.config.ClientConfig;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
class SpecCatalogTest {
    @Test void fpsIsCompleteAndCornerWorksWithFreshJupiterConfig() {
        var values=SpecCatalog.values(ClientConfig.SPEC);
        assertInstanceOf(String.class, values.get("fps.corner").getDefault());
        var fps=SpecCatalog.discover(ClientConfig.SPEC).stream().filter(d->d.path().startsWith("fps.")).toList();
        assertEquals(6,fps.size());
        var corner=fps.stream().filter(d->d.path().equals("fps.corner")).findFirst().orElseThrow();
        assertEquals("enum",corner.type());
        assertEquals(List.of("TOP_LEFT","TOP_RIGHT","BOTTOM_LEFT","BOTTOM_RIGHT"),corner.choices());
        corner.choices().forEach(v->assertTrue(corner.validator().test(v)));
        assertFalse(corner.validator().test("wrong"));
    }
    enum Choice { YES, NO }
    @Test void everyOwnedLeafHasASupportedValidEntry(){
        for(var value:SpecCatalog.values(ClientConfig.SPEC).values()){
            Object d=value.getDefault();
            assertTrue(d instanceof Boolean||d instanceof Integer||d instanceof Long||d instanceof Double||d instanceof String||d instanceof List<?>,String.join(".",value.getPath()));
        }
        for(var descriptor:SpecCatalog.discover(ClientConfig.SPEC)){
            assertTrue(Set.of("boolean","integer","long","double","enum","list","string").contains(descriptor.type()),descriptor.path());
            assertTrue(descriptor.validator().test(descriptor.defaultValue()),descriptor.path());
            if(descriptor.type().equals("enum"))assertFalse(descriptor.choices().isEmpty(),descriptor.path());
        }
    }
    @Test void allCurrentLeavesAppearExactlyOnceIncludingNewSections(){
        var catalog=SpecCatalog.discover(ClientConfig.SPEC);
        assertEquals(SpecCatalog.values(ClientConfig.SPEC).keySet(),new HashSet<>(catalog.stream().map(SettingDescriptor::path).toList()));
        assertEquals(catalog.size(),catalog.stream().map(SettingDescriptor::path).distinct().count());
        for(String section:List.of("magnet","sorting","transfer","refill","actionRail"))assertTrue(catalog.stream().anyMatch(s->s.path().startsWith(section+".")),section);
    }
    @Test void railSettingsHaveDescriptionsAndSafeBounds() {
        var catalog=SpecCatalog.discover(ClientConfig.SPEC);
        var rail=catalog.stream().filter(s->s.path().startsWith("actionRail.")).toList();
        assertEquals(4,rail.size());
        rail.forEach(s->assertFalse(s.description().isBlank()));
        var side=rail.stream().filter(s->s.path().endsWith(".side")).findFirst().orElseThrow();
        assertEquals("RIGHT",side.defaultValue());
        assertEquals(List.of("RIGHT","LEFT"),side.choices());
        var offset=rail.stream().filter(s->s.path().endsWith(".offsetX")).findFirst().orElseThrow();
        assertFalse(offset.validator().test(-1));
    }
    @Test void ancestorsDefaultsFilteredChoicesAndListRules(){
        var b=new ModConfigSpec.Builder();b.comment("Parent explanation").push("group");
        b.comment("Leaf explanation").defineInRange("number",4,-10,10);
        b.defineEnum("choice",Choice.YES,v->v==Choice.YES);
        b.defineListAllowEmpty("list",List.of(),()->"ok",v->v instanceof String s&&s.startsWith("ok"));
        b.pop();var catalog=SpecCatalog.discover(b.build());
        var number=catalog.stream().filter(s->s.path().equals("group.number")).findFirst().orElseThrow();
        assertEquals(4,number.defaultValue());assertEquals(-10d,number.min());
        assertTrue(number.description().contains("Parent explanation"));assertTrue(number.description().contains("Leaf explanation"));
        var choice=catalog.stream().filter(s->s.type().equals("enum")).findFirst().orElseThrow();
        assertEquals(List.of("YES"),choice.choices());assertFalse(choice.validator().test("NO"));
        var list=catalog.stream().filter(s->s.type().equals("list")).findFirst().orElseThrow();
        assertTrue(list.validator().test(List.of()));assertFalse(list.validator().test(List.of("bad")));
    }
    @Test void nonemptyListsCannotBeResetToAnEmptyDraft(){
        var builder=new ModConfigSpec.Builder();
        builder.defineList("colors",List.of("#FFFFFF"),()->"#FFFFFF",v->v instanceof String);
        var setting=SpecCatalog.discover(builder.build()).getFirst();
        assertFalse(setting.validator().test(List.of()));
    }
}
