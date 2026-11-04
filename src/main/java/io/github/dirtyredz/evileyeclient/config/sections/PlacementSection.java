package io.github.dirtyredz.evileyeclient.config.sections;

import io.github.dirtyredz.evileyeclient.placement.PlacementSettings;
import net.neoforged.neoforge.common.ModConfigSpec;
import java.util.List;

public final class PlacementSection {
    private final ModConfigSpec.BooleanValue reach, fast, bypass;
    private final ModConfigSpec.ConfigValue<List<? extends String>> normal;

    public PlacementSection(ModConfigSpec.Builder builder) {
        builder.comment("Client placement assistance; the server still checks every interaction.").push("placement");
        reach = builder.comment("Place beyond the block underfoot when looking down into empty space.")
                .define("allowReachAroundPlacement", true);
        fast = builder.comment("Initially enable continuous rows and columns after two adjacent placements or creative breaks. The key toggles this for the current application session.")
                .define("allowFastPlacement", true);
        bypass = builder.comment("Temporarily request sneaking for assisted placement to bypass block interactions. Off preserves chests and gates.")
                .define("bypassUseBlock", false);
        normal = builder.comment("Exact namespace:block IDs that keep ordinary placement; tags, wildcards and negation are not supported.")
                .defineListAllowEmpty("normalPlacementBlocks", PlacementSettings.DEFAULT.normalPlacementBlocks(), PlacementSettings::validBlockId);
        builder.pop();
    }

    public PlacementSettings read() { return new PlacementSettings(reach.get(), fast.get(), bypass.get(), List.copyOf(normal.get())); }
}
