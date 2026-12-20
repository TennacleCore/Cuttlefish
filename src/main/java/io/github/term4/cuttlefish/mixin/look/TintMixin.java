package io.github.term4.cuttlefish.mixin.look;

import com.llamalad7.mixinextras.sugar.Local;
import io.github.term4.cuttlefish.Setting;
import net.minecraft.client.renderer.texture.OverlayTexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(OverlayTexture.class)
abstract class TintMixin {

    /** Rows 4 to 7 hold 1.7's red, unused by vanilla, which reads row 3. */
    @Unique
    private static final int LEGACY_ROW = 6;

    @ModifyArg(method = "<init>", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/NativeImage;setPixel(III)V", ordinal = 0), index = 2)
    private int cuttlefish$legacyRed(int color, @Local(ordinal = 0) int row) {
        // 40% red over the body, where modern mixes in 30%
        return row >= 4 && row < 8 ? 0x99FF0000 : color;
    }

    @Inject(method = "v", at = @At("HEAD"), cancellable = true)
    private static void cuttlefish$legacyRow(boolean hurt, CallbackInfoReturnable<Integer> cir) {
        if (hurt && Setting.HURT_TINT.value().equals("1.7")) cir.setReturnValue(LEGACY_ROW);
    }
}
