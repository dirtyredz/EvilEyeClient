package io.github.dirtyredz.evileyeclient.integration.emi;

import net.minecraft.resources.ResourceLocation;

/**
 * Who handles an EMI fill, and with what authority. Pure (no EMI types), so the routing is unit-tested directly.
 *
 * <ul>
 *   <li>The recipe's authority is its real backing recipe id, never the display id: JEI-bridge (JEMI) and generated
 *       recipes can carry synthetic ids that name nothing on the server.</li>
 *   <li>The fill is owned by Evil Eye Tweaks only when Tweaks previews the recipe on the open menu (batches 0 or more);
 *       otherwise EMI's (or JEI's) own handler stays.</li>
 *   <li>Owned fills to {@code NONE} (the "+" button) go to Tweaks; crafting straight to the cursor or inventory keeps the
 *       original handler. While a request is pending an owned fill refuses rather than falling back to a second path.</li>
 * </ul>
 */
public final class RecipeFillRouting {
    private RecipeFillRouting() {
    }

    /** The id a fill may name: the backing recipe of a crafting-category recipe, or null. */
    public static ResourceLocation authority(boolean craftingCategory, ResourceLocation backing) {
        return craftingCategory ? backing : null;
    }

    /** True when Tweaks owns the fill ({@code batches} is its preview; -1 means unsupported). */
    public static boolean owned(int batches) {
        return batches >= 0;
    }

    /** True when an owned fill to {@code NONE} may be clicked. */
    public static boolean canFill(int batches, boolean pending) {
        return !pending && batches > 0;
    }

    /** True when the original handler should handle a destination ({@code CURSOR}/{@code INVENTORY} crafts). */
    public static boolean delegates(boolean fillOnly) {
        return !fillOnly;
    }
}
