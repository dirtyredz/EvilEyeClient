package io.github.dirtyredz.evileyeclient.integration.tweaks;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;

import static org.junit.jupiter.api.Assertions.*;

class RefillTweaksBridgeTest {
    @Test
    void boundedContractSendsOnlyOnNegotiatedConnections() {
        var negotiated = new AtomicBoolean(false);
        var sent = new ArrayList<String>();
        assertFalse(RefillTweaksBridge.accept("refill_available_v1", "not a callback"));
        assertFalse(RefillTweaksBridge.accept("unknown", (BooleanSupplier) () -> true));
        assertTrue(RefillTweaksBridge.accept("refill_available_v1", (BooleanSupplier) negotiated::get));
        assertTrue(RefillTweaksBridge.accept("refill_preferences_v1",
                (BiConsumer<Boolean, Boolean>) (enabled, suspended) -> sent.add(enabled + ":" + suspended)));
        assertFalse(RefillTweaksBridge.available());
        RefillTweaksBridge.send(true, false);
        assertTrue(sent.isEmpty());
        negotiated.set(true);
        assertTrue(RefillTweaksBridge.available());
        RefillTweaksBridge.send(true, false);
        RefillTweaksBridge.send(true, true);
        assertEquals(java.util.List.of("true:false", "true:true"), sent);
        negotiated.set(false);
        RefillTweaksBridge.send(false, true);
        assertEquals(2, sent.size());
    }
}
