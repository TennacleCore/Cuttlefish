package io.github.term4.cuttlefish.mixin.look;

import io.github.term4.cuttlefish.look.Title;
import net.minecraft.client.gui.components.LogoRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(LogoRenderer.class)
abstract class LogoMixin {

    //? if >=26.2 {
    private static final String DRAW = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IFI)V";
    private static final String BLIT = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit";
    //?} else {
    /*private static final String DRAW = "renderLogo(Lnet/minecraft/client/gui/GuiGraphics;IFI)V";
    private static final String BLIT = "Lnet/minecraft/client/gui/GuiGraphics;blit";
    *///?}

    // 1.8 has no edition badge
    @ModifyArg(method = DRAW, at = @At(value = "INVOKE", target = BLIT, ordinal = 1), index = 10)
    private int cuttlefish$noEdition(int color) { return Title.legacy() ? 0 : color; }
}
