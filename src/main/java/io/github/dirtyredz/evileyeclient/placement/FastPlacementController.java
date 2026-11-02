package io.github.dirtyredz.evileyeclient.placement;

import io.github.dirtyredz.evileyeclient.config.ClientConfig;
import io.github.dirtyredz.evileyeclient.placement.mixin.MinecraftAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

public final class FastPlacementController {
    private final PlacementSequencePolicy sequence = new PlacementSequencePolicy();
    private BlockPos pending;
    private BlockState before;
    private Vec3 anchor;
    private InteractionHand hand;

    public void observe(PlayerInteractEvent.RightClickBlock event) {
        var game = Minecraft.getInstance();
        if (!PlacementInput.ready(game) || event.getEntity() != game.player || !PlacementInput.fastEnabled()
                || !game.options.keyUse.isDown() || !ReachAroundPlacement.eligibleItem(game, event.getHand())) return;
        var context = new BlockPlaceContext(game.player, event.getHand(), event.getItemStack(), event.getHitVec());
        pending = context.getClickedPos().immutable();
        before = game.level.getBlockState(pending);
        hand = event.getHand();
        if (!sequence.active()) anchor = event.getHitVec().getLocation();
    }

    public void tick(Minecraft game, boolean enabled) {
        if (!sequence.maintain(enabled, game.options.keyUse.isDown(), true,
                hand == null || ReachAroundPlacement.eligibleItem(game, hand))) { clear(); return; }
        if (pending != null) {
            var state = game.level.getBlockState(pending);
            if (state == before || state.isAir() || ClientConfig.placement().excluded(BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString())) {
                clear(); return;
            }
            sequence.confirmed(pending);
            pending = null;
        }
        if (!sequence.active() || anchor == null) return;
        if (game.level.isEmptyBlock(sequence.last()) || game.player.isUsingItem()
                || !PlacementRay.reaches(game.getCameraEntity(), game.player.blockInteractionRange(), sequence.target())) {
            clear(); return;
        }
        // Reserve vanilla's repeat slot while this controller attempts at most one placement per tick.
        ((MinecraftAccessor) game).evileye_client$placementDelay(4);
        var hit = new BlockHitResult(ReachAroundTarget.repeatPoint(sequence.last(), anchor),
                sequence.direction(), sequence.last(), false);
        if (!ReachAroundPlacement.use(game, hand, hit).consumesAction()) clear();
    }

    public boolean active() { return sequence.active(); }
    public void clear() { sequence.clear(); pending = null; before = null; anchor = null; hand = null; }
}
