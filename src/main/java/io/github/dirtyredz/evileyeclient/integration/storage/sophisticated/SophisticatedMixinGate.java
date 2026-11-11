package io.github.dirtyredz.evileyeclient.integration.storage.sophisticated;

import io.github.dirtyredz.evileyeclient.integration.OptionalClientMixinGate;

/**
 * Applies the Sophisticated Core seams (the Backpack tab host's hooks and the tab accessors) only on the physical
 * client and only with Sophisticated Core installed, so the mod still loads without it. The seams act only on
 * {@code BackpackPanelHost} screens; every native Sophisticated screen keeps its own behaviour.
 */
public final class SophisticatedMixinGate extends OptionalClientMixinGate {
    public SophisticatedMixinGate() {
        super("sophisticatedcore");
    }
}
