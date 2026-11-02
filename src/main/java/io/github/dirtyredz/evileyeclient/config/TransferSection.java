package io.github.dirtyredz.evileyeclient.config;

import net.neoforged.neoforge.common.ModConfigSpec;
import java.util.List;

final class TransferSection {
    private final ModConfigSpec.BooleanValue enabled;
    private final ModConfigSpec.ConfigValue<List<? extends String>> deniedScreens;
    TransferSection(ModConfigSpec.Builder builder) {
        builder.push("transfer");
        enabled = builder.comment("Show two move-all controls on server-validated physical storage menus. Disable other mods' move-all buttons before enabling.").define("enabled", true);
        deniedScreens = builder.defineListAllowEmpty("deniedScreens", List.of("appeng.client.gui.*", "com.simibubi.create.*"),
                () -> "example.Screen", value -> value instanceof String text && !text.isBlank());
        builder.pop();
    }
    boolean enabled() { return enabled.get(); }
    List<String> deniedScreens() { return List.copyOf(deniedScreens.get()); }
}
