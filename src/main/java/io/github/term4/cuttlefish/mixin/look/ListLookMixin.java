package io.github.term4.cuttlefish.mixin.look;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.term4.cuttlefish.look.ScreenLooks;
import net.minecraft.client.gui.components.AbstractScrollArea;
import net.minecraft.client.gui.components.AbstractSelectionList;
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

@Mixin(AbstractSelectionList.class)
abstract class ListLookMixin implements ScreenLooks.CenteredList {

    //? if >=26.2 {
    private static final String ITEMS = "extractListItems", ITEM = "extractItem";
    //?} else {
    /*private static final String ITEMS = "renderListItems", ITEM = "renderItem";
    *///?}

    @Shadow protected boolean centerListVertically;

    @Override
    public boolean cuttlefish$centers() { return centerListVertically; }

    // 1.8 outlines the selected entry gray, focused or not
    @WrapOperation(method = ITEM, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/AbstractSelectionList;isFocused()Z"))
    private boolean cuttlefish$gray(AbstractSelectionList<?> list, Operation<Boolean> original) {
        return original.call(list) && !ScreenLooks.legacyWidgets();
    }

    // centering lives in setScrollAmount; a negative amount left over from 1.7 snaps back here too
    @Inject(method = ITEMS, at = @At("HEAD"))
    private void cuttlefish$center(CallbackInfo ci) {
        AbstractScrollArea area = (AbstractScrollArea) (Object) this;
        if (ScreenLooks.centeredLists() || area.scrollAmount() < 0) area.refreshScrollAmount();
    }

    @Inject(method = ITEMS, at = @At("TAIL"))
    //? if >=26.2 {
    private void cuttlefish$edges(CallbackInfo ci, @Local(argsOnly = true) GuiGraphicsExtractor g) {
    //?} else {
    /*private void cuttlefish$edges(CallbackInfo ci, @Local(argsOnly = true) GuiGraphics g) {
    *///?}
        if (!ScreenLooks.legacyWidgets()) return;
        AbstractScrollArea area = (AbstractScrollArea) (Object) this;
        int edge = ScreenLooks.LIST_EDGE;
        g.fillGradient(area.getX(), area.getY(), area.getRight(), area.getY() + edge, 0xFF000000, 0);
        g.fillGradient(area.getX(), area.getBottom() - edge, area.getRight(), area.getBottom(), 0, 0xFF000000);
    }
}
