package io.github.dirtyredz.evileyeclient.inventory.transfer;

import io.github.dirtyredz.evileyeclient.config.ClientConfig;
import io.github.dirtyredz.evileyeclient.integration.tweaks.TransferTweaksBridge;
import io.github.dirtyredz.evileyeclient.inventory.gestures.mixin.AbstractContainerScreenAccess;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/** Adds only owned widgets. Server capability gates visibility; layout never grants a storage operation. */
public final class TransferButtons {
    private record Pair(Button toPlayer, Button toStorage) { }
    private static final Map<Screen, Pair> BUTTONS = new WeakHashMap<>();
    private TransferButtons() { }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(ScreenEvent.Init.Post.class, TransferButtons::init);
        NeoForge.EVENT_BUS.addListener(ScreenEvent.Render.Pre.class, event -> refresh(event.getScreen()));
    }

    private static void init(ScreenEvent.Init.Post event) {
        BUTTONS.remove(event.getScreen());
        if (!(event.getScreen() instanceof AbstractContainerScreen<?> screen) || !ClientConfig.transfers()
                || denied(screen.getClass().getName())) return;
        // Real slots and pre-existing widgets are actionable regions; hide instead of covering any of them.
        List<TransferButtonLayout.Rect> occupied = new ArrayList<>();
        for (var slot : screen.getMenu().slots) {
            if (slot.isActive()) occupied.add(new TransferButtonLayout.Rect(screen.getGuiLeft() + slot.x - 1,
                    screen.getGuiTop() + slot.y - 1, 18, 18));
        }
        for (var child : event.getListenersList()) {
            if (child instanceof AbstractWidget widget) occupied.add(new TransferButtonLayout.Rect(
                    widget.getX(), widget.getY(), widget.getWidth(), widget.getHeight()));
        }
        var layout = TransferButtonLayout.place(new TransferButtonLayout.Rect(screen.getGuiLeft(), screen.getGuiTop(),
                screen.getXSize(), screen.getYSize()), new TransferButtonLayout.Rect(0, 0, screen.width, screen.height),
                screen.getClass().getName(), occupied);
        layout.ifPresent(positions -> {
            Button down = button(positions.toPlayer(), true);
            Button up = button(positions.toStorage(), false);
            event.addListener(down);
            event.addListener(up);
            BUTTONS.put(screen, new Pair(down, up));
            refresh(screen);
        });
    }

    private static Button button(TransferButtonLayout.Rect area, boolean toPlayer) {
        return Button.builder(Component.literal(toPlayer ? "↓" : "↑"), button -> {
            if (Minecraft.getInstance().screen instanceof AbstractContainerScreen<?> current) {
                if (ready(current)) TransferTweaksBridge.send(toPlayer);
                refresh(current);
            }
        }).bounds(area.x(), area.y(), area.width(), area.height())
                .createNarration(message -> Component.translatable(toPlayer
                        ? "evileye_client.transfer.to_player" : "evileye_client.transfer.to_storage"))
                .build();
    }

    private static boolean denied(String screen) {
        return ClientConfig.deniedTransferScreens().stream().anyMatch(pattern -> pattern.equals(screen)
                || pattern.endsWith(".*") && screen.startsWith(pattern.substring(0, pattern.length() - 1)));
    }

    private static boolean ready(AbstractContainerScreen<?> screen) {
        var player = Minecraft.getInstance().player;
        return ClientConfig.transfers() && !denied(screen.getClass().getName()) && player != null
                && player.containerMenu == screen.getMenu() && screen.getMenu().getCarried().isEmpty()
                && !((AbstractContainerScreenAccess) screen).evileye$isQuickCrafting()
                && TransferTweaksBridge.available(screen.getMenu());
    }

    private static void refresh(Screen screen) {
        Pair pair = BUTTONS.get(screen);
        if (pair == null || !(screen instanceof AbstractContainerScreen<?> container)) return;
        boolean ready = ready(container);
        pair.toPlayer().visible = pair.toStorage().visible = ready;
        pair.toPlayer().active = pair.toStorage().active = ready;
    }

    public static List<Rect2i> areas(Screen screen) {
        refresh(screen);
        Pair pair = BUTTONS.get(screen);
        if (pair == null || !pair.toPlayer().visible) return List.of();
        return List.of(new Rect2i(pair.toPlayer().getX(), pair.toPlayer().getY(), 10, 10),
                new Rect2i(pair.toStorage().getX(), pair.toStorage().getY(), 10, 10));
    }
}
