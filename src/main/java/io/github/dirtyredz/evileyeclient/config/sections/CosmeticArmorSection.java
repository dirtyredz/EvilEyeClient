package io.github.dirtyredz.evileyeclient.config.sections;

import io.github.dirtyredz.evileyeclient.inventory.cosmeticarmor.CosmeticArmorSettings;
import net.neoforged.neoforge.common.ModConfigSpec;

/** {@code [cosmeticArmor]}: how cosmetic armour shows on this client. */
public final class CosmeticArmorSection {
    private final ModConfigSpec.BooleanValue showCosmetics;

    public CosmeticArmorSection(ModConfigSpec.Builder builder) {
        builder.comment("Cosmetic armour display on this client.").push("cosmeticArmor");
        showCosmetics = builder.comment("Draw cosmetic armour over worn armour. Off shows everyone's real equipment",
                        "(\"Show skin\" choices still hide armour). Also switchable in the equipment panel's Visibility editor.")
                .define("showCosmetics", CosmeticArmorSettings.DEFAULT.showCosmetics());
        builder.pop();
    }

    public CosmeticArmorSettings read() {
        return new CosmeticArmorSettings(showCosmetics.get());
    }

    public void setShowCosmetics(boolean value) {
        showCosmetics.set(value);
    }
}
