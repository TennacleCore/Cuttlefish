package io.github.term4.cuttlefish.mixin.other;

import com.mojang.blaze3d.platform.Window;
import io.github.term4.cuttlefish.legacy.FullscreenHold;
import org.spongepowered.asm.mixin.Mixin;
//? if >=26.3 {
import org.spongepowered.asm.mixin.Shadow;
//?}
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Window.class)
abstract class FullscreenToggleMixin {

    //? if >=26.3 {
    @Shadow private boolean fullscreenRequested;

    @Inject(method = "setFullscreen", at = @At("HEAD"))
    private void cuttlefish$toggled(boolean fullscreen, CallbackInfo ci) {
        if (fullscreen != fullscreenRequested) FullscreenHold.toggled();
    }
    //?} else {
    /*@Inject(method = "toggleFullScreen", at = @At("HEAD"))
    private void cuttlefish$toggled(CallbackInfo ci) {
        FullscreenHold.toggled();
    }
    *///?}
}
