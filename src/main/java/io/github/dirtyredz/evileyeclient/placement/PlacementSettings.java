package io.github.dirtyredz.evileyeclient.placement;

import java.util.List;

/** Exact block identifiers only; no upstream matcher grammar. */
public record PlacementSettings(boolean reachAround, boolean fastPlacement, boolean bypassUseBlock,
                                List<String> normalPlacementBlocks) {
    public static final PlacementSettings DEFAULT = new PlacementSettings(true, true, false,
            List.of("minecraft:scaffolding"));

    public PlacementSettings {
        normalPlacementBlocks = List.copyOf(normalPlacementBlocks);
        if (!normalPlacementBlocks.stream().allMatch(PlacementSettings::validBlockId)) {
            throw new IllegalArgumentException("Expected exact namespace:block identifiers");
        }
    }

    public static boolean validBlockId(Object value) {
        return value instanceof String id && id.matches("[a-z0-9_.-]+:[a-z0-9/._-]+");
    }

    public boolean excluded(String id) { return normalPlacementBlocks.contains(id); }
}
