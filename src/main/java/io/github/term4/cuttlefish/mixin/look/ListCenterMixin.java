package io.github.term4.cuttlefish.mixin.look;

import io.github.term4.cuttlefish.look.ScreenLooks;
import net.minecraft.client.gui.components.AbstractScrollArea;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractScrollArea.class)
abstract class ListCenterMixin {

    @Shadow private double scrollAmount;

    @Shadow protected abstract int contentHeight();

    @Inject(method = "setScrollAmount", at = @At("HEAD"), cancellable = true)
    private void cuttlefish$center(double amount, CallbackInfo ci) {
        if (!(this instanceof ScreenLooks.CenteredList list) || !list.cuttlefish$centers() || !ScreenLooks.centeredLists()) return;
        int gap = contentHeight() - ((AbstractScrollArea) (Object) this).getHeight();
        if (gap >= 0) return;
        // 1.7 scrolls a short list back by half the gap, so it sits in the middle
        scrollAmount = gap / 2;
        ci.cancel();
    }
}
