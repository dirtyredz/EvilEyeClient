package io.github.dirtyredz.evileyeclient.integration.emi;

import net.minecraft.resources.ResourceLocation;

/**
 * Who handles an EMI fill, and with what authority. Pure (no EMI types), so the routing is unit-tested directly.
 *
 * <ul>
 *   <li>The recipe's authority is its real backing recipe id, never the display id: JEI-bridge (JEMI) and generated
 *       recipes can carry synthetic ids that name nothing on the server.</li>
 *   <li>The fill is owned by Evil Eye Tweaks when Tweaks previews at least one batch (or a request is pending); with an
 *       empty preview the original handler stays, so Dank-only ingredients still fill. The route is re-read at click
 *       time and exactly one protocol runs per click.</li>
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

    /**
     * True when Tweaks executes the "+" fill. {@code batches} is its preview (-1 unsupported, 0 supported but nothing
     * fillable). A positive preview is Tweaks'. A zero preview is Tweaks' only while a request is pending (so a refreshed
     * preview cannot start a second transfer) or when there is no original handler to delegate to; otherwise the original
     * handler (Dank Recipe Transfer's, which Tweaks cannot see into) keeps the fill.
     */
    public static boolean owned(int batches, boolean pending, boolean hasOriginal) {
        if (batches > 0) return true;
        return batches == 0 && (pending || !hasOriginal);
    }

    /** True for the supported-but-empty preview that is left to the original handler (diagnostics label). */
    public static boolean delegatedEmpty(int batches, boolean pending, boolean hasOriginal) {
        return batches == 0 && !owned(batches, pending, hasOriginal);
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
