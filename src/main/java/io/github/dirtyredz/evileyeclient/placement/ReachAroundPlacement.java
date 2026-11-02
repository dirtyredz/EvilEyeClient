package io.github.dirtyredz.evileyeclient.placement;

import io.github.dirtyredz.evileyeclient.config.ClientConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;

public final class ReachAroundPlacement {
    private ReachAroundPlacement() {}

    public static boolean eligibleItem(Minecraft game, InteractionHand hand) {
        var stack = game.player.getItemInHand(hand);
        return stack.getItem() instanceof BlockItem item && !ClientConfig.placement().excluded(
                BuiltInRegistries.BLOCK.getKey(item.getBlock()).toString());
    }

    public static BlockHitResult target(Minecraft game) {
        var player = game.player;
        if (!ClientConfig.placement().reachAround() || game.hitResult == null) return null;
        var support = player.onGround() ? player.getOnPos() : player.blockPosition().below();
        if (!ReachAroundTarget.eligible(game.hitResult.getType() == HitResult.Type.MISS,
                player.getViewXRot(0), !game.level.isEmptyBlock(support))) return null;
        var facing = player.getDirection();
        if (!PlacementRay.reaches(player, player.blockInteractionRange(), support.relative(facing))) return null;
        var shape = game.level.getBlockState(support).getCollisionShape(game.level, support, CollisionContext.of(player));
        return new BlockHitResult(ReachAroundTarget.facePoint(support, facing,
                shape.min(Direction.Axis.Y), shape.max(Direction.Axis.Y), player.getY()), facing, support, false);
    }

    /** Uses prediction and the ordinary server packet. Sneaking is restored even if an interaction throws. */
    public static InteractionResult use(Minecraft game, InteractionHand hand, BlockHitResult hit) {
        var player = game.player;
        boolean temporarySneak = ClientConfig.placement().bypassUseBlock() && !player.input.shiftKeyDown;
        if (temporarySneak) {
            player.input.shiftKeyDown = true;
            player.connection.send(new ServerboundPlayerCommandPacket(player, ServerboundPlayerCommandPacket.Action.PRESS_SHIFT_KEY));
        }
        try {
            int count = player.getItemInHand(hand).getCount();
            var result = game.gameMode.useItemOn(player, hand, hit);
            if (result.shouldSwing()) {
                player.swing(hand);
                if (game.gameMode.hasInfiniteItems() || count != player.getItemInHand(hand).getCount()) {
                    game.gameRenderer.itemInHandRenderer.itemUsed(hand);
                }
            }
            return result;
        } finally {
            if (temporarySneak) {
                player.input.shiftKeyDown = false;
                player.connection.send(new ServerboundPlayerCommandPacket(player, ServerboundPlayerCommandPacket.Action.RELEASE_SHIFT_KEY));
            }
        }
    }
}
