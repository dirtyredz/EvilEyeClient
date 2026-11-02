package io.github.dirtyredz.evileyeclient.screens.settings.render;
import io.github.dirtyredz.evileyeclient.screens.settings.widgets.SettingsList.Row;
import io.github.dirtyredz.evileyeclient.screens.settings.layout.SettingsLayout.Rect;
import net.minecraft.client.gui.*;
import net.minecraft.network.chat.Component;
public final class DescriptionPane {
    private DescriptionPane() {}
    public static String text(Row row) {
        var s=row.setting(); var state=row.state();
        return s.label()+"\n"+state.provider.id()+" / "+s.path()+"\n\n"+s.description()
                +"\nDefault: "+s.defaultValue()
                +(s.min()==null?"":"\nRange: "+s.min()+" – "+s.max())
                +(s.choices().isEmpty()?"":"\nAllowed: "+String.join(", ",s.choices()))
                +"\nScope: "+(state.provider.id().equals("evileye_client")?"This client":"COMMON: this installation's worlds / server instance")
                +"\nEffect: "+s.activation()
                +(state.baseline.editable()?"":"\nRead-only: "+state.baseline.reason())
                +(!java.util.Objects.equals(state.baseline.values().get(s.path()),state.baseline.effective().get(s.path()))
                    ?"\nPending activation; effective: "+state.baseline.effective().get(s.path()):"")
                +(state.error(s).isEmpty()?"":"\n"+state.error(s));
    }
    public static void render(GuiGraphics g,Font font,Rect rect,Row row,int offset) {
        if(rect.height()<8)return;
        SettingsPainter.panel(g,rect.x(),rect.y(),rect.width(),rect.height(),0xff252625);
        String content=row==null?"Pack policy (read-only)\n\nResource-pack selection and required-pack rules come from config/evileye_client/resourcepacks.json.\n\nThis screen never writes that file. First-install defaults, servers.dat, homes, kits and other saved state are outside the settings editor.":text(row);
        var lines=font.split(Component.literal(content),rect.width()-16);
        g.enableScissor(rect.x(),rect.y(),rect.x()+rect.width(),rect.y()+rect.height());
        for(int i=Math.max(0,offset);i<lines.size();i++){
            int y=rect.y()+8+(i-offset)*11;if(y+9>rect.y()+rect.height()-4)break;
            g.drawString(font,lines.get(i),rect.x()+8,y,SettingsPainter.TEXT,false);
        }
        g.disableScissor();
    }
}
