package io.github.dirtyredz.evileyeclient.integration.tweaks;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.inventory.AbstractContainerMenu;
import java.util.function.Function;
import io.github.dirtyredz.evileyeclient.inventory.actionrail.sorting.SortRequestState;
import net.minecraft.client.Minecraft;

public final class SortTweaksBridge {
    private static Function<AbstractContainerMenu, CompoundTag> describe;
    private static Function<CompoundTag, Boolean> request;
    private static AbstractContainerMenu sessionMenu;
    private static Object sessionConnection;
    private static SortRequestState state = new SortRequestState();
    private SortTweaksBridge() { }

    @SuppressWarnings("unchecked")
    public static boolean accept(String method, Object value) {
        if (!(value instanceof Function<?, ?> function)) return false;
        if (method.equals("sort_description_v1")) {
            describe = (Function<AbstractContainerMenu, CompoundTag>) function;
            return true;
        }
        if (method.equals("sort_request_v1")) {
            request = (Function<CompoundTag, Boolean>) function;
            return true;
        }
        return false;
    }

    public static CompoundTag describe(AbstractContainerMenu menu) {
        return describe != null && request != null ? describe.apply(menu) : null;
    }

    public static boolean send(AbstractContainerMenu menu, CompoundTag action) {
        Object connection = Minecraft.getInstance().getConnection();
        if (menu != sessionMenu || connection != sessionConnection) {
            sessionMenu = menu;
            sessionConnection = connection;
            state = new SortRequestState();
        }
        CompoundTag snapshot = describe(menu);
        if (connection == null || snapshot == null || !state.begin(snapshot.getLong("Token"))) return false;
        boolean sent = false;
        try {
            sent = Boolean.TRUE.equals(request.apply(action));
            return sent;
        } finally {
            if (!sent) state.rejected();
        }
    }
}
