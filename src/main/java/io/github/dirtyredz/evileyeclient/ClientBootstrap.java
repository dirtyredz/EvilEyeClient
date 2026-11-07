package io.github.dirtyredz.evileyeclient;

import io.github.dirtyredz.evileyeclient.config.ClientConfig;
import io.github.dirtyredz.evileyeclient.hud.effects.HudEffects;
import io.github.dirtyredz.evileyeclient.hud.effects.ScreenEffects;
import io.github.dirtyredz.evileyeclient.hud.food.FoodDebugText;
import io.github.dirtyredz.evileyeclient.hud.food.FoodHud;
import io.github.dirtyredz.evileyeclient.hud.food.FoodSnapshotState;
import io.github.dirtyredz.evileyeclient.hud.food.FoodTooltips;
import io.github.dirtyredz.evileyeclient.hud.health.HealthHud;
import io.github.dirtyredz.evileyeclient.hud.health.atlas.TintedHeartSource;
import io.github.dirtyredz.evileyeclient.hud.magnet.MagnetHud;
import io.github.dirtyredz.evileyeclient.integration.enderio.EnderScreenDepth;
import io.github.dirtyredz.evileyeclient.integration.thirst.ThirstOverlays;
import io.github.dirtyredz.evileyeclient.integration.tweaks.CosmeticArmorTweaksBridge;
import io.github.dirtyredz.evileyeclient.integration.tweaks.EquipmentStorageTweaksBridge;
import io.github.dirtyredz.evileyeclient.integration.tweaks.EquipmentTweaksBridge;
import io.github.dirtyredz.evileyeclient.integration.tweaks.TweaksBridge;
import io.github.dirtyredz.evileyeclient.inventory.cosmeticarmor.CosmeticArmorState;
import io.github.dirtyredz.evileyeclient.inventory.equipment.navigation.EquipmentPanel;
import io.github.dirtyredz.evileyeclient.inventory.recipebook.RecipeBookButton;
import io.github.dirtyredz.evileyeclient.inventory.gestures.MouseGestures;
import io.github.dirtyredz.evileyeclient.inventory.sidebar.InventorySidebar;
import io.github.dirtyredz.evileyeclient.inventory.storagetabs.StorageTabs;
import io.github.dirtyredz.evileyeclient.screens.advancements.AdvancementScreens;
import io.github.dirtyredz.evileyeclient.screens.controls.ControlsScreens;
import io.github.dirtyredz.evileyeclient.hud.pickup.PickupHud;
import io.github.dirtyredz.evileyeclient.tooltips.enchantments.EnchantmentDescriptions;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.fml.event.lifecycle.InterModEnqueueEvent;
import net.neoforged.fml.event.lifecycle.InterModProcessEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ContainerScreenEvent;
import net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterSpriteSourceTypesEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;

/** Client registration only: configuration, listeners and layers. Feature logic lives in its own package. */
final class ClientBootstrap {
    private ClientBootstrap() {
    }

    static void init(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC);
        modBus.addListener(ModConfigEvent.Loading.class, ClientConfig::onConfigEvent);
        modBus.addListener(ModConfigEvent.Reloading.class, ClientConfig::onConfigEvent);
        modBus.addListener(InterModEnqueueEvent.class, TweaksBridge::enqueue);
        modBus.addListener(InterModEnqueueEvent.class, EquipmentTweaksBridge::enqueue);
        modBus.addListener(InterModEnqueueEvent.class, EquipmentStorageTweaksBridge::enqueue);
        modBus.addListener(InterModEnqueueEvent.class, CosmeticArmorTweaksBridge::enqueue);
        modBus.addListener(InterModProcessEvent.class, TweaksBridge::process);
        modBus.addListener(RegisterGuiLayersEvent.class, ClientBootstrap::registerLayers);
        modBus.addListener(RegisterSpriteSourceTypesEvent.class, TintedHeartSource::register);
        modBus.addListener(RegisterClientReloadListenersEvent.class, EnchantmentDescriptions::registerReloadListener);
        modBus.addListener(RegisterClientTooltipComponentFactoriesEvent.class, FoodTooltips::registerFactory);

