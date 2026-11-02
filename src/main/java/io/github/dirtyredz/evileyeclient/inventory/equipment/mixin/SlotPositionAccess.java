package io.github.dirtyredz.evileyeclient.inventory.equipment.mixin;

import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Client-only write access to a slot's drawn position (final in vanilla). The equipment panel places the menu's
 * slots itself and moves curio slots outside the viewport off the panel; menu indices never change.
 */
@Mixin(Slot.class)
public interface SlotPositionAccess {
    @Mutable
    @Accessor("x")
    void evileye$setX(int x);

    @Mutable
    @Accessor("y")
    void evileye$setY(int y);
}
