package io.github.dirtyredz.evileyeclient.tooltips.enchantments;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.github.dirtyredz.evileyeclient.EvilEyeClient;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.enchantment.Enchantment;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static io.github.dirtyredz.evileyeclient.GameTestFixtures.EMPTY;
import static io.github.dirtyredz.evileyeclient.GameTestFixtures.check;

/**
 * Every enchantment the running game registers resolves to a description key this mod's own language
 * file provides (original text), so removing Enchantment Descriptions leaves no vanilla enchantment
 * undescribed. Modded enchantments ship their own keys; the lookup convention is unit-tested.
 */
@GameTestHolder(EvilEyeClient.MOD_ID)
@PrefixGameTestTemplate(false)
public final class DescriptionCoverageGameTests {
    private DescriptionCoverageGameTests() {
    }

    @GameTest(template = EMPTY)
    public static void everyRegisteredEnchantmentHasADescription(GameTestHelper helper) throws Exception {
        JsonObject lang;
        try (InputStream in = DescriptionCoverageGameTests.class.getResourceAsStream("/assets/evileye_client/lang/en_us.json")) {
            check(in != null, "en_us.json is packaged");
            lang = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
        }
        List<String> missing = new ArrayList<>();
        int count = 0;
        for (Holder.Reference<Enchantment> holder : helper.getLevel().registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT).listElements().toList()) {
            count++;
            ResourceKey<Enchantment> key = holder.key();
            String nameKey = holder.value().description().getContents() instanceof TranslatableContents t ? t.getKey() : null;
            boolean found = false;
            for (int level = 1; level <= holder.value().getMaxLevel() && !found; level++) {
                for (String candidate : DescriptionKeys.candidates(key.location().getNamespace(), key.location().getPath(), nameKey, level)) {
                    if (lang.has(candidate)) {
                        found = true;
                        break;
                    }
                }
            }
            if (!found) {
                missing.add(key.location().toString());
            }
        }
        check(count >= 42, "the vanilla enchantments are registered, got " + count);
        check(missing.isEmpty(), "enchantments without a description: " + missing);
        helper.succeed();
    }
}
