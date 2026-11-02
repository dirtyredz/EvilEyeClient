package io.github.dirtyredz.evileyeclient.screens.settings.widgets;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.*;
import java.util.function.Consumer;

/** Ordered string lists, including empty entries; Save changes the draft only. */
public final class ListEditor extends Screen {
    private final Screen parent;
    private final List<String> values;
    private final Consumer<List<String>> change;
    private int offset;
    public ListEditor(Screen parent, List<?> values, Consumer<List<String>> change) {
        super(Component.literal("Edit ordered list")); this.parent=parent;
        this.values=new ArrayList<>(values.stream().map(Object::toString).toList()); this.change=change;
    }
    @Override protected void init() {
        int count=Math.max(1,(height-100)/26);
        for(int i=offset;i<Math.min(values.size(),offset+count);i++) {
            final int index=i; int y=32+(i-offset)*26;
            addRenderableWidget(new TextControl(font,16,y,width-112,"List item "+(i+1),values.get(i),v->values.set(index,v)));
            addRenderableWidget(new SettingRow(width-90,y,22,20,"↑",()->move(index,-1)));
            addRenderableWidget(new SettingRow(width-66,y,22,20,"↓",()->move(index,1)));
            addRenderableWidget(new SettingRow(width-42,y,26,20,"−",()->{values.remove(index);offset=Math.min(offset,Math.max(0,values.size()-1));rebuildWidgets();}));
        }
        addRenderableWidget(new SettingRow(16,height-60,60,20,"Previous",()->{offset=Math.max(0,offset-count);rebuildWidgets();}));
        addRenderableWidget(new SettingRow(80,height-60,60,20,"Next",()->{offset=Math.min(Math.max(0,values.size()-count),offset+count);rebuildWidgets();}));
        addRenderableWidget(new SettingRow(144,height-60,60,20,"Add",()->{if(values.size()<1024){values.add("");offset=Math.max(0,values.size()-count);rebuildWidgets();}}));
        addRenderableWidget(new SettingRow(width-144,height-32,60,20,"Save draft",()->{change.accept(List.copyOf(values));onClose();}));
        addRenderableWidget(new SettingRow(width-78,height-32,62,20,"Cancel",this::onClose));
    }
    private void move(int index,int delta) { int next=index+delta;if(next>=0&&next<values.size()){Collections.swap(values,index,next);rebuildWidgets();} }
    @Override public void onClose() { minecraft.setScreen(parent); }
}

