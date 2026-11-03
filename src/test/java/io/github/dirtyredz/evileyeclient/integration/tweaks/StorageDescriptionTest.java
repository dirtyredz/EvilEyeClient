package io.github.dirtyredz.evileyeclient.integration.tweaks;

import java.util.function.Function;
import java.util.stream.IntStream;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class StorageDescriptionTest {
    @Test void largeStorageDescriptorsPassThroughOnlyWhenTweaksProvidesThem() {
        // The callbacks own menu identity and server authorization. Null is a test sentinel,
        // not an actual game menu; no Iron Chests dependency or client bootstrap is needed.
        Function<AbstractContainerMenu, CompoundTag> unsupported = menu -> null;
        Function<CompoundTag, Boolean> sort = action -> false;
        Function<Boolean, Boolean> transfer = direction -> false;
        SortTweaksBridge.accept("sort_request_v1", sort);
        TransferTweaksBridge.accept("transfer_request_v1", transfer);
        try {
            for (int count : new int[]{45, 54, 81, 108, 216}) {
                var description = new CompoundTag();
                int[] storage = IntStream.range(0, count).toArray();
                int[] main = IntStream.range(count, count + 27).toArray();
                description.putIntArray("Storage", storage);
                description.putIntArray("Main", main);
                description.putLong("Token", 1);
                Function<AbstractContainerMenu, CompoundTag> authorized = menu -> description;
                SortTweaksBridge.accept("sort_description_v1", authorized);
                TransferTweaksBridge.accept("transfer_description_v1", authorized);
                assertArrayEquals(storage, SortTweaksBridge.describe(null).getIntArray("Storage"));
                assertArrayEquals(main, SortTweaksBridge.describe(null).getIntArray("Main"));
                assertTrue(TransferTweaksBridge.available(null));
                SortTweaksBridge.accept("sort_description_v1", unsupported);
                TransferTweaksBridge.accept("transfer_description_v1", unsupported);
                assertNull(SortTweaksBridge.describe(null));
                assertFalse(TransferTweaksBridge.available(null));
            }
        } finally {
            SortTweaksBridge.accept("sort_description_v1", unsupported);
            TransferTweaksBridge.accept("transfer_description_v1", unsupported);
        }
    }
}
