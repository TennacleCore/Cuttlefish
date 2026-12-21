package io.github.term4.cuttlefish.mixin.place;

import io.github.term4.cuttlefish.rule.Rule;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.FireChargeItem;
import net.minecraft.world.item.context.UseOnContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FireChargeItem.class)
abstract class FireChargeMixin {

    // still a success: the click is sent and the arm swings
    @Inject(method = "useOn", at = @At("HEAD"), cancellable = true)
    private void cuttlefish$wait(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
        if (Rule.LEGACY_FIRE_CHARGE.on() && context.getLevel().isClientSide()) cir.setReturnValue(InteractionResult.SUCCESS);
    }
}
