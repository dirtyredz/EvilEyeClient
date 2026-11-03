package io.github.dirtyredz.evileyeclient.integration.tweaks;

import io.github.dirtyredz.evileyeclient.inventory.actionrail.TransferClick;
import net.minecraft.nbt.CompoundTag;
import org.junit.jupiter.api.Test;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import static org.junit.jupiter.api.Assertions.*;

class TransferTweaksBridgeTest {
    @Test void clickModesAndDirectionsReachBridgePayload() throws Exception {
        withCleanBridge(() -> {
            var received = new AtomicReference<CompoundTag>();
            Function<CompoundTag, Boolean> sender = tag -> { received.set(tag); return true; };
            assertTrue(TransferTweaksBridge.accept("transfer_request_v2", sender));
            for (boolean toPlayer : new boolean[]{false, true}) for (boolean shift : new boolean[]{false, true}) {
                assertTrue(TransferTweaksBridge.send(toPlayer, TransferClick.matching(shift)));
                assertEquals(toPlayer, received.get().getBoolean("ToPlayer"));
                assertEquals(!shift, received.get().getBoolean("Matching"));
                assertEquals(2, received.get().size());
            }
        });
    }

    @Test void matchingNeverFallsBackToLegacyAll() throws Exception {
        withCleanBridge(() -> {
            var calls = new AtomicInteger();
            Function<Boolean, Boolean> old = direction -> { calls.incrementAndGet(); return true; };
            TransferTweaksBridge.accept("transfer_request_v1", old);
            for (boolean toPlayer : new boolean[]{false, true}) {
                assertFalse(TransferTweaksBridge.send(toPlayer, true));
                assertEquals(0, calls.get());
            }
            Function<CompoundTag, Boolean> unavailable = tag -> false;
            TransferTweaksBridge.accept("transfer_request_v2", unavailable);
            assertFalse(TransferTweaksBridge.send(true, true));
            assertEquals(0, calls.get());
            assertTrue(TransferTweaksBridge.send(false, false));
            assertEquals(1, calls.get());
        });
    }

    private static void withCleanBridge(Runnable test) throws Exception {
        var legacy = TransferTweaksBridge.class.getDeclaredField("request");
        var modern = TransferTweaksBridge.class.getDeclaredField("requestV2");
        legacy.setAccessible(true); modern.setAccessible(true);
        var oldLegacy = legacy.get(null); var oldModern = modern.get(null);
        try { legacy.set(null, null); modern.set(null, null); test.run(); }
        finally { legacy.set(null, oldLegacy); modern.set(null, oldModern); }
    }
}
