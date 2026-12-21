package io.github.term4.cuttlefish.mixin.look;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.term4.cuttlefish.look.Light;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if >=26.3 {
import com.mojang.renderpearl.api.textures.GpuTextureView;
//?} else {
/*import com.mojang.blaze3d.textures.GpuTextureView;
*///?}
//? if >=26.2 {
import net.minecraft.client.renderer.Lightmap;

@Mixin(Lightmap.class)
//?} else {
/*import net.minecraft.client.renderer.LightTexture;

@Mixin(LightTexture.class)
*///?}
abstract class LightmapMixin {

    //? if >=26.2 {
    @Inject(method = "render", at = @At("RETURN"))
    //?} else {
    /*@Inject(method = "updateLightTexture", at = @At("RETURN"))
    *///?}
    private void cuttlefish$legacy(CallbackInfo ci) { Light.update(); }

    @ModifyReturnValue(method = "getTextureView", at = @At("RETURN"))
    private GpuTextureView cuttlefish$swap(GpuTextureView view) {
        GpuTextureView legacy = Light.view();
        return legacy != null ? legacy : view;
    }
}
