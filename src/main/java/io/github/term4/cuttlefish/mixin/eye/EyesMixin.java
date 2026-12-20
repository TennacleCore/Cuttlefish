package io.github.term4.cuttlefish.mixin.eye;

import io.github.term4.cuttlefish.Setting;
import io.github.term4.cuttlefish.legacy.EyeGlide;
import io.github.term4.cuttlefish.legacy.SneakEyes;
import io.github.term4.cuttlefish.rule.Rule;
import net.minecraft.client.player.LocalPlayer;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LocalPlayer.class)
abstract class EyesMixin implements SneakEyes {

    @Unique private static final double MODERN = -1, SNAP = 0, GLIDE = 0.4;

    @Unique private final EyeGlide cuttlefish$aim = new EyeGlide();
    @Unique private final EyeGlide cuttlefish$camera = new EyeGlide();
    @Unique private double cuttlefish$aimEase = MODERN;
    @Unique private double cuttlefish$cameraEase = MODERN;

    @Inject(method = "tick", at = @At("TAIL"))
    private void cuttlefish$eyes(CallbackInfo ci) {
        LocalPlayer self = (LocalPlayer) (Object) this;
        float target = self.getEyeHeight(self.getPose());
        double server = Rule.LEGACY_SNEAK_HEIGHT.on() ? Math.max(SNAP, Rule.LEGACY_SNEAK_HEIGHT.get("ease")) : MODERN;
        cuttlefish$aimEase = server;
        cuttlefish$cameraEase = switch (Setting.SNEAK_CAMERA.value()) {
            case "1.8" -> SNAP;
            case "1.7" -> GLIDE;
            case "modern" -> MODERN;
            default -> server;
        };
        cuttlefish$aim.tick(target, cuttlefish$aimEase);
        cuttlefish$camera.tick(target, cuttlefish$cameraEase);
        if (cuttlefish$aimEase > SNAP) ((EyeHeightAccessor) this).cuttlefish$eyeHeight(cuttlefish$aim.now());
    }

    // the game's own aim snaps too
    @Override
    public @Nullable EyeGlide cuttlefish$aim() { return cuttlefish$aimEase > SNAP ? cuttlefish$aim : null; }

    @Override
    public @Nullable EyeGlide cuttlefish$camera() { return cuttlefish$cameraEase == MODERN ? null : cuttlefish$camera; }
}
