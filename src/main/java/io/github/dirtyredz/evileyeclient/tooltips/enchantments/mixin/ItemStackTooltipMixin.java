package io.github.dirtyredz.evileyeclient.tooltips.enchantments.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import io.github.dirtyredz.evileyeclient.tooltips.enchantments.EnchantmentDescriptions;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.spongepowered.asm.mixin.Mixin;

import java.util.ArrayList;
import java.util.List;

/**
 * Marks which stack's tooltip is being built (descriptions depend on the stack: books only, Shift), and
 * appends the "hold Shift" hint when descriptions are hidden behind Shift.
 */
@Mixin(ItemStack.class)
abstract class ItemStackTooltipMixin {
    @WrapMethod(method = "getTooltipLines")
    private List<Component> evileye_client$tooltipContext(Item.TooltipContext context, Player player, TooltipFlag flag,
                                                          Operation<List<Component>> original) {
        ItemStack self = (ItemStack) (Object) this;
        ItemStack previous = EnchantmentDescriptions.enter(self);
        try {
            List<Component> lines = original.call(context, player, flag);
            if (!lines.isEmpty() && EnchantmentDescriptions.wantsShiftHint(self)) {
                // The list may be immutable (hidden tooltips); never add to it in place.
                List<Component> withHint = new ArrayList<>(lines);
                withHint.add(EnchantmentDescriptions.shiftHint());
                return withHint;
            }
            return lines;
        } finally {
            EnchantmentDescriptions.leave(previous);
        }
    }
}
