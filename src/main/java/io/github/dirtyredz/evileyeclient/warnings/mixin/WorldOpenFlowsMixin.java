package io.github.dirtyredz.evileyeclient.warnings.mixin;

import io.github.dirtyredz.evileyeclient.config.ClientConfig;
import net.minecraft.client.gui.screens.worldselection.WorldOpenFlows;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * The two world-flow prompts for experimental settings, suppressed as presentation only:
 *
 * <ul>
 *   <li>creating a world: the "experimental settings" confirmation is skipped through the method's own
 *       {@code skipWarnings} argument; the world's lifecycle value is left alone (Yeetus Experimentus
 *       replaced it with "stable");</li>
 *   <li>opening a world: the "experimental settings, make a backup?" prompt is skipped by treating the
 *       stored lifecycle check as passed. The world's saved data, including NeoForge's
 *       confirmed-warning flag, is not touched.</li>
 * </ul>
 */
@Mixin(WorldOpenFlows.class)
abstract class WorldOpenFlowsMixin {
    @ModifyVariable(method = "confirmWorldCreation", at = @At("HEAD"), argsOnly = true)
    private static boolean evileye_client$skipCreationWarning(boolean skipWarnings) {
        return skipWarnings || ClientConfig.warnings().suppressExperimentalWarnings();
    }

    /** The second boolean local is "the world-generation lifecycle is not stable". */
    @ModifyVariable(method = "openWorldCheckWorldStemCompatibility", at = @At("STORE"), ordinal = 1)
    private boolean evileye_client$skipOpeningWarning(boolean experimental) {
        return experimental && !ClientConfig.warnings().suppressExperimentalWarnings();
    }
}
