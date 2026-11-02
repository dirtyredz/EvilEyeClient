package io.github.dirtyredz.evileyeclient.screens.settings;

import io.github.dirtyredz.evileyeclient.integration.settings.OwnedConfigDiscovery;
import io.github.dirtyredz.evileyeclient.integration.tweaks.TweaksSettingsBridge;
import io.github.dirtyredz.evileyeclient.screens.settings.catalog.*;
import io.github.dirtyredz.evileyeclient.screens.settings.layout.*;
import io.github.dirtyredz.evileyeclient.screens.settings.model.*;
import io.github.dirtyredz.evileyeclient.screens.settings.widgets.*;
import io.github.dirtyredz.evileyeclient.screens.settings.render.*;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.*;

/** Screen composition only; providers own persistence and the session owns inert drafts. */
public final class EvilEyeSettingsScreen extends Screen {
    private final Screen parent;
    private final SettingsSession session=new SettingsSession();
    private SettingsLayout layout;
    private String selectedMod="evileye_client",section="",query="";
    private int offset,tabOffset,descriptionOffset,navigationOffset;
    private final Set<String> collapsed=new HashSet<>();
    private final Map<SettingsList.Row,Integer> rowY=new LinkedHashMap<>();
    private String focusPath="";
    private Class<?> focusType;
    private int lastMouseX=Integer.MIN_VALUE,lastMouseY=Integer.MIN_VALUE;
    private boolean keyboardNavigation;
    private long remoteGeneration=-1;
    private boolean drawer,confirmClose,opened;
    private static boolean resourcePending,reloading;
    private static String reloadMessage="";
    private SettingsList.Row selected;
    private final Map<AbstractWidget,SettingsList.Row> controls=new LinkedHashMap<>();
    private List<SettingsList.Row> visible=List.of();
    private TextControl search;
    private SettingRow apply,undo;
    public EvilEyeSettingsScreen(Screen parent){
        super(Component.literal("Evil Eye"));this.parent=parent;session.add(OwnedConfigDiscovery.local());
    }
    @Override protected void init(){
        if(getFocused() instanceof AbstractWidget focused && controls.containsKey(focused)){
            focusPath=controls.get(focused).setting().path();focusType=focused.getClass();
        }
        layout=SettingsLayout.of(width,height);controls.clear();
        if(!opened){opened=true;TweaksSettingsBridge.open();}
        TweaksSettingsBridge.providers().forEach(session::add);
        search=addRenderableWidget(new TextControl(font,Math.max(120,width-380),16,Math.min(width-136,364),"Search all settings",query,value->{
            if(query.isBlank()&&!value.isBlank())navigationOffset=offset;
            offset=value.isBlank()?navigationOffset:0;query=value;rebuildWidgets();setFocused(search);search.setCursorPosition(query.length());
        }));
        search.setHint(Component.literal("Search all settings…"));
        int railY=60;
        for(String id:List.of("evileye_client","evileye_tweaks","evileye_essentials")){
            String name=id.substring("evileye_".length());
            SettingRow button=addRenderableWidget(new SettingRow(20,railY,28,28,name.substring(0,1).toUpperCase(Locale.ROOT),()->{
                selectedMod=id;section="";offset=0;tabOffset=0;query="";rebuildWidgets();
            }));
            button.setTooltip(Tooltip.create(Component.literal("Evil Eye "+name)));railY+=36;
        }
        var policy=addRenderableWidget(new SettingRow(20,168,28,20,"P",()->{selected=null;drawer=true;descriptionOffset=0;}));
        policy.setTooltip(Tooltip.create(Component.literal("Pack policy (read-only)")));
        var tabs=SectionTabs.sections(session.state(selectedMod));
        int tabCount=layout.tabCapacity();
        tabOffset=Math.min(tabOffset,Math.max(0,tabs.size()-tabCount));
        addRenderableWidget(new SettingRow(60,52,20,24,"‹",()->{tabOffset=Math.max(0,tabOffset-1);rebuildWidgets();}));
        for(int i=tabOffset;i<Math.min(tabs.size(),tabOffset+tabCount);i++){
            String tab=tabs.get(i);
            var button=addRenderableWidget(new SettingRow(84+(i-tabOffset)*88,52,84,24,SettingsMetadata.label(tab),()->{
                section=tab;offset=0;rebuildWidgets();
            }));
            button.setTooltip(Tooltip.create(Component.literal(tab)));
        }
        addRenderableWidget(new SettingRow(60+layout.tabs().width()-20,52,20,24,"›",()->{
            tabOffset=Math.min(Math.max(0,tabs.size()-tabCount),tabOffset+1);rebuildWidgets();
        }));
        buildRows();
        int footer=layout.footer();
        undo=addRenderableWidget(new SettingRow(width-214,footer,62,24,"Undo",()->{session.undo();rebuildWidgets();}));
        apply=addRenderableWidget(new SettingRow(width-146,footer,62,24,"Apply",this::apply));
        addRenderableWidget(new SettingRow(width-78,footer,62,24,"Done",this::onClose));
        addRenderableWidget(new SettingRow(16,footer,36,24,"Info",()->{drawer=!drawer;descriptionOffset=0;}));
        if(resourcePending){
            var reload=addRenderableWidget(new SettingRow(94,16,20,20,reloading?"...":"R",this::reloadResources));
            reload.setTooltip(Tooltip.create(Component.literal("Reload resources")));reload.active=!reloading;
        }
        if(confirmClose)buildClosePrompt();
    }
    private void buildRows(){
        var rows=SettingsList.rows(session,selectedMod,section,query);
        int rowHeight=layout.rowHeight(!query.isBlank());
        var items=SettingsList.grouped(rows,collapsed,!query.isBlank());
        int count=Math.max(1,(layout.list().height()-26)/rowHeight);
        offset=Math.clamp(offset,0,Math.max(0,items.size()-1));
        rowY.clear();List<SettingsList.Row> shown=new ArrayList<>();int cursor=layout.list().y()+8;
        for(int i=offset;i<items.size();i++){
            var item=items.get(i);int itemHeight=item.header()?24:rowHeight;
            if(cursor+itemHeight>layout.list().y()+layout.list().height()-26)break;
            int y=cursor;cursor+=itemHeight;
            if(item.header()){
                String group=item.group();
                var header=addRenderableWidget(new SettingRow(layout.list().x()+8,y,layout.list().width()-16,20,
                    (collapsed.contains(group)&&query.isBlank()?"> ":"v ")+group.replace("evileye_","").replace("/"," / "),()->{
                        if(!collapsed.add(group))collapsed.remove(group);rebuildWidgets();
                    }));
                header.active=query.isBlank();continue;
            }
            var row=item.row();shown.add(row);rowY.put(row,y);var s=row.setting();var state=row.state();
            int x=layout.list().x()+8,w=layout.list().width()-16;
            var rowGeometry=layout.row(y,!query.isBlank());
            int labelWidth=rowGeometry.label().width();
            var label=new SettingLabel(x,y,labelWidth,s.label(),()->{selected=row;drawer=true;descriptionOffset=0;});
            controls.put(label,row);addRenderableWidget(label);
            if(focusType==SettingLabel.class&&focusPath.equals(s.path()))setFocused(label);
            int controlX=rowGeometry.control().x(),controlY=rowGeometry.control().y();
            int controlWidth=rowGeometry.control().width();
            Object value=state.value(s.path());
            AbstractWidget control;
            java.util.function.Consumer<Object> change=v->{state.edit(s.path(),v);selected=row;};
            if(s.type().equals("boolean"))control=new ToggleControl(controlX,controlY,controlWidth,Boolean.TRUE.equals(value),v->change.accept(v));
            else if(s.type().equals("enum"))control=new SettingRow(controlX,controlY,controlWidth,20,String.valueOf(value)+" ▾",
                ()->minecraft.setScreen(new ChoiceControl(this,s.choices(),v->change.accept(v))));
            else if(s.type().equals("list"))control=new SettingRow(controlX,controlY,controlWidth,20,"Edit list ("+((List<?>)value).size()+")",
                ()->minecraft.setScreen(new ListEditor(this,(List<?>)value,v->change.accept(v))));
            else {
                int fieldWidth=controlWidth;
                boolean numeric=s.min()!=null&&s.max()!=null;
                NumberControl[] sliderLink=new NumberControl[1];
                if(numeric)fieldWidth=Math.min(70,controlWidth/2);
                TextControl field=new TextControl(font,controlX+controlWidth-fieldWidth,controlY,fieldWidth,s.label(),String.valueOf(value),text->{
                    Object draft;try{draft=SettingsValidation.parse(s,text);}catch(RuntimeException ex){draft=text;}
                    if(draft instanceof Number number&&sliderLink[0]!=null)sliderLink[0].reflect(number);
                    change.accept(draft);
                });
                control=field;
                if(numeric){
                    NumberControl slider=new NumberControl(controlX,controlY,Math.max(20,controlWidth-fieldWidth-4),
                        value instanceof Number n?n.doubleValue():s.min(),s.min(),s.max(),s.type(),v->{field.setValue(String.valueOf(v));change.accept(v);});
                    sliderLink[0]=slider;
                    addControl(slider,row);
                }
            }
            addControl(control,row);
            addControl(new SettingRow(x+w-26,controlY,26,20,"↺",()->{state.edit(s.path(),s.defaultValue());selected=row;rebuildWidgets();}),row);
        }
        visible=List.copyOf(shown);
        if(!drawer&&selected==null&&!visible.isEmpty())selected=visible.getFirst();
        int y=layout.list().y()+layout.list().height()-24;
        addRenderableWidget(new SettingRow(layout.list().x()+8,y,48,20,"↑",()->{offset=Math.max(0,offset-count);rebuildWidgets();}));
        addRenderableWidget(new SettingRow(layout.list().x()+60,y,48,20,"↓",()->{offset=Math.min(Math.max(0,items.size()-1),offset+count);rebuildWidgets();}));
    }
    private void addControl(AbstractWidget widget,SettingsList.Row row){
        widget.active=row.state().baseline.editable()&&!row.state().pending;
        controls.put(widget,row);addRenderableWidget(widget);
        if(row.setting().path().equals(focusPath)&&widget.getClass()==focusType)setFocused(widget);
    }
    private void apply(){
        for(var state:session.states())if(state.valid()&&state.draft.keySet().stream().anyMatch(k->k.startsWith("health.")))resourcePending=true;
        session.apply();
        rebuildWidgets();
    }
    private void reloadResources(){
        if(reloading)return;reloading=true;reloadMessage="Reloading resources";
        minecraft.reloadResourcePacks().whenComplete((result,error)->minecraft.execute(()->{
            reloading=false;resourcePending=error!=null;reloadMessage=error==null?"Resources reloaded":"Reload failed; retry: "+error.getMessage();rebuildWidgets();
        }));
    }
    private void buildClosePrompt(){
        // Modal widgets replace underlying controls, preventing changes behind the prompt.
        clearWidgets();controls.clear();
        int x=width/2-136,y=height/2-12;
        addRenderableWidget(new SettingRow(x,y,86,24,"Apply",()->{confirmClose=false;apply();rebuildWidgets();}));
        addRenderableWidget(new SettingRow(x+92,y,86,24,"Discard",()->{session.undo();finish();}));
        addRenderableWidget(new SettingRow(x+184,y,86,24,"Continue",()->{confirmClose=false;rebuildWidgets();}));
    }
    @Override public void tick(){
        TweaksSettingsBridge.tick();
        if(remoteGeneration!=TweaksSettingsBridge.generation()){
            remoteGeneration=TweaksSettingsBridge.generation();
            if(TweaksSettingsBridge.providers().isEmpty()){session.removeRemote();selected=null;}
            TweaksSettingsBridge.providers().forEach(session::add);rebuildWidgets();
        }
        boolean changed=false;
        for(var state:session.states()){long old=state.baseline.revision();state.refresh();changed|=old!=state.baseline.revision();}
        if(changed)rebuildWidgets();
        controls.forEach((widget,row)->widget.active=widget instanceof SettingLabel||row.state().baseline.editable()&&!row.state().pending);
        if(apply!=null)apply.active=!session.pending()&&session.states().stream().anyMatch(s->!s.draft.isEmpty()&&s.valid()&&s.baseline.editable());
        if(undo!=null)undo.active=!session.pending()&&session.dirtyCount()>0;
    }
    @Override public void render(GuiGraphics g,int mx,int my,float dt){
        if(mx!=lastMouseX||my!=lastMouseY)keyboardNavigation=false;
        lastMouseX=mx;lastMouseY=my;
        g.fill(0,0,width,height,0xe5101213);
        SettingsPainter.panel(g,8,8,width-16,height-16,0xff1c1e1f);
        g.drawString(font,"Evil Eye",20,24,SettingsPainter.ACCENT,false);
        SettingsPainter.panel(g,16,52,36,height-100,0xff252625);
        SettingsPainter.panel(g,layout.list().x(),layout.list().y(),layout.list().width(),layout.list().height(),0xff252625);
        int rowHeight=layout.rowHeight(!query.isBlank());
        for(int i=0;i<visible.size();i++){
            var row=visible.get(i);int y=rowY.get(row);int x=layout.list().x()+8;
            String label=(row.state().draft.containsKey(row.setting().path())?"* ":"")+row.setting().label();
            if(!row.state().baseline.editable())label="[Read-only] "+label;
            else if(row.setting().activation().contains("restart"))label="[Restart] "+label;
            else if(row.setting().activation().startsWith("Server-only"))label="[Server] "+label;
            if(!row.state().error(row.setting()).isEmpty())label="! "+label;
            int labelWidth=layout.compact()||!query.isBlank()?layout.list().width()-16:(layout.list().width()-16)/2-8;
            String shown=font.plainSubstrByWidth(label,labelWidth);
            for(var span:SettingsSearch.spans(shown,query))
                g.fill(x+font.width(shown.substring(0,span.start())),y-1,x+font.width(shown.substring(0,span.end())),y+9,0xff665135);
            g.drawString(font,shown,x,y,SettingsPainter.TEXT,false);
            if(row.setting().type().equals("string"))ColorSwatch.render(g,x-14,y+3,row.state().value(row.setting().path()));
            if(!query.isBlank())g.drawString(font,font.plainSubstrByWidth(row.state().provider.id().replace("evileye_","")+" / "+row.setting().path(),labelWidth/2-6),
                x,y+20,SettingsPainter.MUTED,false);
            if(!drawer&&!keyboardNavigation&&mx>=x&&mx<layout.list().x()+layout.list().width()-8&&my>=y&&my<y+rowHeight){if(selected!=row){selected=row;descriptionOffset=0;}}
        }
        if(!drawer&&keyboardNavigation)for(var entry:controls.entrySet())if(entry.getKey().isFocused()&&selected!=entry.getValue()){selected=entry.getValue();descriptionOffset=0;}
        if(session.state(selectedMod)==null&&query.isBlank())
            g.drawWordWrap(font,Component.literal(TweaksSettingsBridge.status()),layout.list().x()+8,layout.list().y()+12,layout.list().width()-16,SettingsPainter.MUTED);
        DescriptionPane.render(g,font,layout.description(),selected,descriptionOffset);
        String status=session.pending()?"Applying…":session.dirtyCount()+" unsaved";
        g.drawString(font,status,60,layout.footer()-10,SettingsPainter.MUTED,false);
        String message=session.states().stream().map(s->s.message).filter(s->!s.isEmpty()).reduce((a,b)->a+"; "+b).orElse(TweaksSettingsBridge.status());
        if(!reloadMessage.isEmpty())message=reloadMessage;
        g.drawString(font,font.plainSubstrByWidth(message,width-32),16,height-12,SettingsPainter.MUTED,false);
        super.render(g,mx,my,dt);
        if(drawer){
            var rect=new SettingsLayout.Rect(60,52,width-76,height-100);
            DescriptionPane.render(g,font,rect,selected,descriptionOffset);
            g.drawString(font,"Info: click outside or press Escape to close",68,54,SettingsPainter.ACCENT,false);
        }
        if(confirmClose)g.drawCenteredString(font,"Unsaved changes",width/2,height/2-32,SettingsPainter.ACCENT);
    }
    @Override public boolean mouseScrolled(double x,double y,double dx,double dy){
        if(drawer||layout.description().contains(x,y)){descriptionOffset=Math.max(0,descriptionOffset-(int)dy);return true;}
        if(layout.list().contains(x,y)){offset=Math.max(0,offset-(int)dy);rebuildWidgets();return true;}
        return super.mouseScrolled(x,y,dx,dy);
    }
    @Override public boolean mouseClicked(double x,double y,int button){
        if(drawer){drawer=false;return true;}
        if(button==1&&!confirmClose){
            for(var entry:controls.entrySet())if(entry.getKey().isMouseOver(x,y)){
                var row=entry.getValue();row.state().edit(row.setting().path(),row.setting().defaultValue());rebuildWidgets();return true;
            }
        }
        return super.mouseClicked(x,y,button);
    }
    @Override public boolean keyPressed(int key,int scan,int modifiers){
        keyboardNavigation=true;
        if(key==256&&drawer){drawer=false;return true;}
        if(drawer){
            if(key==264||key==267)descriptionOffset++;
            if(key==265||key==266)descriptionOffset=Math.max(0,descriptionOffset-1);
            return true;
        }
        return super.keyPressed(key,scan,modifiers);
    }
    @Override public void onClose(){
        if(session.pending())return;
        if(session.dirtyCount()>0){confirmClose=true;rebuildWidgets();}else finish();
    }
    private void finish(){session.close();TweaksSettingsBridge.close();minecraft.setScreen(parent);}
}
