package io.github.term4.cuttlefish.mixin.look;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import io.github.term4.cuttlefish.Setting;
import net.minecraft.client.gui.screens.LoadingOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if >=26.4 {
import net.minecraft.client.gui.GuiPipeline;
//?} else if >=26.3 {
/*import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.renderer.RenderPipelines;
*///?} else {
/*import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.renderer.RenderPipelines;
*///?}

@Mixin(LoadingOverlay.class)
abstract class LoadingMixin {

    //? if >=26.2 {
    private static final String DRAW = "extractRenderState";
    private static final String BAR = "extractProgressBar";
    //?} else {
    /*private static final String DRAW = "render";
    private static final String BAR = "drawProgressBar";
    *///?}
    private static final int WHITE = 0xFFFFFFFF;
    private static final int LOGO_RED = 0xEF323D;

    @ModifyExpressionValue(method = DRAW, at = @At(value = "INVOKE", target = "Ljava/util/function/IntSupplier;getAsInt()I"))
    private int cuttlefish$background(int color) { return legacy() ? WHITE : color; }

    // modern adds the white logo onto its red; over white that adds nothing
    //? if >=26.4 {
    @ModifyExpressionValue(method = DRAW, at = @At(value = "FIELD", target = "Lnet/minecraft/client/gui/GuiPipeline;MOJANG_LOGO:Lnet/minecraft/client/gui/GuiPipeline;"))
    private GuiPipeline cuttlefish$blend(GuiPipeline pipeline) { return legacy() ? GuiPipeline.TEXTURED : pipeline; }
    //?} else if >=26.3 {
    /*@ModifyExpressionValue(method = DRAW, at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/RenderPipelines;MOJANG_LOGO:Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;"))
    private RenderPipeline cuttlefish$blend(RenderPipeline pipeline) { return legacy() ? RenderPipelines.GUI_TEXTURED : pipeline; }
    *///?} else {
    /*@ModifyExpressionValue(method = DRAW, at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/RenderPipelines;MOJANG_LOGO:Lcom/mojang/blaze3d/pipeline/RenderPipeline;"))
    private RenderPipeline cuttlefish$blend(RenderPipeline pipeline) { return legacy() ? RenderPipelines.GUI_TEXTURED : pipeline; }
    *///?}

    @ModifyExpressionValue(method = DRAW, at = @At(value = "INVOKE", target = "Lnet/minecraft/util/ARGB;white(F)I"))
    private int cuttlefish$logo(int color) { return legacy() ? color & 0xFF000000 | LOGO_RED : color; }

    @Inject(method = BAR, at = @At("HEAD"), cancellable = true)
    private void cuttlefish$noBar(CallbackInfo ci) {
        if (legacy()) ci.cancel();
    }

    private static boolean legacy() { return !Setting.LOADING.value().equals("modern"); }
}
