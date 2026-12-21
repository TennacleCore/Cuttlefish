package io.github.term4.cuttlefish.mixin.look;

import io.github.term4.cuttlefish.Setting;
import net.minecraft.client.gui.components.toasts.AdvancementToast;
import net.minecraft.client.gui.components.toasts.RecipeToast;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.ToastManager;
import net.minecraft.client.gui.components.toasts.TutorialToast;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ToastManager.class)
abstract class ToastMixin {

    // a 1.8 client never gets advancements: Via drops them
    @Inject(method = "addToast", at = @At("HEAD"), cancellable = true)
    private void cuttlefish$legacy(Toast toast, CallbackInfo ci) {
        if (!Setting.TOASTS.value().equals("modern")
                && (toast instanceof RecipeToast || toast instanceof TutorialToast || toast instanceof AdvancementToast)) ci.cancel();
    }
}
