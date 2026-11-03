package io.github.dirtyredz.evileyeclient.screens.settings.widgets;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.network.chat.Component;

public final class CycleControl extends SettingRow {
    private final List<String> choices;
    private final Consumer<String> change;
    private int index;
    public CycleControl(int x,int y,int width,String value,List<String> choices,Consumer<String> change){
        super(x,y,width,20,value,()->{});this.choices=choices;this.change=change;index=choices.indexOf(value);
        active=!choices.isEmpty();
    }
    @Override public void onPress(){
        if(choices.isEmpty())return;
        index=(index+1)%choices.size();setMessage(Component.literal(choices.get(index)));change.accept(choices.get(index));
    }
}
