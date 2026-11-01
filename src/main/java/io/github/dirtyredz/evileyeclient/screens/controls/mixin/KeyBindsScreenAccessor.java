package io.github.dirtyredz.evileyeclient.screens.controls.mixin;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.options.controls.KeyBindsList;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Reaches the two private fields the vanilla screen fills in addContents and addFooter. */
@Mixin(KeyBindsScreen.class)
public interface KeyBindsScreenAccessor {
    @Accessor("keyBindsList")
    KeyBindsList evileye_client$getKeyBindsList();

    @Accessor("resetButton")
    void evileye_client$setResetButton(Button button);
}
