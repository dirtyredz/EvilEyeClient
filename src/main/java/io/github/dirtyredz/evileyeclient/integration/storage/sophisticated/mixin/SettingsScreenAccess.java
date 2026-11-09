package io.github.dirtyredz.evileyeclient.integration.storage.sophisticated.mixin;

import net.p3pp3rf1y.sophisticatedcore.client.gui.SettingsScreen;
import net.p3pp3rf1y.sophisticatedcore.client.gui.TemplatePersistanceControl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = SettingsScreen.class, remap = false)
public interface SettingsScreenAccess {
    @Accessor("templatePersistanceControl")
    TemplatePersistanceControl evileye$templates();
}
