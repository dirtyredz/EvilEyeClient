package io.github.dirtyredz.evileyeclient.config.sections;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Client preference for server-owned refill. The pack disables the upstream refill to prevent competition. */
public final class RefillSection {
    private final ModConfigSpec.BooleanValue enabled;

    public RefillSection(ModConfigSpec.Builder builder) {
        builder.push("refill");
        enabled = builder.comment("Refill consumed main/offhand stacks and swap near-break tools through compatible Tweaks.",
                "Enable only when another inventory mod is not already refilling these hands. Suspended in every GUI.")
                .define("enabled", true);
        builder.pop();
    }

    public boolean enabled() { return enabled.get(); }
}
