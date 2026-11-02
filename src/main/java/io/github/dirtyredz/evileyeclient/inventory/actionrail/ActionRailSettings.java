package io.github.dirtyredz.evileyeclient.inventory.actionrail;

public record ActionRailSettings(boolean enabled, Side side, int offsetX, int offsetY) {
    public enum Side { RIGHT, LEFT }
    public static final ActionRailSettings DEFAULT = new ActionRailSettings(true, Side.RIGHT, 0, 0);
}
