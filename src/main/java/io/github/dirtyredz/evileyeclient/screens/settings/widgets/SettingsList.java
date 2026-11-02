package io.github.dirtyredz.evileyeclient.screens.settings.widgets;
import io.github.dirtyredz.evileyeclient.screens.settings.catalog.SettingDescriptor;
import io.github.dirtyredz.evileyeclient.screens.settings.model.*;
import java.util.*;
public final class SettingsList {
    public record Row(SettingsSession.State state, SettingDescriptor setting) {}
    public record Item(Row row, String group, boolean header) {}
    public static String group(Row row) {
        String path=row.setting().path();
        return row.state().provider.id()+"/"+(path.contains(".")?path.substring(0,path.lastIndexOf('.')):"general");
    }
    public static List<Item> grouped(List<Row> rows,Set<String> collapsed,boolean searching) {
        List<Item> out=new ArrayList<>();String last="";
        for(Row row:rows){
            String group=group(row);
            if(!group.equals(last)){out.add(new Item(row,group,true));last=group;}
            if(searching||!collapsed.contains(group))out.add(new Item(row,group,false));
        }
        return out;
    }
    private SettingsList() {}
    public static List<Row> rows(SettingsSession session,String provider,String section,String query) {
        List<Row> out=new ArrayList<>();
        for(var state:session.states()) for(var setting:state.provider.catalog())
            if(query.isBlank() ? state.provider.id().equals(provider)&&(section.isEmpty()||setting.section().equals(section))
                    : SettingsSearch.matches(state.provider.id(),setting,query)) out.add(new Row(state,setting));
        return out;
    }
}
