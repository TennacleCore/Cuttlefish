package io.github.term4.cuttlefish.mixin.hand;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.term4.cuttlefish.move.Moving;
import io.github.term4.cuttlefish.rule.Rule;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Whatever the server puts there is neither used nor drawn. */
@Mixin(LivingEntity.class)
abstract class OffhandMixin {

    @ModifyReturnValue(method = "getOffhandItem", at = @At("RETURN"))
    private ItemStack cuttlefish$empty(ItemStack item) { return cuttlefish$off() ? ItemStack.EMPTY : item; }

    @ModifyReturnValue(method = "getItemInHand", at = @At("RETURN"))
    private ItemStack cuttlefish$empty(ItemStack item, InteractionHand hand) {
        return hand == InteractionHand.OFF_HAND && cuttlefish$off() ? ItemStack.EMPTY : item;
    }

    private boolean cuttlefish$off() { return Rule.OFFHAND_OFF.on() && this instanceof Moving; }
}
