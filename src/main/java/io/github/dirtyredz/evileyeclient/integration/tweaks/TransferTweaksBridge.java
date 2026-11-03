package io.github.dirtyredz.evileyeclient.integration.tweaks;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.inventory.AbstractContainerMenu;
import java.util.function.Function;

public final class TransferTweaksBridge {
    private static Function<AbstractContainerMenu, CompoundTag> describe;
    private static Function<Boolean, Boolean> request;
    private static Function<CompoundTag, Boolean> requestV2;
    private TransferTweaksBridge() { }

    @SuppressWarnings("unchecked")
    public static boolean accept(String method, Object value) {
        if (!(value instanceof Function<?, ?> function)) return false;
        if (method.equals("transfer_description_v1")) {
            describe = (Function<AbstractContainerMenu, CompoundTag>) function;
            return true;
        }
        if (method.equals("transfer_request_v1")) {
            request = (Function<Boolean, Boolean>) function;
            return true;
        }
        if (method.equals("transfer_request_v2")) {
            requestV2 = (Function<CompoundTag, Boolean>) function;
            return true;
        }
        return false;
    }

    public static boolean available(AbstractContainerMenu menu) {
        return describe != null && request != null && describe.apply(menu) != null;
    }

    public static boolean send(boolean toPlayer, boolean matching) {
        if (requestV2 != null) {
            CompoundTag action = new CompoundTag();
            action.putBoolean("ToPlayer", toPlayer);
            action.putBoolean("Matching", matching);
            if (Boolean.TRUE.equals(requestV2.apply(action))) return true;
        }
        // A matching request must never degrade into an all-items legacy request.
        return !matching && request != null && Boolean.TRUE.equals(request.apply(toPlayer));
    }
}
