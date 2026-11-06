package io.github.dirtyredz.evileyeclient.integration.tweaks;

import io.github.dirtyredz.evileyeclient.inventory.equipment.EquipmentScreen;
import io.github.dirtyredz.evileyeclient.inventory.equipment.navigation.EquipmentPanel;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.neoforged.fml.InterModComms;
import net.neoforged.fml.ModList;
import net.neoforged.fml.event.lifecycle.InterModEnqueueEvent;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * The equipment hand-off with Evil Eye Tweaks (contract version 1; Tweaks' {@code integration/client/EquipmentClientBridge}).
 * Tweaks owns the menu, its payloads and the opening; this mod owns presentation. Sent: the screen factory. Received:
 * the menu description function, the opening request and the visibility sender. Neither mod compiles against the
 * other. Until all three arrive (no Tweaks, or an older one) the panel is unavailable and Curios keeps its own screen.
 */
public final class EquipmentTweaksBridge {
    public static final String SCREEN_FACTORY = "equipment_screen_v1";
    public static final String DESCRIPTION = "equipment_menu_description_v1";
    public static final String OPEN = "equipment_open_v1";
    public static final String VISIBILITY = "equipment_visibility_v1";

    private static volatile Function<AbstractContainerMenu, CompoundTag> description;
    private static volatile BooleanSupplier open;
    private static volatile Consumer<CompoundTag> visibility;

    private EquipmentTweaksBridge() {
    }

    public static void enqueue(InterModEnqueueEvent event) {
        if (!ModList.get().isLoaded(TweaksBridge.TWEAKS)) {
            return;
        }
        EquipmentPanel.useOpener(new TweaksPanelOpener());
        Function<AbstractContainerMenu, Screen> factory = EquipmentScreen::create;
        InterModComms.sendTo(TweaksBridge.TWEAKS, SCREEN_FACTORY, () -> factory);
    }

    /** Takes one of Tweaks' equipment messages ({@link TweaksBridge#process} dispatches); false when it is not one or the payload has the wrong type. */
    @SuppressWarnings("unchecked")
    static boolean accept(String method, Object value) {
        return switch (method) {
            case DESCRIPTION -> value instanceof Function<?, ?> f && set(() -> description = (Function<AbstractContainerMenu, CompoundTag>) f);
            case OPEN -> value instanceof BooleanSupplier s && set(() -> open = s);
            case VISIBILITY -> value instanceof Consumer<?> c && set(() -> visibility = (Consumer<CompoundTag>) c);
            default -> false;
        };
    }

    private static boolean set(Runnable assignment) {
        assignment.run();
        return true;
    }

    /** True when Tweaks registered the whole contract. */
    public static boolean available() {
        return description != null && open != null && visibility != null;
    }

    /** Asks Tweaks to open the menu; true when the request went out (the server negotiated it). */
    public static boolean requestOpen() {
        BooleanSupplier supplier = open;
        return available() && supplier.getAsBoolean();
    }

    /** The presentation description of {@code menu}, or {@code null}. */
    public static CompoundTag describe(AbstractContainerMenu menu) {
        Function<AbstractContainerMenu, CompoundTag> function = description;
        return function == null ? null : function.apply(menu);
    }

    public static void sendVisibility(CompoundTag request) {
        Consumer<CompoundTag> sender = visibility;
        if (sender != null) {
            sender.accept(request);
        }
    }
}
