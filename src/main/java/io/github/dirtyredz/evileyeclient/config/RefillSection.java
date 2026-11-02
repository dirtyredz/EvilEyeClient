package io.github.dirtyredz.evileyeclient.config;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Client preference for server-owned refill. The pack disables the upstream refill to prevent competition. */
final class RefillSection {
    private final ModConfigSpec.BooleanValue enabled;

    RefillSection(ModConfigSpec.Builder builder) {
        builder.push("refill");
        enabled = builder.comment("Refill consumed main/offhand stacks and swap near-break tools through compatible Tweaks.",
                "Enable only when another inventory mod is not already refilling these hands. Suspended in every GUI.")
                .define("enabled", true);
        builder.pop();
    }

    boolean enabled() { return enabled.get(); }
}
