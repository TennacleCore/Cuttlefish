package io.github.term4.cuttlefish.mixin.look;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.term4.cuttlefish.look.ScreenLooks;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
//? if >=26.4 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.inventory.SlotWidget;

@Mixin(SlotWidget.class)
//?} else if >=26.3 {
/*import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

@Mixin(AbstractContainerScreen.class)
*///?} else if >=26.2 {
/*import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

@Mixin(AbstractContainerScreen.class)
*///?} else {
/*import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

@Mixin(AbstractContainerScreen.class)
*///?}
abstract class SlotHoverMixin {

    //? if >=26.4 {
    @Shadow @Final protected static Identifier SLOT_HIGHLIGHT_BACK_SPRITE;
    //?} else {
    /*@Shadow @Final private static Identifier SLOT_HIGHLIGHT_BACK_SPRITE;
    *///?}

    // modern's sprites sit 4 out from the item, behind and over it; 1.8 whitens the item's 16 over it
    //? if >=26.4 {
    @WrapOperation(method = "extractSlotHighlight", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIII)V"))
    private void cuttlefish$legacy(GuiGraphicsExtractor g, GuiPipeline pipeline, Identifier sprite, int x, int y, int w, int h, Operation<Void> original) {
    //?} else if >=26.3 {
    /*@WrapOperation(method = {"extractSlotHighlightBack", "extractSlotHighlightFront"}, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"))
    private void cuttlefish$legacy(GuiGraphicsExtractor g, RenderPipeline pipeline, Identifier sprite, int x, int y, int w, int h, Operation<Void> original) {
    *///?} else if >=26.2 {
    /*@WrapOperation(method = {"extractSlotHighlightBack", "extractSlotHighlightFront"}, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"))
    private void cuttlefish$legacy(GuiGraphicsExtractor g, RenderPipeline pipeline, Identifier sprite, int x, int y, int w, int h, Operation<Void> original) {
    *///?} else {
    /*@WrapOperation(method = {"renderSlotHighlightBack", "renderSlotHighlightFront"}, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"))
    private void cuttlefish$legacy(GuiGraphics g, RenderPipeline pipeline, Identifier sprite, int x, int y, int w, int h, Operation<Void> original) {
    *///?}
        if (!ScreenLooks.legacySlots()) original.call(g, pipeline, sprite, x, y, w, h);
        else if (sprite != SLOT_HIGHLIGHT_BACK_SPRITE) g.fill(x + 4, y + 4, x + 20, y + 20, ScreenLooks.SLOT_HOVER);
    }
}
