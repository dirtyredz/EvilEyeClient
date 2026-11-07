package io.github.dirtyredz.evileyeclient.integration.storage.sophisticated.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import io.github.dirtyredz.evileyeclient.integration.storage.sophisticated.panel.BackpackPanelHost;
import net.minecraft.client.gui.GuiGraphics;
import net.p3pp3rf1y.sophisticatedcore.client.gui.StorageScreenBase;
import net.p3pp3rf1y.sophisticatedcore.client.gui.UpgradeSettingsTabControl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Scoped seams in Sophisticated Core 1.5.28's {@link StorageScreenBase}, active only for {@link BackpackPanelHost}
 * screens (the equipment panel's Backpack tab). The host keeps the native lifecycle (settings-tab controller, crafting
 * UI part, upgrade-change listener, upgrade switches, tooltips, error overlay) and replaces the geometry; these private
 * steps would draw or catch input where the panel has its own controls, so they are skipped:
 * <ul>
 *   <li>{@code addTransferButtons}: the panel's action rail transfers (both fields stay null, which every reader checks);</li>
 *   <li>{@code updateInventoryScrollPanel}: the panel scrolls its storage grid itself (the field stays null);</li>
 *   <li>{@code initUpgradeInventoryControls}: tank and battery columns are native storage-grid geometry (maps stay empty);</li>
 *   <li>the settings-tab control's draw in {@code render}: it would sit under the panel frame; the host draws it later.</li>
 * </ul>
 * Search and sort are protected hooks the host overrides. Descriptors: docs/upstream-contracts.md.
 */
@Mixin(value = StorageScreenBase.class, remap = false)
public abstract class StorageScreenBaseMixin {
    @Inject(method = "addTransferButtons", at = @At("HEAD"), cancellable = true)
    private void evileye$panelTransfers(CallbackInfo ci) {
        if ((Object) this instanceof BackpackPanelHost) {
            ci.cancel();
        }
    }

    @Inject(method = "updateInventoryScrollPanel", at = @At("HEAD"), cancellable = true)
    private void evileye$panelScroll(CallbackInfo ci) {
        if ((Object) this instanceof BackpackPanelHost) {
            ci.cancel();
        }
    }

    @Inject(method = "initUpgradeInventoryControls", at = @At("HEAD"), cancellable = true)
    private void evileye$noInventoryColumns(CallbackInfo ci) {
        if ((Object) this instanceof BackpackPanelHost) {
            ci.cancel();
        }
    }

    @WrapWithCondition(method = "render", at = @At(value = "INVOKE",
            target = "Lnet/p3pp3rf1y/sophisticatedcore/client/gui/UpgradeSettingsTabControl;render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V"))
    private boolean evileye$tabsAfterFrame(UpgradeSettingsTabControl control, GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        return !((Object) this instanceof BackpackPanelHost);
    }
}
