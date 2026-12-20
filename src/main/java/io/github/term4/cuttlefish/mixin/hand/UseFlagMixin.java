package io.github.term4.cuttlefish.mixin.hand;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import io.github.term4.cuttlefish.rule.Rule;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LocalPlayer.class)
abstract class UseFlagMixin {

    // ordinal 0 asks for the flags of a use, 1 for gliding
    @ModifyExpressionValue(method = "onSyncedDataUpdated", at = @At(value = "INVOKE", ordinal = 0, target =
            "Lnet/minecraft/network/syncher/EntityDataAccessor;equals(Ljava/lang/Object;)Z"))
    private boolean cuttlefish$ownUse(boolean aboutUse) { return aboutUse && !Rule.LEGACY_ITEM_USE.on(); }
}
