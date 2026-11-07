package io.github.dirtyredz.evileyeclient.integration.emi;

import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RecipeFillRoutingTest {
    private static final ResourceLocation BACKING = ResourceLocation.withDefaultNamespace("crafting_table");

    @Test
    void authorityIsTheBackingRecipeOfACraftingRecipe() {
        assertEquals(BACKING, RecipeFillRouting.authority(true, BACKING), "EMI and JEMI crafting recipes name their backing recipe");
        assertNull(RecipeFillRouting.authority(true, null), "a synthetic or generated id names nothing: not owned");
        assertNull(RecipeFillRouting.authority(false, BACKING), "other categories keep their own handlers");
    }

    @Test
    void ownershipFollowsTheTweaksPreviewNotTheToken() {
        assertFalse(RecipeFillRouting.owned(-1), "no negotiation, unsupported menu or recipe: native handler");
        assertTrue(RecipeFillRouting.owned(0), "owned even when nothing can be filled: never falls back");
        assertTrue(RecipeFillRouting.owned(5));
    }

    @Test
    void pendingOrEmptyRefusesWithoutFallback() {
        assertFalse(RecipeFillRouting.canFill(0, false));
        assertFalse(RecipeFillRouting.canFill(3, true), "one pending fill at a time");
        assertTrue(RecipeFillRouting.canFill(1, false));
    }

    @Test
    void onlyThePlusButtonIsOwned() {
        assertFalse(RecipeFillRouting.delegates(true), "NONE (the + button) goes to Tweaks");
        assertTrue(RecipeFillRouting.delegates(false), "crafting to cursor or inventory keeps the original handler");
    }

    @Test
    void selectorMixinNeedsOnlyEmiWhileTheBridgeMixinNeedsJei() throws Exception {
        String gate = Files.readString(Path.of("src/main/java/io/github/dirtyredz/evileyeclient/integration/emi/EmiMixinGate.java"));
        assertTrue(gate.contains("\".JemiRecipeHandlerMixin\""), "the JEI bridge mixin stays gated on JEI");
        String config = Files.readString(Path.of("src/main/resources/evileye_client.emi.mixins.json"));
        assertTrue(config.contains("\"EmiRecipeFillerMixin\""), "the selector mixin is registered");
    }
}
