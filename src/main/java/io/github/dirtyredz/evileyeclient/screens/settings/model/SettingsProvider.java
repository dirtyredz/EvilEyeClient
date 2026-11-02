package io.github.dirtyredz.evileyeclient.screens.settings.model;

import io.github.dirtyredz.evileyeclient.screens.settings.catalog.SettingDescriptor;
import java.util.*;
import java.util.function.Consumer;

public interface SettingsProvider {
    record Snapshot(long revision, Map<String, Object> values, Map<String, Object> effective, boolean editable, String reason) {}
    record Result(String status, String message, Snapshot snapshot) {
        public boolean success() { return status.equals("success"); }
    }
    String id();
    List<SettingDescriptor> catalog();
    Snapshot snapshot();
    void commit(long revision, Map<String, Object> patch, Consumer<Result> completion);
}

