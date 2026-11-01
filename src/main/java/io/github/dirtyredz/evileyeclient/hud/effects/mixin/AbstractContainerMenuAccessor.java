package io.github.dirtyredz.evileyeclient.hud.effects.mixin;

import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Reads a menu's type without {@code getType()}'s exception for typeless menus (the player inventory). */
@Mixin(AbstractContainerMenu.class)
public interface AbstractContainerMenuAccessor {
    @Accessor("menuType")
    MenuType<?> evileye_client$menuType();
}
