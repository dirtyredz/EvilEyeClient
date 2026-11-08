package io.github.dirtyredz.evileyeclient.integration.tweaks;

import io.github.dirtyredz.evileyeclient.inventory.recipefill.RecipeFillRequestState;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * The recipe fill hand-off with Evil Eye Tweaks (contract version 1; Tweaks' {@code integration/client/RecipeFillClientBridge}).
 * Tweaks owns the planning, the token and the transfer; this mod only asks. Received: the preview, availability and
 * request functions. Sent: the status sink. Until all three functions arrive (no Tweaks, or one older than 0.14.0)
 * nothing is owned and the recipe viewers keep their own fill.
 */
public final class RecipeFillTweaksBridge {
    public static final String PREVIEW = "recipe_fill_preview_v1";
    public static final String AVAILABILITY = "recipe_fill_availability_v1";
    public static final String REQUEST = "recipe_fill_request_v1";
    public static final String STATUS = "recipe_fill_status_v1";
    public static final String REVISION = "recipe_fill_revision_v1";
    /** Amount meaning "as many batches as fit" (EMI's Shift fill). */
    public static final int MAX = Integer.MAX_VALUE;

    private static final org.slf4j.Logger LOGGER = org.slf4j.LoggerFactory.getLogger("evileye_client/recipe_fill");

    /** The one pending fill and last refusal; read by the EMI handler. */
    public static final RecipeFillRequestState REQUESTS = new RecipeFillRequestState();

    private static volatile Function<String, Integer> preview;
    private static volatile Function<AbstractContainerMenu, List<ItemStack>> availability;
    private static volatile Function<CompoundTag, Boolean> request;
    private static volatile java.util.function.Supplier<Integer> revision;

    private RecipeFillTweaksBridge() {
    }

    /** The status sink {@link TweaksBridge#enqueue} sends to Tweaks. */
    static Consumer<String> statusSink() {
        return RecipeFillTweaksBridge::onStatus;
    }

    /** Takes one of Tweaks' recipe fill messages; false when it is not one or mistyped. */
    @SuppressWarnings("unchecked")
    static boolean accept(String method, Object value) {
        if (REVISION.equals(method) || PREVIEW.equals(method) || AVAILABILITY.equals(method) || REQUEST.equals(method)) {
            LOGGER.info("Received Tweaks recipe fill message {}", method);
        }
        if (REVISION.equals(method)) {
            if (!(value instanceof java.util.function.Supplier<?> supplier)) return false;
            revision = (java.util.function.Supplier<Integer>) supplier;
            return true;
        }
        if (!(value instanceof Function<?, ?> function)) return false;
        switch (method) {
            case PREVIEW -> preview = (Function<String, Integer>) function;
            case AVAILABILITY -> availability = (Function<AbstractContainerMenu, List<ItemStack>>) function;
            case REQUEST -> request = (Function<CompoundTag, Boolean>) function;
            default -> {
                return false;
            }
        }
        return true;
    }

    /** Tweaks' availability revision (changes whenever it publishes carried storage), or -1 when it offers none. */
    public static int revision() {
        java.util.function.Supplier<Integer> supplier = revision;
        Integer value = supplier == null ? null : supplier.get();
        return value == null ? -1 : value;
    }

    /**
     * Batches a maximum fill of {@code recipe} would place on the open menu (0 when none), or -1 when the fill is not
     * owned here (no Tweaks contract, menu or recipe unsupported, channel not negotiated).
     */
    public static int batches(ResourceLocation recipe) {
        Function<String, Integer> function = preview;
        if (function == null || request == null || availability == null || recipe == null) return -1;
        Integer batches = function.apply(recipe.toString());
        return batches == null ? -1 : batches;
    }

    /** Copies of the carried stacks Tweaks published for {@code menu}; empty when none or not owned. */
    public static List<ItemStack> carried(AbstractContainerMenu menu) {
        Function<AbstractContainerMenu, List<ItemStack>> function = availability;
        List<ItemStack> stacks = function == null ? null : function.apply(menu);
        return stacks == null ? List.of() : stacks;
    }

    /** True while a fill sent from the open menu waits for its status. */
    public static boolean pending() {
        var client = Minecraft.getInstance();
        return client.player != null && REQUESTS.pending(client.player.containerMenu, client.getConnection(), System.nanoTime());
    }

    /** The last refusal for the open menu ({@code missing}, {@code no_space}...), or null. */
    public static String refusal() {
        var client = Minecraft.getInstance();
        return client.player == null ? null : REQUESTS.refusal(client.player.containerMenu);
    }

    /** Sends one fill request for {@code recipe}; false (nothing sent) when one is pending or Tweaks refused to send. */
    public static boolean send(ResourceLocation recipe, int amount) {
        var client = Minecraft.getInstance();
        Function<CompoundTag, Boolean> sender = request;
        if (sender == null || client.player == null || amount < 1) {
            LOGGER.info("Fill of {} not sent: {}", recipe, sender == null ? "no Tweaks request function" : client.player == null ? "no player" : "bad amount");
            return false;
        }
        if (!REQUESTS.begin(client.player.containerMenu, client.getConnection(), System.nanoTime())) {
            LOGGER.info("Fill of {} not sent: a previous request is still pending", recipe);
            return false;
        }
        CompoundTag action = new CompoundTag();
        action.putString("Recipe", recipe.toString());
        action.putInt("Amount", amount);
        if (Boolean.TRUE.equals(sender.apply(action))) return true;
        LOGGER.info("Fill of {} not sent: Tweaks refused to send it", recipe);
        REQUESTS.cancel();
        return false;
    }

    private static void onStatus(String status) {
        LOGGER.info("Recipe fill status from Tweaks: {}", status);
        REQUESTS.resolve(status);
        var player = Minecraft.getInstance().player;
        if (player != null && !RecipeFillRequestState.FILLED.equals(status)) {
            player.displayClientMessage(Component.translatable("evileye_client.recipe_fill." + status), true);
        }
    }
}
