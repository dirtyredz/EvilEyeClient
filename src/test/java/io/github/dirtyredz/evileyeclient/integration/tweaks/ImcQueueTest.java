package io.github.dirtyredz.evileyeclient.integration.tweaks;
import net.neoforged.fml.InterModComms;
import org.junit.jupiter.api.Test;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.*;
import static org.junit.jupiter.api.Assertions.*;
class ImcQueueTest {
    @Test @SuppressWarnings("unchecked") void mixedLifecycleQueueReachesEveryRecipientOnce() throws Exception {
        var field=InterModComms.class.getDeclaredField("containerQueues");field.setAccessible(true);
        var queues=(Map<String,ConcurrentLinkedQueue<InterModComms.IMCMessage>>)field.get(null);
        var queue=new ConcurrentLinkedQueue<InterModComms.IMCMessage>();queues.put("evileye_client",queue);
        Map<String,Object> values=new LinkedHashMap<>();
        values.put("equipment_menu_description_v1",(Function<Object,Object>)v->null);
        values.put("equipment_open_v1",(BooleanSupplier)()->true);
        values.put("equipment_visibility_v1",(Consumer<Object>)v->{});
        values.put("settings_send_v1",(Function<Object,Boolean>)v->true);
        values.put("sort_description_v1",(Function<Object,Object>)v->null);
        values.put("sort_request_v1",(Function<Object,Boolean>)v->true);
        values.put("transfer_description_v1",(Function<Object,Object>)v->null);
        values.put("transfer_request_v2",(Function<Object,Boolean>)v->true);
        values.put("transfer_request_v1",(Function<Object,Boolean>)v->true);
        values.put("refill_available_v1",(BooleanSupplier)()->true);
        values.put("refill_preferences_v1",(BiConsumer<Object,Object>)(a,b)->{});
        values.put("recipe_fill_preview_v1",(Function<Object,Object>)v->-1);
        values.put("recipe_fill_availability_v1",(Function<Object,Object>)v->null);
        values.put("recipe_fill_request_v1",(Function<Object,Boolean>)v->false);
        AtomicInteger supplied=new AtomicInteger();
        queue.add(new InterModComms.IMCMessage("untrusted","evileye_client","settings_send_v1",()->{fail("untrusted supplier evaluated");return null;}));
        queue.add(new InterModComms.IMCMessage("evileye_tweaks","evileye_client","settings_send_v1",()->42));
        values.forEach((method,value)->queue.add(new InterModComms.IMCMessage("evileye_tweaks","evileye_client",method,()->{supplied.incrementAndGet();return value;})));
        TweaksBridge.process(null);
        assertEquals(values.size(),supplied.get());assertTrue(queue.isEmpty());
        assertTrue(EquipmentTweaksBridge.requestOpen());
        String[][] targets={{"equipment_menu_description_v1","EquipmentTweaksBridge","description"},{"equipment_open_v1","EquipmentTweaksBridge","open"},
            {"equipment_visibility_v1","EquipmentTweaksBridge","visibility"},{"settings_send_v1","TweaksSettingsBridge","send"},
            {"sort_description_v1","SortTweaksBridge","describe"},{"sort_request_v1","SortTweaksBridge","request"},
            {"transfer_description_v1","TransferTweaksBridge","describe"},{"transfer_request_v1","TransferTweaksBridge","request"},
            {"transfer_request_v2","TransferTweaksBridge","requestV2"},
            {"refill_available_v1","RefillTweaksBridge","available"},{"refill_preferences_v1","RefillTweaksBridge","preferences"},
            {"recipe_fill_preview_v1","RecipeFillTweaksBridge","preview"},{"recipe_fill_availability_v1","RecipeFillTweaksBridge","availability"},
            {"recipe_fill_request_v1","RecipeFillTweaksBridge","request"}};
        for(var target:targets){var f=Class.forName(getClass().getPackageName()+"."+target[1]).getDeclaredField(target[2]);f.setAccessible(true);assertSame(values.get(target[0]),f.get(null),target[0]);}
        TweaksBridge.process(null);assertEquals(values.size(),supplied.get());
        queues.remove("evileye_client");
    }
    @Test void onlyOneLifecycleConsumerIsRegistered() throws Exception {
        String bootstrap=java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/io/github/dirtyredz/evileyeclient/ClientBootstrap.java"));
        assertEquals(1,bootstrap.split("addListener\\(InterModProcessEvent.class",-1).length-1);
    }
}
