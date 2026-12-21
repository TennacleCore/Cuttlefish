package io.github.term4.cuttlefish.mixin.look;

import io.github.term4.cuttlefish.look.Sky;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
//? if >=26.4 {
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
//?} else {
/*import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
*///?}

@Mixin(LevelRenderer.class)
abstract class SkyPassMixin {

    //? if >=26.4 {
    @ModifyReturnValue(method = "shouldRenderSky", at = @At("RETURN"))
    private boolean cuttlefish$near(boolean sky) { return sky && !Sky.hidden(); }
    //?} else {
    /*@Inject(method = "addSkyPass", at = @At("HEAD"), cancellable = true)
    private void cuttlefish$near(CallbackInfo ci) {
        if (Sky.hidden()) ci.cancel();
    }
    *///?}
}
