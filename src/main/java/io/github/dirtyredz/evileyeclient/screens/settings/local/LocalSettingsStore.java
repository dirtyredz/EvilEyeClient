package io.github.dirtyredz.evileyeclient.screens.settings.local;

import io.github.dirtyredz.evileyeclient.screens.settings.catalog.*;
import io.github.dirtyredz.evileyeclient.screens.settings.model.*;
import net.neoforged.neoforge.common.ModConfigSpec;
import java.util.*;
import java.util.function.Consumer;

/** Validate the entire batch before setting anything; save once using NeoForge's reload event. */
public final class LocalSettingsStore implements SettingsProvider {
    private final ModConfigSpec spec;
    private final Runnable save;
    private final Map<String, ModConfigSpec.ConfigValue<?>> values;
    private final List<SettingDescriptor> catalog;
    private Map<String, Object> observed = Map.of();
    private long revision;
    private boolean persistenceUncertain;
    private boolean registeredFile;
    public LocalSettingsStore(ModConfigSpec spec) {
        this(spec, spec::save);
        registeredFile=true;
    }
    LocalSettingsStore(ModConfigSpec spec, Runnable save) {
        this.spec = spec; this.save = save; values = SpecCatalog.values(spec); catalog = SpecCatalog.discover(spec);
    }
    public String id() { return "evileye_client"; }
    public List<SettingDescriptor> catalog() { return catalog; }
    public Snapshot snapshot() {
        Map<String, Object> stored = new LinkedHashMap<>(), effective = new LinkedHashMap<>();
        values.forEach((path, value) -> {
            stored.put(path, SpecCatalog.portable(spec.isLoaded() ? value.getRaw() : value.getDefault()));
            effective.put(path, SpecCatalog.portable(spec.isLoaded() ? value.get() : value.getDefault()));
        });
        if (!stored.equals(observed)) { observed = Map.copyOf(stored); revision++; }
        return new Snapshot(revision, observed, Map.copyOf(effective), spec.isLoaded()&&!persistenceUncertain,
                persistenceUncertain?"Stored state uncertain after disk failure; reopen after repairing the config":spec.isLoaded()?"":"Config not loaded");
    }
    @SuppressWarnings({"unchecked", "rawtypes"})
    private void set(String path, Object value) {
        ModConfigSpec.ConfigValue configValue = values.get(path);
        configValue.set(SpecCatalog.nativeValue(value, configValue.getDefault()));
    }
    public void commit(long expected, Map<String, Object> patch, Consumer<Result> completion) {
        Snapshot before = snapshot();
        String status = "success", message = "Saved";
        if (!before.editable()) { status = "unavailable"; message = before.reason(); }
        else if (expected != before.revision()) { status = "conflict"; message = "Changed externally; review drafts"; }
        else {
            for (var entry : patch.entrySet()) {
                var descriptor = catalog.stream().filter(s -> s.path().equals(entry.getKey())).findFirst();
                if (descriptor.isEmpty() || !SettingsValidation.error(descriptor.get(), entry.getValue()).isEmpty()) {
                    status = "invalid"; message = "Invalid value: " + entry.getKey(); break;
                }
            }
            if (status.equals("success") && !patch.isEmpty()) {
                try { patch.forEach(this::set); save.run(); }
                catch (RuntimeException ex) {
                    patch.keySet().forEach(key -> set(key, before.values().get(key)));
                    try { save.run(); } catch (RuntimeException rollback) { ex.addSuppressed(rollback); reconcileDisk(); }
                    status = "failure"; message = "Save failed: " + ex.getMessage();
                }
            }
        }
        completion.accept(new Result(status, message, snapshot()));
    }
    private void reconcileDisk() {
        persistenceUncertain=true;
        if(!registeredFile)return;
        try {
            var path=net.neoforged.fml.loading.FMLPaths.CONFIGDIR.get().resolve("evileye_client-client.toml");
            if(!java.nio.file.Files.isRegularFile(path))return;
            try(var disk=com.electronwill.nightconfig.core.file.CommentedFileConfig.of(path)){
                disk.load();
                Map<String,Object> actual=new LinkedHashMap<>();
                values.forEach((key,value)->actual.put(key,SpecCatalog.portable(read(value,disk))));
                if(catalog.stream().anyMatch(s->!SettingsValidation.error(s,actual.get(s.path())).isEmpty()))return;
                actual.forEach(this::set);spec.afterReload();
                if(spec==io.github.dirtyredz.evileyeclient.config.ClientConfig.SPEC)
                    io.github.dirtyredz.evileyeclient.config.ClientConfig.reload();
                persistenceUncertain=false;
            }
        }catch(RuntimeException ignored){/* Failure remains explicit and read-only. */}
    }
    private static <T> T read(ModConfigSpec.ConfigValue<T> value,com.electronwill.nightconfig.core.Config data){
        return value.getRaw(data,value.getPath(),value::getDefault);
    }
}
