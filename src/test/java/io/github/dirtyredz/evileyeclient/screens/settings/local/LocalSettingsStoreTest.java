package io.github.dirtyredz.evileyeclient.screens.settings.local;
import com.electronwill.nightconfig.core.CommentedConfig;

import net.neoforged.neoforge.common.ModConfigSpec;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.atomic.*;
import static org.junit.jupiter.api.Assertions.*;
class LocalSettingsStoreTest {
    @TempDir Path directory;
    @Test void wholeBatchValidationOneSaveAndReloadPublication()throws Exception{
        var b=new ModConfigSpec.Builder();var a=b.defineInRange("a",1,0,10);var c=b.defineInRange("c",2,0,10);var spec=b.build();
        var config=CommentedConfig.inMemory();spec.correct(config);spec.acceptConfig(io.github.dirtyredz.evileyeclient.settings.TestConfigs.loaded(config));
        var saves=new AtomicInteger();var effective=new AtomicInteger(a.get());
        var store=new LocalSettingsStore(spec,()->{
            try{Files.writeString(directory.resolve("settings.txt"),a.getRaw()+","+c.getRaw());}
            catch(java.io.IOException ex){throw new IllegalStateException(ex);}
            saves.incrementAndGet();spec.afterReload();effective.set(a.get());
        });
        long revision=store.snapshot().revision();
        store.commit(revision,Map.of("a",5,"c",100),r->assertFalse(r.success()));
        assertEquals(1,a.getRaw());assertEquals(0,saves.get());
        store.commit(revision,Map.of("a",5,"c",6),r->assertTrue(r.success()));
        assertEquals(1,saves.get());assertEquals("5,6",Files.readString(directory.resolve("settings.txt")));assertEquals(5,effective.get());
        store.commit(revision,Map.of("a",7),r->assertEquals("conflict",r.status()));
        assertEquals(5,a.getRaw());
    }
    @Test void persistenceFailureRestoresMemory(){
        var b=new ModConfigSpec.Builder();var a=b.defineInRange("a",1,0,10);var spec=b.build();
        var config=CommentedConfig.inMemory();spec.correct(config);spec.acceptConfig(io.github.dirtyredz.evileyeclient.settings.TestConfigs.loaded(config));
        var store=new LocalSettingsStore(spec,()->{throw new IllegalStateException("disk unavailable");});
        store.commit(store.snapshot().revision(),Map.of("a",5),r->{assertFalse(r.success());assertTrue(r.message().contains("disk unavailable"));});
        assertEquals(1,a.getRaw());
    }
}

