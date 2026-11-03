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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.*;

public final class SettingsScreens {
    private static final Logger LOG=LoggerFactory.getLogger("evileye_client");
    private static final Map<Screen,SettingRow> buttons=new WeakHashMap<>();
    private static final Map<Screen,List<Rect>> lastOccupied=new WeakHashMap<>();
    private SettingsScreens(){}
    public static void register(ModContainer container){
        container.registerExtensionPoint(IConfigScreenFactory.class,(IConfigScreenFactory)(owner,parent)->new EvilEyeSettingsScreen(parent));
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST,ScreenEvent.Init.Post.class,SettingsScreens::init);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST,ScreenEvent.Render.Pre.class,SettingsScreens::check);
    }
    private static List<Rect> occupied(Screen screen,AbstractWidget own){
        return screen.children().stream().filter(c->c instanceof AbstractWidget&&c!=own)
            .map(c->(AbstractWidget)c).filter(w->w.visible).map(w->new Rect(w.getX(),w.getY(),w.getClass().getName().endsWith(".PlayerWidget")?0:w.getWidth(),w.getHeight())).toList();
    }
    private static SettingRow create(Screen screen,Rect r){
        var button=new io.github.dirtyredz.evileyeclient.screens.settings.widgets.LogoButton(r.x(),r.y(),()->Minecraft.getInstance().setScreen(new EvilEyeSettingsScreen(screen)));
        button.setTooltip(Tooltip.create(Component.literal("Evil Eye settings")));
        buttons.put(screen,button);
        return button;
    }
    private static void init(ScreenEvent.Init.Post event){
        if(!(event.getScreen() instanceof PauseScreen screen))return;
        buttons.remove(screen);lastOccupied.remove(screen);
        LOG.debug("Pause init class={} GUI={}x{} scale={}",screen.getClass().getName(),screen.width,screen.height,Minecraft.getInstance().getWindow().getGuiScale());
        screen.children().forEach(child->{
            if(child instanceof AbstractWidget w) LOG.debug("Pause child {} rect={} visible={} active={}",w.getClass().getName(),new Rect(w.getX(),w.getY(),w.getClass().getName().endsWith(".PlayerWidget")?0:w.getWidth(),w.getHeight()),w.visible,w.active);
            else LOG.debug("Pause child {} (no widget rectangle)",child.getClass().getName());
        });
        var occupied=occupied(screen,null);
        var placement=diagnose(screen,occupied);
        lastOccupied.put(screen,occupied);
        // Keep a registered, inert entry even when init is crowded: later layout changes can reveal it.
        var button=create(screen,placement.orElse(new Rect(4,4,20,20)));
        button.visible=placement.isPresent();button.active=button.visible;event.addListener(button);
    }
    private static Optional<Rect> diagnose(Screen screen,List<Rect> occupied){
        Rect create=screen.children().stream().filter(c->c instanceof AbstractWidget)
            .map(c->(AbstractWidget)c).filter(w->w.visible&&w.getClass().getName().equals("com.simibubi.create.infrastructure.gui.OpenCreateMenuButton"))
            .map(w->new Rect(w.getX(),w.getY(),w.getWidth(),w.getHeight())).findFirst().orElse(null);
        var result=PauseButtonLayout.place(screen.width,screen.height,occupied,create);
        LOG.debug("PauseButtonLayout result={} (below Create column, then compact fallback; previews reserved); {}",result,
            result.isPresent()?"collision-free placement":"no 20x20 area within GUI; retry on widget changes");
        return result;
    }
    private static void check(ScreenEvent.Render.Pre event){
        if(!(event.getScreen() instanceof PauseScreen screen))return;
        var button=buttons.get(screen);
        if(button==null)return;
        var occupied=occupied(screen,button);
        if(!button.visible && occupied.equals(lastOccupied.get(screen)))return;
        if(!occupied.equals(lastOccupied.get(screen)) || !PauseButtonLayout.safe(new Rect(button.getX(),button.getY(),button.getWidth(),20),screen.width,screen.height,occupied)){
            var placement=diagnose(screen,occupied);
            lastOccupied.put(screen,occupied);
            button.visible=placement.isPresent();button.active=button.visible;
            if(placement.isPresent()){
                Rect r=placement.get();button.setX(r.x());button.setY(r.y());button.setWidth(r.width());
            }
        }else{button.visible=true;button.active=true;}
    }
}
