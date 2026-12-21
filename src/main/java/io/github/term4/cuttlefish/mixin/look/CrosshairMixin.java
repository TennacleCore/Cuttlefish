package io.github.term4.cuttlefish.mixin.look;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.term4.cuttlefish.Setting;
import net.minecraft.client.CameraType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
//? if >=26.2 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;

@Mixin(Hud.class)
//?} else {
/*import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;

@Mixin(Gui.class)
*///?}
abstract class CrosshairMixin {

    //? if >=26.2 {
    private static final String DRAW = "extractCrosshair";
    private static final String BLIT = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite";
    //?} else {
    /*private static final String DRAW = "renderCrosshair";
    private static final String BLIT = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite";
    *///?}

    @ModifyExpressionValue(method = DRAW, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/CameraType;isFirstPerson()Z"))
    private boolean cuttlefish$thirdPerson(boolean firstPerson) { return firstPerson || legacy(); }

    // 1.8 centered from the middle, 1 pixel lower and further right on an even screen
    //? if >=26.2 {
    @ModifyArg(method = DRAW, at = @At(value = "INVOKE", target = BLIT, ordinal = 0), index = 2)
    private int cuttlefish$x(int x, @Local(argsOnly = true) GuiGraphicsExtractor graphics) { return legacy() ? graphics.guiWidth() / 2 - 7 : x; }

    @ModifyArg(method = DRAW, at = @At(value = "INVOKE", target = BLIT, ordinal = 0), index = 3)
    private int cuttlefish$y(int y, @Local(argsOnly = true) GuiGraphicsExtractor graphics) { return legacy() ? graphics.guiHeight() / 2 - 7 : y; }
    //?} else {
    /*@ModifyArg(method = DRAW, at = @At(value = "INVOKE", target = BLIT, ordinal = 0), index = 2)
    private int cuttlefish$x(int x, @Local(argsOnly = true) GuiGraphics graphics) { return legacy() ? graphics.guiWidth() / 2 - 7 : x; }

    @ModifyArg(method = DRAW, at = @At(value = "INVOKE", target = BLIT, ordinal = 0), index = 3)
    private int cuttlefish$y(int y, @Local(argsOnly = true) GuiGraphics graphics) { return legacy() ? graphics.guiHeight() / 2 - 7 : y; }
    *///?}

    private static boolean legacy() { return !Setting.CROSSHAIR.value().equals("modern"); }
}
