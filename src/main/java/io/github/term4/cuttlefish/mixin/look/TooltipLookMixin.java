package io.github.term4.cuttlefish.mixin.look;

import net.minecraft.client.gui.screens.inventory.tooltip.TooltipRenderUtil;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static io.github.term4.cuttlefish.look.ScreenLooks.*;
//? if >=26.2 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?} else {
/*import net.minecraft.client.gui.GuiGraphics;
*///?}

@Mixin(TooltipRenderUtil.class)
abstract class TooltipLookMixin {

    // a server's own tooltip style stays: 1.8 has none to stand in for it
    //? if >=26.2 {
    @Inject(method = "extractTooltipBackground", at = @At("HEAD"), cancellable = true)
    private static void cuttlefish$legacy(GuiGraphicsExtractor g, int x, int y, int w, int h, @Nullable Identifier style, CallbackInfo ci) {
    //?} else {
    /*@Inject(method = "renderTooltipBackground", at = @At("HEAD"), cancellable = true)
    private static void cuttlefish$legacy(GuiGraphics g, int x, int y, int w, int h, @Nullable Identifier style, CallbackInfo ci) {
    *///?}
        if (style != null || !legacyTooltips()) return;
        ci.cancel();
        g.fill(x - 3, y - 4, x + w + 3, y - 3, TOOLTIP);
        g.fill(x - 3, y + h + 3, x + w + 3, y + h + 4, TOOLTIP);
        g.fill(x - 3, y - 3, x + w + 3, y + h + 3, TOOLTIP);
        g.fill(x - 4, y - 3, x - 3, y + h + 3, TOOLTIP);
        g.fill(x + w + 3, y - 3, x + w + 4, y + h + 3, TOOLTIP);
        g.fillGradient(x - 3, y - 2, x - 2, y + h + 2, TOOLTIP_TOP, TOOLTIP_BOTTOM);
        g.fillGradient(x + w + 2, y - 2, x + w + 3, y + h + 2, TOOLTIP_TOP, TOOLTIP_BOTTOM);
        g.fill(x - 3, y - 3, x + w + 3, y - 2, TOOLTIP_TOP);
        g.fill(x - 3, y + h + 2, x + w + 3, y + h + 3, TOOLTIP_BOTTOM);
    }
}
