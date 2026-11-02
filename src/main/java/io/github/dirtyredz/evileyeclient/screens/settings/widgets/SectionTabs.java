package io.github.dirtyredz.evileyeclient.screens.settings.widgets;
import io.github.dirtyredz.evileyeclient.screens.settings.model.SettingsSession;
import java.util.List;
public final class SectionTabs {
    private SectionTabs() {}
    public static List<String> sections(SettingsSession.State state) {
        return state == null ? List.of() : state.provider.catalog().stream().map(s->s.section()).distinct().toList();
    }
}

