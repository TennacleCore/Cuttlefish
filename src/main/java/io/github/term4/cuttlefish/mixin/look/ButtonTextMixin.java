package io.github.term4.cuttlefish.mixin.look;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.term4.cuttlefish.look.ScreenLooks;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractButton.class)
abstract class ButtonTextMixin {

    //? if >=26.2 {
    @WrapOperation(method = "extractDefaultLabel", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/AbstractButton;getMessage()Lnet/minecraft/network/chat/Component;"))
    //?} else {
    /*@WrapOperation(method = "renderDefaultLabel", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/AbstractButton;getMessage()Lnet/minecraft/network/chat/Component;"))
    *///?}
    private Component cuttlefish$color(AbstractButton button, Operation<Component> original) {
        Component message = original.call(button);
        if (!ScreenLooks.legacyWidgets()) return message;
        AbstractWidget widget = button;
        return message.copy().withColor(ScreenLooks.buttonColor(widget.active, widget.isHovered() || widget.isFocused()));
    }
}