        // Recipe fill: rebuild EMI's recipe screen when carried availability changes
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, io.github.dirtyredz.evileyeclient.integration.emi.RecipeFillRefreshTick::onClientTick);

        // Pick-up log
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, PickupHud::onClientTick);
        NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingOut.class, PickupHud::onLoggingOut);
        NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.Clone.class, PickupHud::onRespawn);

        // Status effects
        NeoForge.EVENT_BUS.addListener(RenderGuiLayerEvent.Pre.class, HudEffects::onRenderLayer);
        NeoForge.EVENT_BUS.addListener(ScreenEvent.RenderInventoryMobEffects.class, ScreenEffects::onVanillaInventoryEffects);
        NeoForge.EVENT_BUS.addListener(ContainerScreenEvent.Render.Background.class, ScreenEffects::onBackground);
        NeoForge.EVENT_BUS.addListener(ContainerScreenEvent.Render.Foreground.class, ScreenEffects::onForeground);
        NeoForge.EVENT_BUS.addListener(ScreenEvent.Closing.class, ScreenEffects::onClosing);

        // Hearts: lowest priority so other mods' health-bar tweaks see the vanilla layer first, as Colorful Hearts did.
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, RenderGuiLayerEvent.Pre.class, HealthHud::onRenderLayer);

        // Food
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, FoodHud::onClientTick);
        NeoForge.EVENT_BUS.addListener(RenderTooltipEvent.GatherComponents.class, FoodTooltips::onGatherComponents);
        NeoForge.EVENT_BUS.addListener(CustomizeGuiOverlayEvent.DebugText.class, FoodDebugText::onDebugText);
        NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingOut.class, FoodSnapshotState::onLoggingOut);

        // Electromagnet charge
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, MagnetHud::onClientTick);
        NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingOut.class, MagnetHud::onLoggingOut);

        // Screens, inventory input and the recipe-book button (wave 3). Options defaults and resource-pack policy
        // act from their mixins before mods load, so they need no registration.
        io.github.dirtyredz.evileyeclient.screens.settings.SettingsScreens.register(container);
        modBus.addListener(InterModEnqueueEvent.class, io.github.dirtyredz.evileyeclient.integration.tweaks.TweaksSettingsBridge::enqueue);
        AdvancementScreens.register();
        ControlsScreens.register();
        MouseGestures.register();
        io.github.dirtyredz.evileyeclient.placement.PlacementInput.register(modBus);
        io.github.dirtyredz.evileyeclient.inventory.actionrail.sorting.InventorySortInput.register(modBus);
        io.github.dirtyredz.evileyeclient.inventory.actionrail.ActionRail.register();
        // Storage tabs read the rail's areas; the rail ignores them (ScreenObstacles.PlacedAfterRail), so order does not matter.
        NeoForge.EVENT_BUS.addListener(ScreenEvent.Init.Post.class, StorageTabs::onScreenInit);
        NeoForge.EVENT_BUS.addListener(ScreenEvent.Render.Pre.class, StorageTabs::onRender);
        NeoForge.EVENT_BUS.addListener(ScreenEvent.Closing.class, StorageTabs::onClosing);
        io.github.dirtyredz.evileyeclient.inventory.actionrail.refill.AutoRefillClient.register();
        NeoForge.EVENT_BUS.addListener(ScreenEvent.Init.Post.class, RecipeBookButton::onScreenInit);

        // Inventory sidebar (wave 5, replaces FTB Library's sidebar buttons)
        NeoForge.EVENT_BUS.addListener(ScreenEvent.Init.Post.class, InventorySidebar::onScreenInit);

        // Ender IO machine screens leak a z translation into the Foreground event; keep EMI's item list under its tooltip.
        if (ModList.get().isLoaded(EnderScreenDepth.MOD_ID)) {
            NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, ContainerScreenEvent.Render.Foreground.class, EnderScreenDepth::onForegroundFirst);
            NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, ContainerScreenEvent.Render.Foreground.class, EnderScreenDepth::onForegroundLast);
        }

        // Equipment panel and cosmetic armour (the screen opens through Evil Eye Tweaks; rendering is a mixin)
        EquipmentPanel.register();
        NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingOut.class, CosmeticArmorState::onLoggingOut);

        if (ModList.get().isLoaded(ThirstOverlays.MOD_ID)) {
            ThirstOverlays.init(modBus);
        }
    }

    private static void registerLayers(RegisterGuiLayersEvent event) {
        FoodHud.registerLayers(event);
        PickupHud.registerLayer(event);
        MagnetHud.registerLayer(event);
        io.github.dirtyredz.evileyeclient.hud.fps.FpsHud.registerLayer(event);
    }
}
