package io.github.term4.cuttlefish.mixin.look;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.term4.cuttlefish.look.ScreenLooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
//? if >=26.4 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.debug.DebugGroupContents;

@Mixin(DebugGroupContents.class)
//?} else if >=26.2 {
/*import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.DebugScreenOverlay;

@Mixin(DebugScreenOverlay.class)
*///?} else {
/*import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.DebugScreenOverlay;

@Mixin(DebugScreenOverlay.class)
*///?}
abstract class DebugLookMixin {

    //? if >=26.4 {
    private static final String LINES = "extract";
    private static final String FILL = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;fill(IIIII)V";
    private static final String TEXT = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;text(Lnet/minecraft/client/gui/Font;Ljava/lang/String;IIIZ)V";
    private static final String COMPONENT = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;text(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIIZ)V";
    //?} else if >=26.2 {
    /*private static final String LINES = "extractLines";
    private static final String FILL = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;fill(IIIII)V";
    private static final String TEXT = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;text(Lnet/minecraft/client/gui/Font;Ljava/lang/String;IIIZ)V";
    *///?} else {
    /*private static final String LINES = "renderLines";
    private static final String FILL = "Lnet/minecraft/client/gui/GuiGraphics;fill(IIIII)V";
    private static final String TEXT = "Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Ljava/lang/String;IIIZ)V";
    *///?}

    @WrapOperation(method = LINES, at = @At(value = "INVOKE", target = FILL))
    //? if >=26.2 {
    private void cuttlefish$background(GuiGraphicsExtractor graphics, int x0, int y0, int x1, int y1, int color, Operation<Void> original) {
    //?} else {
    /*private void cuttlefish$background(GuiGraphics graphics, int x0, int y0, int x1, int y1, int color, Operation<Void> original) {
    *///?}
        if (!ScreenLooks.flatDebug()) original.call(graphics, x0, y0, x1, y1, color);
    }

    @ModifyArg(method = LINES, at = @At(value = "INVOKE", target = TEXT), index = 5)
    private boolean cuttlefish$shadow(boolean shadow) { return shadow || ScreenLooks.flatDebug(); }

    //? if >=26.4 {
    @ModifyArg(method = LINES, at = @At(value = "INVOKE", target = COMPONENT), index = 5)
    private boolean cuttlefish$factShadow(boolean shadow) { return shadow || ScreenLooks.flatDebug(); }
    //?}
}
