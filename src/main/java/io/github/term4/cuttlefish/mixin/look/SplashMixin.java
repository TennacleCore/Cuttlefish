package io.github.term4.cuttlefish.mixin.look;

import io.github.term4.cuttlefish.look.Title;
import net.minecraft.client.gui.components.SplashRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(SplashRenderer.class)
abstract class SplashMixin {

    //? if >=26.2 {
    private static final String DRAW = "extractRenderState";
    //?} else {
    /*private static final String DRAW = "render";
    *///?}
    private static final String TRANSLATE = "Lorg/joml/Matrix3x2f;translate(FF)Lorg/joml/Matrix3x2f;";

    @ModifyArg(method = DRAW, at = @At(value = "INVOKE", target = TRANSLATE), index = 0)
    private float cuttlefish$x(float x) { return Title.legacy() ? x - 123 + Title.SPLASH_X : x; }

    @ModifyArg(method = DRAW, at = @At(value = "INVOKE", target = TRANSLATE), index = 1)
    private float cuttlefish$y(float y) { return Title.legacy() ? Title.SPLASH_Y : y; }
}
