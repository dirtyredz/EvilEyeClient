package io.github.dirtyredz.evileyeclient.integration.enderio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.enderio.core.client.gui.screen.EnderContainerScreen;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.junit.jupiter.api.Test;

class EnderScreenDepthTest {
    abstract static class MachineLike extends EnderContainerScreen<AbstractContainerMenu> {
        MachineLike() {
            super(null, null, null);
        }
    }

    @Test
    void leakedZIsCancelledAndPositionKept() {
        PoseStack pose = new PoseStack();
        pose.translate(40.0F, 25.0F, 0.0F);
        pose.translate(0.0F, 0.0F, 350.0F); // what EnderContainerScreen.renderLabels leaves behind
        assertTrue(EnderScreenDepth.cancelLeak(pose));
        assertEquals(0.0F, pose.last().pose().m32());
        assertEquals(40.0F, pose.last().pose().m30());
        assertEquals(25.0F, pose.last().pose().m31());
        pose.popPose();
        assertEquals(350.0F, pose.last().pose().m32());
    }

    @Test
    void balancedStackIsLeftAlone() {
        PoseStack pose = new PoseStack();
        pose.translate(40.0F, 25.0F, 0.0F);
        assertFalse(EnderScreenDepth.cancelLeak(pose));
        assertTrue(pose.clear());
    }

    @Test
    void matchesSubclassesOfTheEnderBaseOnly() {
        assertTrue(EnderScreenDepth.isEnderScreen(MachineLike.class));
        assertFalse(EnderScreenDepth.isEnderScreen(String.class));
        assertFalse(EnderScreenDepth.isEnderScreen(AbstractContainerScreen.class));
    }
}
