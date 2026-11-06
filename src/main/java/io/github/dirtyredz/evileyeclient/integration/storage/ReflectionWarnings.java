package io.github.dirtyredz.evileyeclient.integration.storage;

import io.github.dirtyredz.evileyeclient.EvilEyeClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * One WARN per reflective failure of a storage-mod adapter. The adapters are inert when the other mod changes its API;
 * without this log that miss is invisible (0.11.0 shipped with no way to tell). Never logs the same key twice.
 */
public final class ReflectionWarnings {
    private static final Logger LOGGER = LoggerFactory.getLogger(EvilEyeClient.MOD_ID);
    private static final Set<String> SEEN = ConcurrentHashMap.newKeySet();

    private ReflectionWarnings() {
    }

    /** Logs {@code what} and the failure once per {@code key}; later calls with the same key are silent. */
    public static void warnOnce(String key, String what, Throwable failure) {
        if (SEEN.add(key)) {
            LOGGER.warn("Storage tab adapter {}: {} - the tab stays hidden/inert ({})", key, what, failure.toString());
        }
    }

    /** Logs that a looked-up class, method or field is missing, once per {@code key}. */
    public static void warnOnce(String key, String what) {
        if (SEEN.add(key)) {
            LOGGER.warn("Storage tab adapter {}: {} - the tab stays hidden/inert", key, what);
        }
    }
}
