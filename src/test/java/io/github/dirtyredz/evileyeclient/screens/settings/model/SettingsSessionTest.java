package io.github.dirtyredz.evileyeclient.screens.settings.model;
import io.github.dirtyredz.evileyeclient.screens.settings.catalog.SettingDescriptor;
import org.junit.jupiter.api.Test;
import java.util.*;
import java.util.function.Consumer;
import static org.junit.jupiter.api.Assertions.*;
class SettingsSessionTest {
    static final SettingDescriptor SETTING=new SettingDescriptor("group.value","Value","Description",1,"integer",0d,10d,List.of(),"Live",v->true);
    static class Provider implements SettingsProvider {
        final String id; Snapshot snapshot=new Snapshot(1,Map.of("group.value",1),Map.of("group.value",1),true,"");
        Consumer<Result> callback;int calls;
        Provider(String id){this.id=id;}
        public String id(){return id;}
        public List<SettingDescriptor> catalog(){return List.of(SETTING);}
        public Snapshot snapshot(){return snapshot;}
        public void commit(long revision,Map<String,Object> patch,Consumer<Result> callback){calls++;this.callback=callback;}
        void update(int value){snapshot=new Snapshot(snapshot.revision()+1,Map.of("group.value",value),Map.of("group.value",value),true,"");}
    }
    @Test void draftUndoInvalidAndPending(){
        var p=new Provider("evileye_client");var s=new SettingsSession();s.add(p);var state=s.state(p.id);
        state.edit(SETTING.path(),"bad");s.apply();assertEquals(0,p.calls);assertEquals(1,s.dirtyCount());
        s.undo();assertEquals(0,s.dirtyCount());state.edit(SETTING.path(),5);s.apply();s.apply();assertEquals(1,p.calls);
        assertTrue(s.pending());p.update(5);p.callback.accept(new SettingsProvider.Result("success","Saved",p.snapshot()));
        assertFalse(s.pending());assertEquals(0,s.dirtyCount());
    }
    @Test void externalConflictPreservesDraftAndRequiresExplicitEdit(){
        var p=new Provider("evileye_client");var s=new SettingsSession();s.add(p);var state=s.state(p.id);
        state.edit(SETTING.path(),5);p.update(3);state.refresh();
        assertEquals(5,state.value(SETTING.path()));assertFalse(state.valid());s.apply();assertEquals(0,p.calls);
        state.edit(SETTING.path(),5);s.apply();assertEquals(1,p.calls);
    }
    @Test void partialSuccessAndLateReply(){
        var a=new Provider("a");var b=new Provider("b");var s=new SettingsSession();s.add(a);s.add(b);
        s.state("a").edit(SETTING.path(),4);s.state("b").edit(SETTING.path(),4);s.apply();
        a.update(4);a.callback.accept(new SettingsProvider.Result("success","Saved",a.snapshot()));
        b.callback.accept(new SettingsProvider.Result("permission","Denied",b.snapshot()));
        assertEquals(1,s.dirtyCount());s.apply();s.close();b.update(4);
        b.callback.accept(new SettingsProvider.Result("success","Late",b.snapshot()));assertEquals(1,s.dirtyCount());
    }
    @Test void disconnectDropsOnlyRemoteDrafts(){
        var s=new SettingsSession();s.add(new Provider("evileye_client"));s.add(new Provider("evileye_tweaks"));
        for(var state:s.states())state.edit(SETTING.path(),6);
        s.removeRemote();assertEquals(1,s.dirtyCount());assertNull(s.state("evileye_tweaks"));
    }
}

