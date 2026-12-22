package io.github.term4.cuttlefish.mixin.look;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.term4.cuttlefish.look.Title;
import net.minecraft.client.renderer.CubeMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
//? if >=26.2 {
import net.minecraft.client.gui.render.GuiRenderer;
//?} else {
/*import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.PanoramaRenderer;
*///?}

//? if >=26.2 {
@Mixin(GuiRenderer.class)
//?} else {
/*@Mixin(PanoramaRenderer.class)
*///?}
abstract class PanoramaMixin {

    //? if >=26.2 {
    @WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/CubeMap;render(FF)V"))
    private void cuttlefish$nod(CubeMap cube, float pitch, float spin, Operation<Void> original) {
        original.call(Title.panorama(cube), Title.legacy() ? Title.pitch(spin) : pitch, spin);
    }
    //?} else {
    /*@WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/CubeMap;render(Lnet/minecraft/client/Minecraft;FF)V"))
    private void cuttlefish$nod(CubeMap cube, Minecraft client, float pitch, float spin, Operation<Void> original) {
        original.call(Title.panorama(cube), client, Title.legacy() ? Title.pitch(spin) : pitch, spin);
    }
    *///?}
}
