package io.github.term4.cuttlefish.mixin.look;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
//? if >=26.4 {
import io.github.term4.cuttlefish.look.InventoryLook;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//?}

/** From 26.4, slots follow the screen only when its positions update. */
@Mixin(AbstractContainerScreen.class)
abstract class ContainerShiftMixin {

    //? if >=26.4 {
    @Shadow protected int leftPos;

    @Inject(method = "updateScreenPositions", at = @At("HEAD"))
    private void cuttlefish$shift(CallbackInfo ci) {
        if ((Object) this instanceof InventoryScreen && InventoryLook.legacy()) leftPos += InventoryLook.shift();
    }
    //?}
}
