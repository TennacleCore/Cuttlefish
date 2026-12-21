package io.github.term4.cuttlefish.mixin.look;

import io.github.term4.cuttlefish.Setting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.FishingHookRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FishingHookRenderer.class)
abstract class RodLineMixin {

    // the selection box left 1.7 and 1.8 at 2, whatever the window size
    @ModifyVariable(method = "submit", at = @At("STORE"), ordinal = 3)
    private float cuttlefish$width(float width) {
        if (Setting.THIN_ROD_LINE.on()) return 1.0F;
        return Setting.ROD_LINE.value().equals("modern") ? width : 2.0F;
    }

    @Inject(method = "getPlayerHandPos", at = @At("HEAD"), cancellable = true)
    private void cuttlefish$legacy(Player owner, float swing, float partialTicks, CallbackInfoReturnable<Vec3> cir) {
        String version = Setting.ROD_LINE.value();
        if (version.equals("modern")) return;
        boolean old = version.equals("1.7");
        int side = FishingHookRenderer.getHoldingArm(owner) == HumanoidArm.RIGHT ? 1 : -1;
        Minecraft client = Minecraft.getInstance();
        if (owner == client.player && client.options.getCameraType().isFirstPerson()) {
            // a fixed spot by the eye, where modern goes by the field of view
            Vec3 hand = new Vec3(side * (old ? -0.5 : -0.36), 0.03, old ? 0.8 : 0.35)
                    .xRot(-owner.getViewXRot(partialTicks) * Mth.DEG_TO_RAD)
                    .yRot(-owner.getViewYRot(partialTicks) * Mth.DEG_TO_RAD)
                    .yRot(swing * 0.5F)
                    .xRot(-swing * 0.7F);
            cir.setReturnValue(owner.getEyePosition(partialTicks).add(hand));
        } else if (old) {
            float yaw = Mth.lerp(partialTicks, owner.yBodyRotO, owner.yBodyRot) * Mth.DEG_TO_RAD;
            double sin = Mth.sin(yaw), cos = Mth.cos(yaw), right = side * 0.35, forward = 0.85;
            cir.setReturnValue(owner.getEyePosition(partialTicks).add(-cos * right - sin * forward, -0.45, -sin * right + cos * forward));
        }
    }
}
