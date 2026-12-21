package io.github.term4.cuttlefish.mixin.look;

import io.github.term4.cuttlefish.look.Water;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
//? if >=26.3 {
import net.minecraft.client.renderer.extract.LevelExtractor;

@Mixin(LevelExtractor.class)
//?} else {
/*import net.minecraft.client.renderer.ScreenEffectRenderer;

@Mixin(ScreenEffectRenderer.class)
*///?}
abstract class WaterOverlayMixin {

    //? if >=26.3 {
    @ModifyArg(method = "extractPlayerState", index = 0, at = @At(value = "INVOKE", target = "Lnet/minecraft/util/ARGB;colorFromFloat(FFFF)I"))
    private float cuttlefish$alpha(float alpha) { return Water.overlay(alpha); }
    //?} else if >=26.2 {
    /*@ModifyArg(method = "submitWater", index = 0, at = @At(value = "INVOKE", target = "Lnet/minecraft/util/ARGB;colorFromFloat(FFFF)I"))
    private static float cuttlefish$alpha(float alpha) { return Water.overlay(alpha); }
    *///?} else {
    /*@ModifyArg(method = "renderWater", index = 0, at = @At(value = "INVOKE", target = "Lnet/minecraft/util/ARGB;colorFromFloat(FFFF)I"))
    private static float cuttlefish$alpha(float alpha) { return Water.overlay(alpha); }
    *///?}
}
