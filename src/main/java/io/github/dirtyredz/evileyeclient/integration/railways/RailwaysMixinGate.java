package io.github.dirtyredz.evileyeclient.integration.railways;

import io.github.dirtyredz.evileyeclient.integration.OptionalClientMixinGate;

/** Applies the Controls-screen key-conflict fix only on the physical client with Steam 'n' Rails (modId railways) installed. */
public final class RailwaysMixinGate extends OptionalClientMixinGate {
    public RailwaysMixinGate() {
        super("railways");
    }
}
