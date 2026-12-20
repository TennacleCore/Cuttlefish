package io.github.term4.cuttlefish.mixin.look;

import io.github.term4.cuttlefish.Setting;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidModel.class)
abstract class BlockArmMixin {

    @Shadow @Final public ModelPart head;
    @Shadow @Final public ModelPart rightArm;
    @Shadow @Final public ModelPart leftArm;

    // modern's blocking arm follows the head; 1.7 also skips the 30 degree inward turn
    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V", at = @At("TAIL"))
    private void cuttlefish$legacy(HumanoidRenderState state, CallbackInfo ci) {
        String version = Setting.HELD_ITEM.value();
        if (version.equals("modern")) return;
        if (state.rightArmPose == HumanoidModel.ArmPose.BLOCK) unturn(rightArm, 1, version);
        if (state.leftArmPose == HumanoidModel.ArmPose.BLOCK) unturn(leftArm, -1, version);
    }

    private void unturn(ModelPart arm, int side, String version) {
        arm.xRot -= Math.clamp(head.xRot, (float) (-Math.PI * 4 / 9), 0.43633232F);
        arm.yRot -= Math.clamp(head.yRot, (float) (-Math.PI / 6), (float) (Math.PI / 6));
        if (version.equals("1.7")) arm.yRot += side * (float) (Math.PI / 6);
    }
}
