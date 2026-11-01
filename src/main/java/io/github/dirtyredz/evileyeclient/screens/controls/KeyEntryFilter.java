package io.github.dirtyredz.evileyeclient.screens.controls;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Decides which rows the Key Binds list shows, and in what order, from a cached record snapshot. */
public final class KeyEntryFilter {
    private KeyEntryFilter() {
    }

    /** What the toggles ask for. */
    public record Options(boolean unboundOnly, boolean conflictsOnly, SortOrder sort) {
        public static final Options DEFAULT = new Options(false, false, SortOrder.NONE);
    }

    /**
     * One visible row. For a key row {@code index} is the record index. For a header it is the index of the
     * first record of the category group, which is how the screen finds the vanilla header entry.
     */
    public record Row(boolean header, int index) {
    }

    public static List<Row> filter(List<KeyRecord> records, KeySearchQuery query, Options options) {
        List<Integer> matching = new ArrayList<>();
        boolean[] shown = new boolean[records.size()];
        for (int i = 0; i < records.size(); i++) {
            KeyRecord record = records.get(i);
            if (options.unboundOnly() && !record.unbound()) {
                continue;
            }
            if (options.conflictsOnly() && !record.conflicting()) {
                continue;
            }
            if (query.matches(record)) {
                matching.add(i);
                shown[i] = true;
            }
        }

        List<Row> rows = new ArrayList<>(matching.size() + 8);
        if (options.sort() == SortOrder.NONE) {
            int groupStart = -1;
            String lastCategory = null;
            int groupFirst = 0;
            for (int i = 0; i < records.size(); i++) {
                if (!records.get(i).category().equals(lastCategory)) {
                    lastCategory = records.get(i).category();
                    groupFirst = i;
                }
                if (shown[i]) {
                    if (groupStart != groupFirst) {
                        rows.add(new Row(true, groupFirst));
                        groupStart = groupFirst;
                    }
                    rows.add(new Row(false, i));
                }
            }
            return rows;
        }

        Comparator<Integer> byName = Comparator.comparing(i -> records.get(i).name(), String.CASE_INSENSITIVE_ORDER);
        matching.sort(options.sort() == SortOrder.A_Z ? byName : byName.reversed());
        for (int i : matching) {
            rows.add(new Row(false, i));
        }
        return rows;
    }
}
