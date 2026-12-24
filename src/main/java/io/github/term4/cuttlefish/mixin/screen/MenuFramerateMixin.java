package io.github.term4.cuttlefish.mixin.screen;

import com.mojang.blaze3d.platform.FramerateLimitTracker;
import io.github.term4.cuttlefish.screen.ui.Frame;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Out of a world vanilla caps menus at 60 fps; our menus ease their scrolling, so they get the player's own limit. */
@Mixin(FramerateLimitTracker.class)
abstract class MenuFramerateMixin {

    @Shadow @Final private Minecraft minecraft;
    @Shadow private int framerateLimit;

    @Inject(method = "getFramerateLimit", at = @At("RETURN"), cancellable = true)
    private void cuttlefish$ourMenus(CallbackInfoReturnable<Integer> cir) {
        //? if >=26.1 {
        Object screen = minecraft.gui.screen();
        //?} else {
        /*Object screen = minecraft.screen;
        *///?}
        if (cir.getReturnValueI() == 60 && minecraft.level == null && screen instanceof Frame) cir.setReturnValue(framerateLimit);
    }
}
