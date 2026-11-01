package io.github.dirtyredz.evileyeclient.screens.controls.mixin;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.options.controls.KeyBindsList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Reads which binding a vanilla Key Binds row edits. */
@Mixin(KeyBindsList.KeyEntry.class)
public interface KeyEntryAccessor {
    @Accessor("key")
    KeyMapping evileye_client$getKey();
}
