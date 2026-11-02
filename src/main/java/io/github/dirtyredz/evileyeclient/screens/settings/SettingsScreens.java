package io.github.dirtyredz.evileyeclient.screens.settings;
import io.github.dirtyredz.evileyeclient.screens.settings.layout.PauseButtonLayout;
import io.github.dirtyredz.evileyeclient.screens.settings.layout.SettingsLayout.Rect;
import io.github.dirtyredz.evileyeclient.screens.settings.widgets.SettingRow;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.*;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;
import java.util.*;

public final class SettingsScreens {
    private static final Map<Screen,SettingRow> buttons=new WeakHashMap<>();
    private SettingsScreens(){}
    public static void register(ModContainer container){
        container.registerExtensionPoint(IConfigScreenFactory.class,(IConfigScreenFactory)(owner,parent)->new EvilEyeSettingsScreen(parent));
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST,ScreenEvent.Init.Post.class,SettingsScreens::init);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST,ScreenEvent.Render.Pre.class,SettingsScreens::check);
    }
    private static List<Rect> occupied(Screen screen,AbstractWidget own){
        return screen.children().stream().filter(c->c instanceof AbstractWidget&&c!=own)
            .map(c->(AbstractWidget)c).filter(w->w.visible).map(w->new Rect(w.getX(),w.getY(),w.getWidth(),w.getHeight())).toList();
    }
    private static void init(ScreenEvent.Init.Post event){
        if(!(event.getScreen() instanceof PauseScreen screen))return;
        var placement=PauseButtonLayout.place(screen.width,screen.height,occupied(screen,null));
        if(placement.isEmpty())return;
        Rect r=placement.get();
        var button=new SettingRow(r.x(),r.y(),r.width(),20,r.width()==20?"E":"Evil Eye",()->Minecraft.getInstance().setScreen(new EvilEyeSettingsScreen(screen)));
        button.setTooltip(Tooltip.create(Component.literal("Evil Eye settings")));
        buttons.put(screen,button);event.addListener(button);
    }
    private static void check(ScreenEvent.Render.Pre event){
        var screen=event.getScreen();var button=buttons.get(screen);if(button==null)return;
        var occupied=occupied(screen,button);
        if(!PauseButtonLayout.safe(new Rect(button.getX(),button.getY(),button.getWidth(),20),screen.width,screen.height,occupied)){
            var placement=PauseButtonLayout.place(screen.width,screen.height,occupied);
            button.visible=placement.isPresent();button.active=button.visible;
            placement.ifPresent(r->{button.setX(r.x());button.setY(r.y());button.setWidth(r.width());button.setMessage(Component.literal(r.width()==20?"E":"Evil Eye"));});
        }else{button.visible=true;button.active=true;}
    }
}
