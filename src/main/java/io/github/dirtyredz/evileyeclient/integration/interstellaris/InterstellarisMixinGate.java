package io.github.dirtyredz.evileyeclient.integration.interstellaris;

import io.github.dirtyredz.evileyeclient.integration.OptionalClientMixinGate;

/** Applies the optional ship camera guard only on the physical client with Interstellaris installed. */
public final class InterstellarisMixinGate extends OptionalClientMixinGate {
    public InterstellarisMixinGate() {
        super("interstellaris");
    }
}
