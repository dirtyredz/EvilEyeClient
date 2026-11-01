package io.github.dirtyredz.evileyeclient.inventory.gestures.mixin;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Private access to the container screen's slot lookup, click path and vanilla right-button spread state. */
@Mixin(AbstractContainerScreen.class)
public interface AbstractContainerScreenAccess {
    /** The slot at a mouse position (vanilla's own lookup; {@code hoveredSlot} only updates at render time). */
    @Invoker("findSlot")
    Slot evileye$findSlot(double mouseX, double mouseY);

    /** Vanilla's click path; the creative screen overrides it, so gestures go through here. */
    @Invoker("slotClicked")
    void evileye$slotClicked(Slot slot, int slotId, int button, ClickType type);

    @Accessor("isQuickCrafting")
    boolean evileye$isQuickCrafting();

    @Accessor("isQuickCrafting")
    void evileye$setQuickCrafting(boolean value);

    @Accessor("quickCraftingButton")
    int evileye$quickCraftingButton();

    @Accessor("skipNextRelease")
    void evileye$setSkipNextRelease(boolean value);
}
