package io.github.term4.cuttlefish.mixin.look;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.term4.cuttlefish.look.ScreenLooks;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractSliderButton.class)
abstract class SliderTextMixin {

    //? if >=26.2 {
    @WrapOperation(method = "extractWidgetRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/AbstractSliderButton;getMessage()Lnet/minecraft/network/chat/Component;"))
    //?} else {
    /*@WrapOperation(method = "renderWidget", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/AbstractSliderButton;getMessage()Lnet/minecraft/network/chat/Component;"))
    *///?}
    private Component cuttlefish$color(AbstractSliderButton slider, Operation<Component> original) {
        Component message = original.call(slider);
        if (!ScreenLooks.legacyWidgets()) return message;
        AbstractWidget widget = slider;
        return message.copy().withColor(ScreenLooks.buttonColor(widget.active, widget.isHovered() || widget.isFocused()));
    }
}
