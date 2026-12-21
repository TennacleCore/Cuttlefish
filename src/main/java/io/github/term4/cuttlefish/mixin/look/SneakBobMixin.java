package io.github.term4.cuttlefish.mixin.look;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import io.github.term4.cuttlefish.Setting;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LocalPlayer.class)
abstract class SneakBobMixin {

    // 1.8 walks no distance while sneaking on the ground or flying, judged before the move
    @Inject(method = "move", at = @At("HEAD"))
    private void cuttlefish$still(CallbackInfo ci, @Share("still") LocalBooleanRef still) {
        LocalPlayer self = (LocalPlayer) (Object) this;
        still.set(self.onGround() && self.isShiftKeyDown() || self.getAbilities().flying);
    }

    @WrapOperation(method = "move", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;addWalkedDistance(F)V"))
    private void cuttlefish$legacy(LocalPlayer self, float distance, Operation<Void> original, @Share("still") LocalBooleanRef still) {
        if (!still.get() || Setting.HAND_BOB.value().equals("modern")) original.call(self, distance);
    }
}
