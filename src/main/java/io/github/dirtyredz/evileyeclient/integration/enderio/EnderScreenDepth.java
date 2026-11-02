package io.github.dirtyredz.evileyeclient.integration.enderio;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.screens.Screen;
import net.neoforged.neoforge.client.event.ContainerScreenEvent;

/**
 * Ender IO's {@code EnderContainerScreen.renderLabels} ends with an unbalanced
 * {@code pose().translate(0, 0, zOffset)} (200 plus 150 per overlay layer, so at least 350 on a machine
 * screen). It leaks into {@link ContainerScreenEvent.Render.Foreground}, where EMI draws its item list, so
 * the list ends up 200-plus z-levels too close to the camera. EMI draws its hover tooltip later, in
 * {@code ScreenEvent.Render.Post}, at the base level plus the vanilla tooltip z of 400, so the neighbouring
 * list stacks paint over it. This undoes the leak for exactly those screens for the duration of the
 * Foreground event: a first listener (highest priority) pushes a counter-translation and a last listener
 * (lowest priority) pops it. Ender IO's own overlays and tooltip are drawn inside {@code renderLabels} and keep
 * their z.
 */
public final class EnderScreenDepth {
    public static final String MOD_ID = "endercore";
    static final String BASE_SCREEN = "com.enderio.core.client.gui.screen.EnderContainerScreen";

    private static boolean pushed;

    private EnderScreenDepth() {
    }

    /** Highest priority: before any Foreground listener (EMI's item list included) draws. */
    public static void onForegroundFirst(ContainerScreenEvent.Render.Foreground event) {
        pushed = isEnderScreen(event.getContainerScreen().getClass()) && cancelLeak(event.getGuiGraphics().pose());
    }

    /** Lowest priority: after every Foreground listener has drawn. */
    public static void onForegroundLast(ContainerScreenEvent.Render.Foreground event) {
        if (pushed) {
            event.getGuiGraphics().pose().popPose();
            pushed = false;
        }
    }

    /** True for Ender IO's container-screen base class and every subclass, found by name (no compile dependency). */
    static boolean isEnderScreen(Class<?> screenClass) {
        for (Class<?> c = screenClass; c != null && c != Screen.class; c = c.getSuperclass()) {
            if (BASE_SCREEN.equals(c.getName())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Pushes a pose that cancels the z translation accumulated on the stack (the screen's own base z is zero).
     *
     * @return whether a pose was pushed, so the caller must pop it
     */
    static boolean cancelLeak(PoseStack pose) {
        float z = pose.last().pose().m32();
        if (z == 0.0F) {
            return false;
        }
        pose.pushPose();
        pose.translate(0.0F, 0.0F, -z);
        return true;
    }
}
