package io.github.dirtyredz.evileyeclient.integration.tweaks;
import io.github.dirtyredz.evileyeclient.screens.settings.catalog.SettingDescriptor;
import io.github.dirtyredz.evileyeclient.screens.settings.model.*;
import net.neoforged.fml.*;
import net.neoforged.fml.event.lifecycle.*;
import java.util.*;
import java.util.function.*;

/** JDK-only IMC contract; no sibling classes or local common-config reads. */
public final class TweaksSettingsBridge {
    private static Function<Map<String,Object>,Boolean> send=request->false;
    private static final Map<String,RemoteProvider> providers=new LinkedHashMap<>();
    private static final Map<Long,Pending> pending=new HashMap<>();
    private static long nextRequest;
    private static String session="",status="Server settings unavailable";
    private static long generation;
    private record Pending(RemoteProvider provider,Consumer<SettingsProvider.Result> completion,long started){}
    private TweaksSettingsBridge(){}
    public static long generation(){return generation;}
    public static String status(){return status;}
    public static Collection<? extends SettingsProvider> providers(){return List.copyOf(providers.values());}
    public static void enqueue(InterModEnqueueEvent event){
        if(ModList.get().isLoaded("evileye_tweaks"))
            InterModComms.sendTo("evileye_tweaks","settings_sink_v1",()->(Consumer<Map<String,Object>>)TweaksSettingsBridge::accept);
    }
    @SuppressWarnings("unchecked")
    public static void process(InterModProcessEvent event){
        event.getIMCStream().filter(m->m.senderModId().equals("evileye_tweaks")&&m.method().equals("settings_send_v1"))
            .forEach(m->{if(m.messageSupplier().get() instanceof Function<?,?> f)send=(Function<Map<String,Object>,Boolean>)f;});
    }
    public static void open(){
        if(!send.apply(Map.of("kind","catalog","request",++nextRequest)))status="Server settings unavailable: compatible Tweaks service required";
        else status="Loading server settings…";
    }
    public static void close(){send.apply(Map.of("kind","unsubscribe","request",++nextRequest));}
    public static void tick(){
        long now=System.currentTimeMillis();
        var iterator=pending.entrySet().iterator();
        while(iterator.hasNext()){
            var entry=iterator.next();
            if(now-entry.getValue().started()>15000){
                Pending p=entry.getValue();iterator.remove();
                p.completion().accept(new SettingsProvider.Result("unavailable","No acknowledgement; refresh before retry",p.provider().snapshot()));
            }
        }
    }
    private static void accept(Map<String,Object> message){
        try{acceptChecked(message);}
        catch(RuntimeException malformed){
            providers.clear();pending.clear();status="Malformed server settings catalog; editing unavailable";generation++;
        }
    }
    @SuppressWarnings("unchecked")
    private static void acceptChecked(Map<String,Object> message){
        String kind=(String)message.getOrDefault("kind","");
        if(kind.equals("disconnect")){
            providers.clear();pending.clear();session="";status="Disconnected: remote drafts discarded";generation++;return;
        }
        if(kind.equals("unavailable")){
            status=(String)message.getOrDefault("message","Settings unavailable");
            for(Pending p:List.copyOf(pending.values()))p.completion().accept(new SettingsProvider.Result("unavailable",status,p.provider().snapshot()));
            pending.clear();providers.clear();generation++;return;
        }
        if(!(message.get("session") instanceof String received)||!(message.get("providers") instanceof Map<?,?> data))return;
        // A new connection clears the previous session before accepting any response.
        if(!session.isEmpty()&&!session.equals(received))return;
        session=received;
        for(var entry:data.entrySet()){
            if(!(entry.getKey() instanceof String id)||!Set.of("evileye_tweaks","evileye_essentials").contains(id)
                    ||!(entry.getValue() instanceof Map<?,?> raw))continue;
            Map<String,Object> record=(Map<String,Object>)raw;
            RemoteProvider provider=providers.get(id);
            if(provider==null){provider=new RemoteProvider(id);providers.put(id,provider);generation++;}
            provider.update(record);
        }
        status="Server settings • COMMON scope";
        if(kind.equals("result")&&message.get("request") instanceof Long request){
            Pending p=pending.remove(request);
            if(p!=null)p.completion().accept(new SettingsProvider.Result((String)message.get("status"),(String)message.get("message"),p.provider().snapshot()));
        }
    }
    private static final class RemoteProvider implements SettingsProvider {
        private final String id;
        private String fingerprint="";
        private List<SettingDescriptor> catalog=List.of();
        private Snapshot snapshot=new Snapshot(0,Map.of(),Map.of(),false,"Loading");
        RemoteProvider(String id){this.id=id;}
        public String id(){return id;}
        public List<SettingDescriptor> catalog(){return catalog;}
        public Snapshot snapshot(){return snapshot;}
        @SuppressWarnings("unchecked")
        void update(Map<String,Object> data){
            String next=(String)data.get("fingerprint");
            if(!fingerprint.equals(next)){
                List<SettingDescriptor> settings=new ArrayList<>();
                ((Map<String,Object>)data.get("schema")).forEach((path,raw)->{
                    Map<String,Object> s=(Map<String,Object>)raw;
                    settings.add(new SettingDescriptor(path,(String)s.get("label"),(String)s.get("description"),s.get("default"),
                        (String)s.get("type"),(Double)s.get("min"),(Double)s.get("max"),(List<String>)s.get("choices"),
                        (String)s.get("activation"),value->!(value instanceof List<?> list)
                            ||list.size()>=(Integer)s.getOrDefault("listMin",0)&&list.size()<=(Integer)s.getOrDefault("listMax",1024),
                            (String)s.getOrDefault("translation","")));
                });
                catalog=List.copyOf(settings);fingerprint=next;
            }
            snapshot=new Snapshot((Long)data.get("revision"),(Map<String,Object>)data.get("values"),(Map<String,Object>)data.get("effective"),
                (Boolean)data.get("editable"),(String)data.get("reason"));
        }
        public void commit(long revision,Map<String,Object> patch,Consumer<Result> completion){
            long request=++nextRequest;
            pending.put(request,new Pending(this,completion,System.currentTimeMillis()));
            if(!send.apply(Map.of("kind","edit","request",request,"session",session,"provider",id,
                    "fingerprint",fingerprint,"revision",revision,"patch",patch))){
                pending.remove(request);completion.accept(new Result("unavailable","Server settings unavailable",snapshot));
            }
        }
    }
}
