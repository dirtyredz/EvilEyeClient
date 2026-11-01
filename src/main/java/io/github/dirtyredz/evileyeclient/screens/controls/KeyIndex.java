package io.github.dirtyredz.evileyeclient.screens.controls;

import io.github.dirtyredz.evileyeclient.screens.controls.mixin.KeyEntryAccessor;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.options.controls.KeyBindsList;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Cached snapshot of the vanilla Key Binds rows: one {@link KeyRecord} per binding plus the vanilla entry
 * objects, so filtering only re-selects entries and never builds a row. Rebuilt when the screen opens or a
 * binding changes.
 */
final class KeyIndex {
    private final List<KeyRecord> records;
    private final List<KeyBindsList.Entry> keyEntries;
    private final Map<Integer, KeyBindsList.Entry> headers;

    private KeyIndex(List<KeyRecord> records, List<KeyBindsList.Entry> keyEntries, Map<Integer, KeyBindsList.Entry> headers) {
        this.records = records;
        this.keyEntries = keyEntries;
        this.headers = headers;
    }

    /** @param original every vanilla row in vanilla order (category headers and key rows) */
    static KeyIndex build(List<KeyBindsList.Entry> original, KeyMapping[] allMappings) {
        List<KeyRecord> records = new ArrayList<>();
        List<KeyBindsList.Entry> keyEntries = new ArrayList<>();
        Map<Integer, KeyBindsList.Entry> headers = new HashMap<>();
        KeyBindsList.Entry pendingHeader = null;
        for (KeyBindsList.Entry entry : original) {
            if (entry instanceof KeyBindsList.KeyEntry && ((Object) entry) instanceof KeyEntryAccessor accessor) {
                KeyMapping mapping = accessor.evileye_client$getKey();
                if (pendingHeader != null) {
                    headers.put(records.size(), pendingHeader);
                    pendingHeader = null;
                }
                records.add(record(mapping, allMappings));
                keyEntries.add(entry);
            } else {
                pendingHeader = entry;
            }
        }
        return new KeyIndex(records, keyEntries, headers);
    }

    private static KeyRecord record(KeyMapping mapping, KeyMapping[] all) {
        boolean unbound = mapping.isUnbound();
        return new KeyRecord(
                mapping.getDisplayName().getString(),
                Component.translatable(mapping.getCategory()).getString(),
                unbound ? "" : mapping.getTranslatedKeyMessage().getString(),
                unbound,
                !unbound && conflicts(mapping, all));
    }

    /** The same rule vanilla uses to paint a row red. */
    private static boolean conflicts(KeyMapping mapping, KeyMapping[] all) {
        for (KeyMapping other : all) {
            if ((other != mapping && mapping.same(other)) || other.hasKeyModifierConflict(mapping)) {
                return true;
            }
        }
        return false;
    }

    List<KeyRecord> records() {
        return records;
    }

    /** Resolves filter rows to the vanilla entries; a header with no entry (merged group) is skipped. */
    List<KeyBindsList.Entry> entriesFor(List<KeyEntryFilter.Row> rows) {
        List<KeyBindsList.Entry> out = new ArrayList<>(rows.size());
        for (KeyEntryFilter.Row row : rows) {
            KeyBindsList.Entry entry = row.header() ? headers.get(row.index()) : keyEntries.get(row.index());
            if (entry != null) {
                out.add(entry);
            }
        }
        return out;
    }
}
