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
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidModel.class)
abstract class BowArmMixin {

    @Shadow @Final public ModelPart head;
    @Shadow @Final public ModelPart rightArm;
    @Shadow @Final public ModelPart leftArm;

    // 1.8 aims after the swing and the sneak, so neither moves the arms; the idle bob still follows
    @Inject(
            method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V",
            slice = @Slice(from = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/HumanoidModel;setupAttackAnimation(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V")),
            at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;rightArmPose:Lnet/minecraft/client/model/HumanoidModel$ArmPose;", ordinal = 0))
    private void cuttlefish$legacy(HumanoidRenderState state, CallbackInfo ci) {
        if (Setting.BOW_ARM.value().equals("modern")) return;
        boolean right = state.rightArmPose == HumanoidModel.ArmPose.BOW_AND_ARROW;
        if (!right && state.leftArmPose != HumanoidModel.ArmPose.BOW_AND_ARROW) return;
        rightArm.zRot = 0;
        leftArm.zRot = 0;
        rightArm.yRot = -0.1F + head.yRot - (right ? 0 : 0.4F);
        leftArm.yRot = 0.1F + head.yRot + (right ? 0.4F : 0);
        rightArm.xRot = (float) (-Math.PI / 2) + head.xRot;
        leftArm.xRot = (float) (-Math.PI / 2) + head.xRot;
    }
}
