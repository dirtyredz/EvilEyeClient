package io.github.dirtyredz.evileyeclient.integration.storage.sophisticated.mixin;

import net.minecraft.client.gui.GuiGraphics;
import net.p3pp3rf1y.sophisticatedcore.client.gui.StorageScreenBase;
import net.p3pp3rf1y.sophisticatedcore.client.gui.controls.ToggleButton;
import net.p3pp3rf1y.sophisticatedcore.client.gui.controls.WidgetBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.Set;

/**
 * What the Backpack tab's host reads from its own {@link StorageScreenBase} state: the native upgrade enable switches
 * (placed in the panel's dock), the modal overlay (Escape and the wheel go to it first) and the native upgrade-slot
 * draw (installation and upgrade-tab slots, with hover and disabled overlays), called after the host draws the open tab.
 */
@Mixin(value = StorageScreenBase.class, remap = false)
public interface StorageScreenBaseAccess {
    @Accessor("upgradeSwitches")
    Set<ToggleButton<Boolean>> evileye$upgradeSwitches();

    @Accessor("modalOverlay")
    WidgetBase evileye$modalOverlay();

    @Invoker("renderUpgradeSlots")
    void evileye$renderUpgradeSlots(GuiGraphics graphics, int mouseX, int mouseY);
}
