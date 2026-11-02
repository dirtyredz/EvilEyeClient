package io.github.dirtyredz.evileyeclient.inventory.cosmeticarmor;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.IntFunction;

/**
 * Temporarily swaps what a player's armour list holds while that player renders, and always puts the worn stacks
 * back. Renderers that read the armour inventory directly (vanilla's armour layer, modded armour models) then see
 * the display stacks; nothing else does, because the swap never outlives the render call: no equip callback fires,
 * no inventory update is sent, and ticking always sees the real armour.
 *
 * <p>Nested renders of the same player (a mod rendering the player again inside its render) are counted: only the
 * outermost entry swaps and only its exit restores. {@link #run} restores in {@code finally}, so an exception or a
 * cancelled render cannot leave display stacks behind. Render thread only.
 *
 * @param <T> the stack type (ItemStack in game; anything in tests)
 */
public final class CosmeticArmorRenderScope<T> {
    private record Frame<T>(List<T> armor, Object[] worn) {
    }

    private final Map<Object, Frame<T>> active = new IdentityHashMap<>();

    /**
     * Runs {@code body} with {@code armor} showing {@code display.apply(slot)} wherever it returns non-null.
     *
     * @param key     the player (identity)
     * @param armor   the player's live armour list, storage order
     * @param display the stack to show per slot, or {@code null} to leave the worn one
     */
    public void run(Object key, List<T> armor, IntFunction<T> display, Runnable body) {
        if (active.containsKey(key)) {
            body.run();
            return;
        }
        Frame<T> frame = new Frame<>(armor, armor.toArray());
        active.put(key, frame);
        try {
            for (int slot = 0; slot < frame.worn().length; slot++) {
                T shown = display.apply(slot);
                if (shown != null) {
                    armor.set(slot, shown);
                }
            }
            body.run();
        } finally {
            restore(frame);
            active.remove(key);
        }
    }

    @SuppressWarnings("unchecked")
    private static <T> void restore(Frame<T> frame) {
        Object[] worn = frame.worn();
        for (int slot = 0; slot < worn.length; slot++) {
            frame.armor().set(slot, (T) worn[slot]);
        }
    }

    /** True while some render of {@code key} is in progress. */
    public boolean active(Object key) {
        return active.containsKey(key);
    }
}
