package io.github.dirtyredz.evileyeclient;

import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

/**
 * Shared GameTest setup. These tests run on a dedicated server: they prove the mod loads there without
 * client classes, and they exercise the common-side logic (merge keys, food values, effect ordering,
 * description coverage) against real game objects.
 */
public final class GameTestFixtures {
    /** 4x3x4 empty template. */
    public static final String EMPTY = "empty";

    private GameTestFixtures() {
    }

    public static void check(boolean condition, String message) {
        if (!condition) {
            throw new GameTestAssertException(message);
        }
    }

    /** A clean fake server player standing in the test area. */
    public static ServerPlayer player(GameTestHelper helper, String name) {
        ServerLevel level = helper.getLevel();
        UUID id = UUID.nameUUIDFromBytes(("evileye_client:" + name).getBytes(StandardCharsets.UTF_8));
        ServerPlayer player = FakePlayerFactory.get(level, new GameProfile(id, "eec_" + name));
        player.getInventory().clearContent();
        player.removeAllEffects();
        player.getAbilities().invulnerable = false;
        player.getAbilities().instabuild = false;
        player.setHealth(player.getMaxHealth());
        player.getFoodData().setFoodLevel(20);
        player.getFoodData().setSaturation(5F);
        BlockPos origin = helper.absolutePos(new BlockPos(0, 1, 0));
        player.moveTo(origin.getX() + 0.5, origin.getY(), origin.getZ() + 0.5);
        return player;
    }
}
