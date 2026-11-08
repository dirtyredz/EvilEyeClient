package io.github.dirtyredz.evileyeclient.integration.emi;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

/**
 * One log line per change of verdict, so a recipe fill that silently stays with EMI (or is taken over) leaves a trace in
 * the game log. EMI asks for the handler of every visible recipe every frame; only the first answer per menu and recipe,
 * and any later change of answer, is written.
 */
final class RecipeFillDiagnostics {
    private static final Logger LOGGER = LoggerFactory.getLogger("evileye_client/recipe_fill");
    private static final int MAX_RECIPES = 64;
    private static final Map<String, String> LAST = new HashMap<>();
    private static Object menu;

    private RecipeFillDiagnostics() {
    }

    /** Records {@code verdict} for {@code recipe} on {@code menuIdentity}; logs it when it is new or changed. */
    static void verdict(Object menuIdentity, int containerId, String recipe, String verdict) {
        if (menuIdentity != menu) {
            menu = menuIdentity;
            LAST.clear();
        }
        if (!verdict.equals(LAST.put(recipe, verdict)) && LAST.size() <= MAX_RECIPES) {
            LOGGER.info("Fill handler for {} on container {}: {}", recipe, containerId, verdict);
        }
    }
}
