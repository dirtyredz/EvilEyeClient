package io.github.dirtyredz.evileyeclient.integration.railways;

import java.lang.reflect.Field;
import java.util.Collection;
import java.util.Optional;
import net.minecraft.client.KeyMapping;

/**
 * Which key bindings Steam 'n' Rails declares as never conflicting with each other ({@code CRKeys.NON_CONFLICTING_KEYMAPPINGS}).
 * Railways is reached by reflection so this mod has no Railways dependency and its classes load only when asked.
 * Any lookup failure means "no exemption": the Controls screen then behaves as vanilla.
 */
public final class NonConflictingKeys {
    static final String RAILWAYS_KEYS_CLASS = "com.railwayteam.railways.registry.CRKeys";
    static final String FIELD = "NON_CONFLICTING_KEYMAPPINGS";

    private static volatile Collection<?> railways;
    private static volatile boolean resolved;

    private NonConflictingKeys() {}

    /** True when both bindings are in Railways' exempt set (vanilla then must not report them as conflicting). */
    public static boolean exempt(KeyMapping a, KeyMapping b) {
        return bothIn(railways(), a, b);
    }

    /** Pure rule: a pair is exempt only when both members belong to the set. */
    static boolean bothIn(Collection<?> set, Object a, Object b) {
        return set != null && set.contains(a) && set.contains(b);
    }

    /** Reads the static collection field {@code className.fieldName}; empty when the class, field or type is absent. */
    static Optional<Collection<?>> lookup(String className, String fieldName, ClassLoader loader) {
        try {
            Field field = Class.forName(className, true, loader).getField(fieldName);
            return field.get(null) instanceof Collection<?> c ? Optional.of(c) : Optional.empty();
        } catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
            return Optional.empty();
        }
    }

    private static Collection<?> railways() {
        if (!resolved) {
            railways = lookup(RAILWAYS_KEYS_CLASS, FIELD, NonConflictingKeys.class.getClassLoader()).orElse(null);
            resolved = railways != null;
        }
        return railways;
    }
}
