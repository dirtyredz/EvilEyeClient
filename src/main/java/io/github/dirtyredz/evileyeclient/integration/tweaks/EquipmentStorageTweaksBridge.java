package io.github.dirtyredz.evileyeclient.integration.tweaks;

import io.github.dirtyredz.evileyeclient.integration.storage.sophisticated.EmbeddedBackpackScreens;
import io.github.dirtyredz.evileyeclient.inventory.equipment.navigation.EquipmentPanel;
import io.github.dirtyredz.evileyeclient.inventory.equipment.navigation.PanelTransitions;
import io.github.dirtyredz.evileyeclient.inventory.equipment.PanelStorageScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.neoforged.fml.InterModComms;
import net.neoforged.fml.ModList;
import net.neoforged.fml.event.lifecycle.InterModEnqueueEvent;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * The embedded storage tabs' hand-off with Evil Eye Tweaks (storage contract version 1; Tweaks'
 * {@code integration/client/EquipmentStorageClientBridge}). Tweaks owns the storage menus, their payloads and the
 * transitions; this mod owns the screens. Sent: the screen factory and the refusal sink. Received: the description
 * function, the switch request and the availability check. Until all three arrive (no Tweaks, or one older than 0.12.0)
 * embedded storage is unavailable and the storage squares keep opening the native screens. From Tweaks 0.13.0 the same
 * request takes the {@code trash} token (the panel Trash Can, over its own negotiated channel on the Tweaks side); an
 * older Tweaks answers false and the trash button falls back to {@code /trashcan}.
 */
public final class EquipmentStorageTweaksBridge {
    public static final String SCREEN_FACTORY = "equipment_storage_screen_v1";
    public static final String STATUS = "equipment_storage_status_v1";
    public static final String DESCRIPTION = "equipment_storage_description_v1";
    public static final String REQUEST = "equipment_storage_request_v1";
    public static final String AVAILABLE = "equipment_storage_available_v1";

    private static volatile Function<AbstractContainerMenu, CompoundTag> description;
    private static volatile Predicate<String> request;
    private static volatile BooleanSupplier available;

    private EquipmentStorageTweaksBridge() {
    }

    public static void enqueue(InterModEnqueueEvent event) {
        if (!ModList.get().isLoaded(TweaksBridge.TWEAKS)) {
            return;
        }
        EquipmentPanel.useStorage(new EmbeddedStorageTabs());
        Function<AbstractContainerMenu, Screen> factory = EquipmentStorageTweaksBridge::createScreen;
        Consumer<String> status = PanelTransitions.CLIENT::rejected;
        InterModComms.sendTo(TweaksBridge.TWEAKS, SCREEN_FACTORY, () -> factory);
        InterModComms.sendTo(TweaksBridge.TWEAKS, STATUS, () -> status);
    }

    /** Takes one of Tweaks' storage messages ({@link TweaksBridge#process} dispatches); false when it is not one or mistyped. */
    @SuppressWarnings("unchecked")
    static boolean accept(String method, Object value) {
        return switch (method) {
            case DESCRIPTION -> value instanceof Function<?, ?> f && set(() -> description = (Function<AbstractContainerMenu, CompoundTag>) f);
            case REQUEST -> value instanceof Predicate<?> p && set(() -> request = (Predicate<String>) p);
            case AVAILABLE -> value instanceof BooleanSupplier s && set(() -> available = s);
            default -> false;
        };
    }

    private static boolean set(Runnable assignment) {
        assignment.run();
        return true;
    }

    /** True when Tweaks registered the whole contract and this connection negotiated embedded storage. */
    public static boolean available() {
        BooleanSupplier supplier = available;
        return description != null && request != null && supplier != null && supplier.getAsBoolean();
    }

    /** Asks the server to switch the open panel menu to {@code target}; true when the request went out. */
    public static boolean request(String target) {
        Predicate<String> sender = request;
        return available() && sender.test(target);
    }

    /** The storage description of {@code menu} ({@code {Protocol, Kind, Session, Container, Capacity, Locked}}), or null. */
    private static CompoundTag describe(AbstractContainerMenu menu) {
        Function<AbstractContainerMenu, CompoundTag> function = description;
        return function == null ? null : function.apply(menu);
    }

    /** The screen for an embedded storage menu, by the kind Tweaks describes; null when this client cannot show it. */
    private static Screen createScreen(AbstractContainerMenu menu) {
        CompoundTag tag = describe(menu);
        if (tag == null) {
            return null;
        }
        return switch (tag.getString("Kind")) {
            case "backpack" -> ModList.get().isLoaded(EmbeddedBackpackScreens.MOD_ID) ? EmbeddedBackpackScreens.create(menu) : null;
            case "ender" -> PanelStorageScreen.create(menu, panelDescription(tag));
            case "trash" -> PanelStorageScreen.trash(menu, panelDescription(tag));
            default -> null;
        };
    }

    /** Decodes the {@code Capacity} and {@code Locked} wire fields; the panel screen never sees the tag. */
    private static PanelStorageScreen.Description panelDescription(CompoundTag tag) {
        return new PanelStorageScreen.Description(tag.getInt("Capacity"), tag.getInt("Locked"));
    }
}
