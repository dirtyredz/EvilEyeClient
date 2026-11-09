package io.github.dirtyredz.evileyeclient.integration.storage.sophisticated.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import io.github.dirtyredz.evileyeclient.integration.storage.sophisticated.panel.BackpackSettingsPanelHost;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.p3pp3rf1y.sophisticatedcore.client.gui.SettingsScreen;
import net.p3pp3rf1y.sophisticatedcore.client.gui.TemplatePersistanceControl;
import net.p3pp3rf1y.sophisticatedcore.settings.StorageSettingsTabControlBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Only the embedded host owns scrolling and draws controls after its frame. */
@Mixin(value = SettingsScreen.class, remap = false)
public abstract class SettingsScreenMixin {
    @WrapWithCondition(method = "render", at = @At(value = "INVOKE",
            target = "Lnet/p3pp3rf1y/sophisticatedcore/settings/StorageSettingsTabControlBase;renderTooltip(Lnet/minecraft/client/gui/screens/Screen;Lnet/minecraft/client/gui/GuiGraphics;II)V"))
    private boolean evileye$clippedTooltip(StorageSettingsTabControlBase control,
            Screen screen, GuiGraphics g, int x, int y) {
        return !((Object) this instanceof BackpackSettingsPanelHost host) || host.settingsDockContains(x, y);
    }

    @Inject(method = "updateInventoryScrollPanel", at = @At("HEAD"), cancellable = true)
    private void evileye$scroll(CallbackInfo ci) {
        if ((Object) this instanceof BackpackSettingsPanelHost) ci.cancel();
    }

    @WrapWithCondition(method = "render", at = @At(value = "INVOKE",
            target = "Lnet/p3pp3rf1y/sophisticatedcore/settings/StorageSettingsTabControlBase;render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V"))
    private boolean evileye$tabs(StorageSettingsTabControlBase control, GuiGraphics g, int x, int y, float tick) {
        return !((Object) this instanceof BackpackSettingsPanelHost);
    }

    @WrapWithCondition(method = "render", at = @At(value = "INVOKE",
            target = "Lnet/p3pp3rf1y/sophisticatedcore/client/gui/TemplatePersistanceControl;render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V"))
    private boolean evileye$templates(TemplatePersistanceControl control, GuiGraphics g, int x, int y, float tick) {
        return !((Object) this instanceof BackpackSettingsPanelHost);
    }
}
