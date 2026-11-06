package io.github.dirtyredz.evileyeclient.config.sections;

import io.github.dirtyredz.evileyeclient.inventory.equipment.navigation.EquipmentSettings;
import net.neoforged.neoforge.common.ModConfigSpec;

/** {@code [equipment]}: the combined equipment panel. */
public final class EquipmentSection {
    private final ModConfigSpec.BooleanValue enabled;

    public EquipmentSection(ModConfigSpec.Builder builder) {
        builder.comment("The equipment panel: curios, armour, cosmetic armour and inventory in one screen.").push("equipment");
        enabled = builder.comment("Open the equipment panel with the Curios key (G) and the inventory's Curios button when the",
                        "server runs a compatible Evil Eye Tweaks. Off keeps the stock Curios screen.")
                .define("enabled", EquipmentSettings.DEFAULT.enabled());
        builder.pop();
    }

    public EquipmentSettings read() {
        return new EquipmentSettings(enabled.get());
    }
}
