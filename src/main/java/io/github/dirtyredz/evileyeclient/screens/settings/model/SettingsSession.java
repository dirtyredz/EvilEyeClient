package io.github.dirtyredz.evileyeclient.screens.settings.model;

import java.util.*;
import io.github.dirtyredz.evileyeclient.screens.settings.catalog.SettingDescriptor;

/** Inert drafts survive external updates and failed commits. Each provider commits independently. */
public final class SettingsSession {
    public static final class State {
        public final SettingsProvider provider;
        public SettingsProvider.Snapshot baseline;
        public final Map<String, Object> draft = new LinkedHashMap<>();
        public final Set<String> conflicts = new HashSet<>();
        public boolean pending;
        public String message = "";
        private long request;
        State(SettingsProvider provider) { this.provider = provider; baseline = provider.snapshot(); }
        public Object value(String path) { return draft.getOrDefault(path, baseline.values().get(path)); }
        public void edit(String path, Object value) {
            if (pending || !baseline.editable()) return;
            if (Objects.equals(value, baseline.values().get(path))) draft.remove(path); else draft.put(path, value);
            conflicts.remove(path);
        }
        public void refresh() { reconcile(provider.snapshot()); }
        private void reconcile(SettingsProvider.Snapshot next) {
            if (next.revision() != baseline.revision()) {
                draft.forEach((key, value) -> {
                    if (!Objects.equals(next.values().get(key), baseline.values().get(key))
                            && !Objects.equals(next.values().get(key), value)) conflicts.add(key);
                });
            }
            baseline = next;
            draft.entrySet().removeIf(e -> Objects.equals(e.getValue(), baseline.values().get(e.getKey())));
        }
        public String error(SettingDescriptor setting) {
            if (conflicts.contains(setting.path())) return "Changed externally: edit again to retry, or Undo";
            return SettingsValidation.error(setting, value(setting.path()));
        }
        public boolean valid() { return provider.catalog().stream().allMatch(s -> error(s).isEmpty()); }
    }
    private final Map<String, State> states = new LinkedHashMap<>();
    private boolean closed;
    public Collection<State> states() { return states.values(); }
    public void add(SettingsProvider provider) { states.putIfAbsent(provider.id(), new State(provider)); }
    public State state(String id) { return states.get(id); }
    public int dirtyCount() { return states.values().stream().mapToInt(s -> s.draft.size()).sum(); }
    public boolean pending() { return states.values().stream().anyMatch(s -> s.pending); }
    public void undo() { states.values().forEach(s -> { if (!s.pending) { s.draft.clear(); s.conflicts.clear(); } }); }
    public void apply() {
        for (State s : states.values()) {
            if (s.pending || s.draft.isEmpty() || !s.baseline.editable() || !s.valid()) continue;
            s.pending = true;
            long request = ++s.request;
            Map<String, Object> patch = Map.copyOf(s.draft);
            s.provider.commit(s.baseline.revision(), patch, result -> {
                if (closed || s.request != request) return;
                s.pending = false;
                s.message = result.message();
                s.reconcile(result.snapshot());
                if (result.success()) { s.draft.clear(); s.conflicts.clear(); }
            });
        }
    }
    public void removeRemote() {
        states.entrySet().removeIf(e -> !e.getKey().equals("evileye_client"));
    }
    public void close() { closed = true; }
}

