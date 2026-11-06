package io.github.dirtyredz.evileyeclient.integration.storage.enderchests;

import com.mojang.datafixers.util.Pair;
import io.github.dirtyredz.evileyeclient.integration.storage.ReflectionWarnings;
import net.minecraft.core.NonNullList;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Optional;
import java.util.function.BiFunction;

/**
 * Finds and opens the Ender Pouch EnderChests' own open-pouch key would open. Reached by reflection only (no
 * compile dependency), so it is inert when the mod is absent or its API changes.
 *
 * <p>The key's handler ({@code EventHandlerClient.openCarriedBag(POUCH)}) asks {@code EnderChests.CURIO_SCANNER} for
 * a pouch in a Curios slot, else scans the main inventory from the last slot backwards. The hit's
 * {@code IOpenable.openInventory(stack, player)} runs on the client, then {@code PacketOpenBag(location, POUCH)} goes
 * to the server with {@code curio|<id>|<index>} or {@code inventory|<index>}. This mirrors that choice.
 */
public final class PouchOpener {
    private static final String BASE = "shetiphian.enderchests.";

    private static Optional<Handles> handles;

    private PouchOpener() {
    }

    private record Handles(Field scanner, Object pouch, Object bag, Method matches, Class<?> openable, Method openClient,
                           Constructor<?> packet, Field network, Method send) {
    }

    /** Where the pouch is and which stack it is. */
    public record Hit(String location, ItemStack stack) {
    }

    /** The pouch the open key would open, or empty when there is none or the API is unavailable. */
    public static Optional<Hit> find(Player player) {
        Handles h = handles();
        return h == null ? Optional.empty() : find(player, h, h.pouch);
    }

    /**
     * What the embedded Ender tab opens (Evil Eye Tweaks' choice, mirrored for the tab icon): a pouch when there is
     * one, otherwise a bag, each found the way the native keys find them.
     */
    public static Optional<Hit> findEnder(Player player) {
        Handles h = handles();
        if (h == null) {
            return Optional.empty();
        }
        Optional<Hit> pouch = find(player, h, h.pouch);
        return pouch.isPresent() || h.bag == null ? pouch : find(player, h, h.bag);
    }

    @SuppressWarnings("unchecked")
    private static Optional<Hit> find(Player player, Handles h, Object type) {
        try {
            BiFunction<Object, Object, Object> scanner = (BiFunction<Object, Object, Object>) h.scanner.get(null);
            Object scanned = scanner == null ? null : scanner.apply(player, type);
            if (scanned instanceof Pair<?, ?> pair && pair.getFirst() instanceof String location
                    && pair.getSecond() instanceof ItemStack stack && h.openable.isInstance(stack.getItem())) {
                return Optional.of(new Hit(location, stack));
            }
            NonNullList<ItemStack> items = player.getInventory().items;
            for (int i = items.size() - 1; i >= 0; i--) {
                ItemStack stack = items.get(i);
                if (!stack.isEmpty() && h.openable.isInstance(stack.getItem()) && (boolean) h.matches.invoke(type, stack)) {
                    return Optional.of(new Hit("inventory|" + i, stack));
                }
            }
            return Optional.empty();
        } catch (ReflectiveOperationException | RuntimeException failure) {
            ReflectionWarnings.warnOnce("pouch.find", "lookup failed", failure);
            return Optional.empty();
        }
    }

    /** Repeats what the key does for {@code hit}. Does nothing when the API is unavailable. */
    public static void open(Player player, Hit hit) {
        Handles h = handles();
        if (h == null) {
            return;
        }
        try {
            h.openClient.invoke(hit.stack().getItem(), hit.stack(), player);
            h.send.invoke(h.network.get(null), (CustomPacketPayload) h.packet.newInstance(hit.location(), h.pouch));
        } catch (ReflectiveOperationException | RuntimeException failure) {
            ReflectionWarnings.warnOnce("pouch.open", "open request failed", failure);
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
            ClassLoader loader = PouchOpener.class.getClassLoader();
            Class<?> type = Class.forName(BASE + "common.item.IOpenable$Type", false, loader);
            Class<?> openable = Class.forName(BASE + "common.item.IOpenable", false, loader);
            Class<?> packet = Class.forName(BASE + "network.PacketOpenBag", false, loader);
            Class<?> services = Class.forName("shetiphian.core.platform.Services", false, loader);
            Class<?> helper = Class.forName("shetiphian.core.platform.INetworkHelper", false, loader);
            if (!CustomPacketPayload.class.isAssignableFrom(packet)) {
                ReflectionWarnings.warnOnce("pouch.resolve", "PacketOpenBag is not a CustomPacketPayload");
                return null;
            }
            Object pouch = null;
            Object bag = null;
            for (Object constant : type.getEnumConstants()) {
                if ("BAG".equals(((Enum<?>) constant).name())) {
                    bag = constant;
                }
                if ("POUCH".equals(((Enum<?>) constant).name())) {
                    pouch = constant;
                }
            }
            if (pouch == null) {
                ReflectionWarnings.warnOnce("pouch.resolve", "IOpenable$Type has no POUCH constant");
                return null;
            }
            return new Handles(Class.forName(BASE + "EnderChests", false, loader).getField("CURIO_SCANNER"), pouch, bag,
                    type.getMethod("test", ItemStack.class), openable,
                    openable.getMethod("openInventory", ItemStack.class, Player.class),
                    packet.getConstructor(String.class, type), services.getField("NETWORK"),
                    helper.getMethod("sendToServer", CustomPacketPayload.class));
        } catch (ReflectiveOperationException | RuntimeException | LinkageError missing) {
            ReflectionWarnings.warnOnce("pouch.resolve", "EnderChests API not found", missing);
            return null;
        }
    }
}
