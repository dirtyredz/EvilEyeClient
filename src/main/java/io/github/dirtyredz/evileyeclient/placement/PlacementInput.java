package io.github.dirtyredz.evileyeclient.placement;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.dirtyredz.evileyeclient.config.ClientConfig;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/** Feature-owned input lifetime; no packet handlers or server authority. */
public final class PlacementInput {
    private static final KeyMapping TOGGLE = new KeyMapping("key.evileye_client.placement.toggle",
            InputConstants.UNKNOWN.getValue(), "key.categories.evileye_client.placement");
    private static final FastPlacementController PLACING = new FastPlacementController();
    private static final FastBreakingController BREAKING = new FastBreakingController();
    private static boolean enabled, initialized, configuredFast, reachConsumed;
    private static Object world;
    private static ItemStack main = ItemStack.EMPTY, off = ItemStack.EMPTY;
    private static int generation = -1;

    private PlacementInput() {}

    public static void register(IEventBus modBus) {
        modBus.addListener(RegisterKeyMappingsEvent.class, event -> event.register(TOGGLE));
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Pre.class, PlacementInput::tick);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, PlayerInteractEvent.RightClickBlock.class, PLACING::observe);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, PlayerInteractEvent.LeftClickBlock.class, BREAKING::observe);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, InputEvent.InteractionKeyMappingTriggered.class, PlacementInput::interact);
        NeoForge.EVENT_BUS.addListener(ScreenEvent.Opening.class, event -> clear());
        NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingOut.class, event -> { clear(); world = null; });
    }

    static boolean ready(Minecraft game) {
        return game.player != null && game.level != null && game.gameMode != null && game.getCameraEntity() != null
                && game.screen == null && !game.isPaused() && !game.player.isSpectator();
    }

    static boolean fastEnabled() { return enabled; }

    private static void clear() { PLACING.clear(); BREAKING.clear(); reachConsumed = false; }

    private static void tick(ClientTickEvent.Pre event) {
        var game = Minecraft.getInstance();
        boolean setting = ClientConfig.placement().fastPlacement();
        if (!initialized || configuredFast != setting) { enabled = setting; configuredFast = setting; initialized = true; }
        if (!ready(game)) { clear(); return; }
        while (TOGGLE.consumeClick()) {
            enabled = !enabled;
            clear();
            game.gui.setOverlayMessage(Component.translatable(enabled ? "message.evileye_client.placement.on" : "message.evileye_client.placement.off"), false);
        }
        if (world != game.level || generation != ClientConfig.generation()
                || !ItemStack.isSameItemSameComponents(main, game.player.getMainHandItem())
                || !ItemStack.isSameItemSameComponents(off, game.player.getOffhandItem())) clear();
        world = game.level;
        generation = ClientConfig.generation();
        main = game.player.getMainHandItem().copy();
        off = game.player.getOffhandItem().copy();
        PLACING.tick(game, enabled);
        BREAKING.tick(game, enabled);
    }

    private static void interact(InputEvent.InteractionKeyMappingTriggered event) {
        var game = Minecraft.getInstance();
        if (!event.isUseItem() || !ready(game)) return;
        if (event.getHand() == InteractionHand.MAIN_HAND) reachConsumed = false;
        if (reachConsumed) { event.setCanceled(true); event.setSwingHand(false); return; }
        if (PLACING.active() || !ReachAroundPlacement.eligibleItem(game, event.getHand())) return;
        var hit = ReachAroundPlacement.target(game);
        if (hit == null) return;
        var result = ReachAroundPlacement.use(game, event.getHand(), hit);
        PLACING.clear();
        if (result.consumesAction()) {
            reachConsumed = true;
            event.setCanceled(true);
            event.setSwingHand(false);
        }
    }
}
