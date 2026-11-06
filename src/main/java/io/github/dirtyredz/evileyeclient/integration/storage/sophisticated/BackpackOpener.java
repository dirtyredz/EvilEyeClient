package io.github.dirtyredz.evileyeclient.integration.storage.sophisticated;

import io.github.dirtyredz.evileyeclient.integration.storage.ReflectionWarnings;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Optional;

/**
 * Finds and opens the backpack Sophisticated Backpacks' own open key would open. Reached by reflection only (no
 * compile dependency), so it is inert when the mod is absent or its API changes.
 *
 * <p>The key (with no slot hovered) sends {@code BackpackOpenPayload()}; the server then opens the first backpack
 * {@code PlayerInventoryProvider.runOnBackpacks} meets, across the inventory and the Curios back slot. The client
 * provider's {@code findBackpack} walks the same handlers, so a hit means the request will find a backpack.
 */
public final class BackpackOpener {
    private static final String PROVIDER = "net.p3pp3rf1y.sophisticatedbackpacks.util.PlayerInventoryProvider";
    private static final String CONSUMER = PROVIDER + "$BackpackInventorySlotConsumer";
    private static final String PAYLOAD = "net.p3pp3rf1y.sophisticatedbackpacks.network.BackpackOpenPayload";

    private static Optional<Handles> handles;

    private BackpackOpener() {
    }

    private record Handles(Method get, Method find, Class<?> consumer, Class<?> payload) {
    }

    /** The backpack the open key would open, or empty when there is none or the API is unavailable. */
    public static Optional<ItemStack> find(Player player) {
        Handles h = handles();
        if (h == null) {
            return Optional.empty();
        }
        try {
            InvocationHandler acceptFirst = (proxy, method, args) -> method.getReturnType() == boolean.class ? Boolean.TRUE : null;
            Object consumer = Proxy.newProxyInstance(h.consumer.getClassLoader(), new Class<?>[]{h.consumer}, acceptFirst);
            Object found = h.find.invoke(h.get.invoke(null), player, consumer);
            return found instanceof Optional<?> optional && optional.orElse(null) instanceof ItemStack stack && !stack.isEmpty()
                    ? Optional.of(stack) : Optional.empty();
        } catch (ReflectiveOperationException | RuntimeException failure) {
            ReflectionWarnings.warnOnce("backpack.find", "lookup failed", failure);
            return Optional.empty();
        }
    }

    /** Sends the open key's request. Does nothing when the API is unavailable. */
    public static void open() {
        Handles h = handles();
        if (h == null) {
            return;
        }
        try {
            PacketDistributor.sendToServer((CustomPacketPayload) h.payload.getConstructor().newInstance());
        } catch (ReflectiveOperationException | RuntimeException failure) {
            ReflectionWarnings.warnOnce("backpack.open", "open request failed", failure);
        }
    }

    private static synchronized Handles handles() {
        if (handles == null) {
            handles = Optional.ofNullable(resolve());
        }
        return handles.orElse(null);
    }

    private static Handles resolve() {
        try {
            ClassLoader loader = BackpackOpener.class.getClassLoader();
            Class<?> provider = Class.forName(PROVIDER, false, loader);
            Class<?> consumer = Class.forName(CONSUMER, false, loader);
            Class<?> payload = Class.forName(PAYLOAD, false, loader);
            if (!CustomPacketPayload.class.isAssignableFrom(payload)) {
                ReflectionWarnings.warnOnce("backpack.resolve", "BackpackOpenPayload is not a CustomPacketPayload");
                return null;
            }
            return new Handles(provider.getMethod("get"), provider.getMethod("findBackpack", Player.class, consumer),
                    consumer, payload);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError missing) {
            ReflectionWarnings.warnOnce("backpack.resolve", "Sophisticated Backpacks API not found", missing);
            return null;
        }
    }
}
