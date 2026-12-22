package io.github.term4.cuttlefish.mixin.hand;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import io.github.term4.cuttlefish.look.DigUse;
import io.github.term4.cuttlefish.rule.Rule;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** The gates 1.8 added around clicks; 1.7 had none of them. */
@Mixin(Minecraft.class)
abstract class OldClicksMixin {

    @ModifyExpressionValue(method = "startUseItem", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;isDestroying()Z"))
    private boolean cuttlefish$useWhileMining(boolean mining) { return mining && !Rule.LEFT_CLICK_ITEM_USE.on() && !DigUse.startsUse(); }

    @ModifyExpressionValue(method = "continueAttack", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;isUsingItem()Z"))
    private boolean cuttlefish$mineWhileUsing(boolean using) { return using && !Rule.MINING_ITEM_USE.on(); }

    // ordinal 0 is a missing hit result, which 1.7 still waits on
    @ModifyExpressionValue(method = "startAttack", at = @At(value = "INVOKE", ordinal = 1,
            target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;hasMissTime()Z"))
    private boolean cuttlefish$noMissWait(boolean waits) { return waits && !Rule.MISS_PENALTY.on(); }
}
