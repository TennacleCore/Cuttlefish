package io.github.term4.cuttlefish.mixin.look;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.term4.cuttlefish.look.ItemLooks;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if >=26.2 {
import net.minecraft.client.gui.GuiGraphicsExtractor;

@Mixin(GuiGraphicsExtractor.class)
//?} else {
/*import net.minecraft.client.gui.GuiGraphics;

@Mixin(GuiGraphics.class)
*///?}
abstract class ItemBarMixin {

    @Shadow public abstract void fill(int x0, int y0, int x1, int y1, int color);

    //? if >=26.2 {
    @Inject(method = "itemBar", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;getBarWidth()I"))
    //?} else {
    /*@Inject(method = "renderItemBar", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;getBarWidth()I"))
    *///?}
    private void cuttlefish$track(ItemStack stack, int x, int y, CallbackInfo ci) {
        if (ItemLooks.legacyBar(stack)) fill(x + 2, y + 13, x + 14, y + 14, ItemLooks.trackColor(stack));
    }

    //? if >=26.2 {
    @ModifyExpressionValue(method = "itemBar", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;getBarColor()I"))
    //?} else {
    /*@ModifyExpressionValue(method = "renderItemBar", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;getBarColor()I"))
    *///?}
    private int cuttlefish$color(int color, @Local(argsOnly = true) ItemStack stack) { return ItemLooks.legacyBar(stack) ? ItemLooks.barColor(stack) : color; }
}
