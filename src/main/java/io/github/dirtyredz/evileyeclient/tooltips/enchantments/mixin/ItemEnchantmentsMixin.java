package io.github.dirtyredz.evileyeclient.tooltips.enchantments.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.dirtyredz.evileyeclient.tooltips.enchantments.EnchantmentDescriptions;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.function.Consumer;

/**
 * Adds a description line under each enchantment line. The enchantment and level are taken from the
 * {@code Enchantment.getFullname} call that builds the line (both tooltip loops make one), and the
 * description is emitted right after that line is accepted. No local-variable capture.
 */
@Mixin(ItemEnchantments.class)
abstract class ItemEnchantmentsMixin {
    @Unique
    private static Holder<Enchantment> evileye_client$pending;
    @Unique
    private static int evileye_client$pendingLevel;

    @WrapOperation(method = "addToTooltip", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/enchantment/Enchantment;getFullname(Lnet/minecraft/core/Holder;I)Lnet/minecraft/network/chat/Component;"))
    private Component evileye_client$rememberEnchantment(Holder<Enchantment> enchantment, int level, Operation<Component> original) {
        evileye_client$pending = enchantment;
        evileye_client$pendingLevel = level;
        return original.call(enchantment, level);
    }

    @WrapOperation(method = "addToTooltip", at = @At(value = "INVOKE", target = "Ljava/util/function/Consumer;accept(Ljava/lang/Object;)V"))
    private void evileye_client$describeEnchantment(Consumer<Object> lines, Object line, Operation<Void> original) {
        original.call(lines, line);
        Holder<Enchantment> enchantment = evileye_client$pending;
        evileye_client$pending = null;
        if (enchantment != null && EnchantmentDescriptions.active()) {
            EnchantmentDescriptions.describe(enchantment, evileye_client$pendingLevel).ifPresent(lines::accept);
        }
    }
}
