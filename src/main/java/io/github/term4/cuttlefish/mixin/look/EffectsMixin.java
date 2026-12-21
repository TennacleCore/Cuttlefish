package io.github.term4.cuttlefish.mixin.look;

import io.github.term4.cuttlefish.look.InventoryLook;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.EffectsInInventory;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if >=26.2 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?} else {
/*import net.minecraft.client.gui.GuiGraphics;
*///?}

@Mixin(EffectsInInventory.class)
abstract class EffectsMixin {

    @Shadow @Final private AbstractContainerScreen<?> screen;

    //? if >=26.4 {
    @Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true)
    private void cuttlefish$left(GuiGraphicsExtractor graphics, CallbackInfo ci) {
    //?} else if >=26.2 {
    /*@Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true)
    private void cuttlefish$left(GuiGraphicsExtractor graphics, int mouseX, int mouseY, CallbackInfo ci) {
    *///?} else {
    /*@Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void cuttlefish$left(GuiGraphics graphics, int mouseX, int mouseY, CallbackInfo ci) {
    *///?}
        if (!InventoryLook.legacy()) return;
        ContainerSpotAccessor spot = (ContainerSpotAccessor) screen;
        InventoryLook.effects(graphics, screen.getFont(), spot.cuttlefish$left(), spot.cuttlefish$top());
        ci.cancel();
    }
}
