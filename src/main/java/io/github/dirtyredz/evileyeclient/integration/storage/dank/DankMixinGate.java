package io.github.dirtyredz.evileyeclient.integration.storage.dank;

import io.github.dirtyredz.evileyeclient.integration.OptionalClientMixinGate;

/** Applies the optional Dank sync fix only on the physical client with Dank installed. */
public final class DankMixinGate extends OptionalClientMixinGate {
    public DankMixinGate() {
        super("dankstorage");
    }
}
