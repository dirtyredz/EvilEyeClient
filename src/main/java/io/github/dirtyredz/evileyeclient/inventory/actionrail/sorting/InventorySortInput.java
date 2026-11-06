package io.github.dirtyredz.evileyeclient.inventory.actionrail.sorting;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.dirtyredz.evileyeclient.config.ClientConfig;
import io.github.dirtyredz.evileyeclient.integration.tweaks.SortTweaksBridge;
import io.github.dirtyredz.evileyeclient.inventory.equipment.EquipmentView;
import io.github.dirtyredz.evileyeclient.inventory.gestures.mixin.AbstractContainerScreenAccess;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.common.NeoForge;
import java.util.*;

/** Dispatches only after viewer handlers; consumes only a negotiated successful submission. */
public final class InventorySortInput {
    private static final KeyMapping SORT = new KeyMapping("key.evileye_client.sort", KeyConflictContext.GUI,
            InputConstants.Type.MOUSE, 2, "key.categories.inventory");
    private InventorySortInput() { }
    public static void register(IEventBus bus) {
        bus.addListener(RegisterKeyMappingsEvent.class, event -> event.register(SORT));
        bus.addListener(net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent.class, event ->
                event.registerReloadListener((net.minecraft.server.packs.resources.ResourceManagerReloadListener) manager -> CreativeOrderCache.invalidate()));
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, false, ScreenEvent.MouseButtonPressed.Pre.class, event -> {
            if (SORT.isActiveAndMatches(InputConstants.Type.MOUSE.getOrCreate(event.getButton()))
                    && sort(event.getScreen(),event.getMouseX(),event.getMouseY())) event.setCanceled(true);
        });
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, false, ScreenEvent.KeyPressed.Pre.class, event -> {
            if (!SORT.isActiveAndMatches(InputConstants.getKey(event.getKeyCode(),event.getScanCode()))) return;
            var client=Minecraft.getInstance();
            double x=client.mouseHandler.xpos()*client.getWindow().getGuiScaledWidth()/client.getWindow().getScreenWidth();
            double y=client.mouseHandler.ypos()*client.getWindow().getGuiScaledHeight()/client.getWindow().getScreenHeight();
            if(sort(event.getScreen(),x,y)) event.setCanceled(true);
        });
    }
    private static boolean sort(Screen current,double x,double y) {
        return sort(current, x, y, false, true);
    }
    /** Same submission as the key action; storage first, otherwise main inventory. */
    public static boolean railSort(Screen screen, boolean submit) {
        return sort(screen, 0, 0, true, submit);
    }
    private static boolean sort(Screen current,double x,double y, boolean rail, boolean submit) {
        var client=Minecraft.getInstance();
        if (!ClientConfig.sorting() || client.player==null || !(current instanceof AbstractContainerScreen<?> screen)) return false;
        if (ClientConfig.deniedTransferScreens().stream().anyMatch(p -> p.equals(screen.getClass().getName())
                || p.endsWith(".*") && screen.getClass().getName().startsWith(p.substring(0,p.length()-1)))) return false;
        boolean creative=screen instanceof CreativeModeInventoryScreen;
        if (creative && !((CreativeModeInventoryScreen)screen).isInventoryOpen()) return false;
        var menu=creative?client.player.inventoryMenu:client.player.containerMenu;
        if (!creative && screen.getMenu()!=menu || !menu.getCarried().isEmpty() || !screen.getMenu().getCarried().isEmpty()) return false;
        var access=(AbstractContainerScreenAccess)screen;
        if(access.evileye$isQuickCrafting()) return false;
        var hover=access.evileye$findSlot(x,y);
        var view=EquipmentView.of(screen);
        if (view != null && view.modal()) return false;
        if(!rail && (hover==null || !hover.isActive() || view!=null && !view.interactable(hover))) return false;
        CompoundTag description=SortTweaksBridge.describe(menu);
        if(description==null) return false;
        // Vanilla creative survival wrappers use the authoritative inventory-menu index as container slot.
        int index=hover == null ? -1 : creative?hover.getContainerSlot():hover.index;
        boolean main=rail ? description.getIntArray("Storage").length == 0 : creative ? hover.container==client.player.getInventory() && index>=9 && index<=44
                : hover.container==client.player.getInventory() && hover.getContainerSlot()>=0 && hover.getContainerSlot()<36;
        int[] indices=description.getIntArray(main?"Main":"Storage");
        if(indices.length==0 || !rail && !main && Arrays.stream(indices).noneMatch(i->i==index)) return false;
        if (!submit) return true;
        CreativeOrderCache.refresh();
        var order=new ArrayList<Integer>(); var facts=new HashMap<Integer,SortOrder.Facts>();
        for(int i:indices) {
            if(i<0 || i>=menu.slots.size()) return false;
            order.add(i); facts.put(i,CreativeOrderCache.facts(menu.getSlot(i).getItem()));
        }
        var comparator=new SortOrder(Locale.forLanguageTag(client.getLanguageManager().getSelected().replace('_','-')),ComponentOrder::compare);
        order.sort((a,b)->comparator.compare(facts.get(a),facts.get(b)));
        CompoundTag action=new CompoundTag(); action.putBoolean("Main",main); action.putIntArray("Order",order);
        return SortTweaksBridge.send(menu, action);
    }
}
