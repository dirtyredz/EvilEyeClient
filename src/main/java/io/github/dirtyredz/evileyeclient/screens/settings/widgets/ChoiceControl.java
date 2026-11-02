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
}

