package io.github.dirtyredz.evileyeclient.screens.settings.layout;
import java.util.List;
import java.util.ArrayList;

public final class SidebarLayout {
    public record Entry(String provider,String section) {}
    public record Placed(Entry entry,SettingsLayout.Rect bounds) {}
    private SidebarLayout(){}
    public static List<Placed> visible(List<Entry> entries,SettingsLayout.Rect area,int offset){
        List<Placed> out=new ArrayList<>();int y=area.y();
        for(int i=Math.max(0,offset);i<entries.size();i++){
            var e=entries.get(i);int h=e.section().isEmpty()?36:20;
            if(y+h>area.y()+area.height())break;
            out.add(new Placed(e,new SettingsLayout.Rect(area.x(),y,area.width(),h)));y+=h;
        }
        return List.copyOf(out);
    }
}
