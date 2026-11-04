package io.github.dirtyredz.evileyeclient.config.sections;

import net.neoforged.neoforge.common.ModConfigSpec;
import java.util.List;

public final class TransferSection {
    private final ModConfigSpec.BooleanValue enabled;
    private final ModConfigSpec.ConfigValue<List<? extends String>> deniedScreens;
    public TransferSection(ModConfigSpec.Builder builder) {
        builder.push("transfer");
        enabled = builder.comment("Show two move-all controls on server-validated physical storage menus. Disable other mods' move-all buttons before enabling.").define("enabled", true);
        deniedScreens = builder.defineListAllowEmpty("deniedScreens", List.of("appeng.client.gui.*", "com.simibubi.create.*"),
                () -> "example.Screen", value -> value instanceof String text && !text.isBlank());
        builder.pop();
    }
    public boolean enabled() { return enabled.get(); }
    public List<String> deniedScreens() { return List.copyOf(deniedScreens.get()); }
}
