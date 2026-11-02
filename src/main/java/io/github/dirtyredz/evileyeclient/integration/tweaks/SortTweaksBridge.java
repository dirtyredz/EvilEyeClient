package io.github.dirtyredz.evileyeclient.integration.tweaks;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.inventory.AbstractContainerMenu;
import java.util.function.Function;

public final class SortTweaksBridge {
    private static Function<AbstractContainerMenu, CompoundTag> describe;
    private static Function<CompoundTag, Boolean> request;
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

    public static boolean send(CompoundTag action) { return request != null && Boolean.TRUE.equals(request.apply(action)); }
}
