package io.github.dirtyredz.evileyeclient.options.defaults.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.neoforged.neoforge.client.settings.KeyModifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Replaces a mapping's default key and modifier with the pack's (what "Reset" restores). */
@Mixin(KeyMapping.class)
public interface KeyMappingAccessor {
    @Mutable
    @Accessor("defaultKey")
    void evileye$setDefaultKey(InputConstants.Key key);

    @Accessor(value = "keyModifierDefault", remap = false)
    void evileye$setDefaultModifier(KeyModifier modifier);
}
