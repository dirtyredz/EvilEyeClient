package io.github.dirtyredz.evileyeclient.warnings;

/**
 * @param suppressExperimentalWarnings skip the "experimental settings" confirmations when creating or
 *                                     opening a world (presentation only; the world keeps its lifecycle)
 */
public record WarningSettings(boolean suppressExperimentalWarnings) {
    public static final WarningSettings DEFAULT = new WarningSettings(true);
}
