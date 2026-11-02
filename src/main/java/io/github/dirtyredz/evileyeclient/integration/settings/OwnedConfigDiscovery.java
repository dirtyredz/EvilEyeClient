package io.github.dirtyredz.evileyeclient.integration.settings;
import io.github.dirtyredz.evileyeclient.config.ClientConfig;
import io.github.dirtyredz.evileyeclient.screens.settings.local.LocalSettingsStore;
import io.github.dirtyredz.evileyeclient.screens.settings.model.SettingsProvider;
/** Only local CLIENT values are read here. Sibling COMMON values must come from the server. */
public final class OwnedConfigDiscovery {
    private OwnedConfigDiscovery(){}
    public static SettingsProvider local(){return new LocalSettingsStore(ClientConfig.SPEC);}
}

