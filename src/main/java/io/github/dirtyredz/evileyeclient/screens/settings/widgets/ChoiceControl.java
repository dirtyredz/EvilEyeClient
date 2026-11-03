package io.github.dirtyredz.evileyeclient.screens.settings.widgets;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.List;
import java.util.function.Consumer;

/** Dropdown choices use a focused modal so every option remains keyboard accessible. */
public final class ChoiceControl extends Screen {
    private final Screen parent;
    private final List<String> choices;
    private final Consumer<String> change;
    private int offset;
    public ChoiceControl(Screen parent, List<String> choices, Consumer<String> change) {
        super(Component.literal("Choose value")); this.parent=parent; this.choices=choices; this.change=change;
    }
    @Override protected void init() {
        int count=Math.max(1,(height-90)/24);
        for(int i=offset;i<Math.min(choices.size(),offset+count);i++) {
            String value=choices.get(i);
            addRenderableWidget(new SettingRow(width/2-110,40+(i-offset)*24,220,20,value,()->{change.accept(value); onClose();}));
        }
        addRenderableWidget(new SettingRow(width/2-110,height-36,60,20,"Previous",()->{offset=Math.max(0,offset-count);rebuildWidgets();}));
        addRenderableWidget(new SettingRow(width/2-44,height-36,60,20,"Next",()->{offset=Math.min(Math.max(0,choices.size()-count),offset+count);rebuildWidgets();}));
        addRenderableWidget(new SettingRow(width/2+22,height-36,88,20,"Cancel",this::onClose));
    }
    @Override public void onClose() { minecraft.setScreen(parent); }
    @Override public void render(net.minecraft.client.gui.GuiGraphics graphics,int mouseX,int mouseY,float partial){
        super.renderBackground(graphics,mouseX,mouseY,partial);
        graphics.fill(0,0,width,height,0xee101213);
        io.github.dirtyredz.evileyeclient.screens.settings.render.SettingsPainter.panel(graphics,8,8,width-16,height-16,0xff1c1e1f);
        graphics.drawCenteredString(font,title,width/2,18,0xffdfad70);
        for(var widget:renderables)widget.render(graphics,mouseX,mouseY,partial);
    }
}
