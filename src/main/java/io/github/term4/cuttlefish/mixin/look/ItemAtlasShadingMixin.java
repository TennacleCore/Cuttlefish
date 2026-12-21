package io.github.term4.cuttlefish.mixin.look;

import io.github.term4.cuttlefish.look.Shading;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.render.GuiRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GuiRenderer.class)
abstract class ItemAtlasShadingMixin {

    @Shadow private int cachedGuiScale;

    // a stale scale is the atlas's own redraw path
    @Inject(method = "getGuiScaleInvalidatingItemAtlasIfChanged", at = @At("HEAD"))
    private void cuttlefish$redraw(CallbackInfoReturnable<Integer> cir) {
        //? if >=26.2 {
        if (Shading.refresh(Minecraft.getInstance().gameRenderer.lighting())) cachedGuiScale = -1;
        //?} else {
        /*if (Shading.refresh(Minecraft.getInstance().gameRenderer.getLighting())) cachedGuiScale = -1;
        *///?}
    }
}
