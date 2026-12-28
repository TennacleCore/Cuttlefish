package io.github.term4.cuttlefish.mixin.other;

import io.github.term4.cuttlefish.legacy.FullscreenHold;
import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyMapping.class)
abstract class FullscreenHoldMixin {

    @Inject(method = "setDown", at = @At("HEAD"), cancellable = true)
    private void cuttlefish$hold(boolean down, CallbackInfo ci) {
        if (FullscreenHold.keeps((KeyMapping) (Object) this, down)) ci.cancel();
    }

    // a screen lets go of everything, as 1.8's unPressAllKeys did
    @Inject(method = "releaseAll", at = @At("HEAD"))
    private static void cuttlefish$release(CallbackInfo ci) {
        FullscreenHold.clear();
    }
}
