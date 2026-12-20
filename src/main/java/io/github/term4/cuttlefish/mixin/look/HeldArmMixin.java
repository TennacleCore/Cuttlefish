package io.github.term4.cuttlefish.mixin.look;

import com.llamalad7.mixinextras.sugar.Local;
import io.github.term4.cuttlefish.look.HeldItem;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.HumanoidArm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandLayer.class)
abstract class HeldArmMixin {

    @Inject(method = "submitArmWithItem", at = @At("HEAD"))
    private void cuttlefish$enter(CallbackInfo ci, @Local(argsOnly = true) ArmedEntityRenderState state, @Local(argsOnly = true) HumanoidArm arm) {
        HeldItem.thirdPerson = state instanceof HumanoidRenderState humanoid && !humanoid.isBaby;
        if (((ItemInHandLayer<?, ?>) (Object) this).getParentModel() instanceof HumanoidModel<?> model) {
            ModelPart part = arm == HumanoidArm.RIGHT ? model.rightArm : model.leftArm;
            HeldItem.sneak(state instanceof HumanoidRenderState humanoid && humanoid.isCrouching, part.xRot, part.yRot, part.zRot);
        } else HeldItem.sneak(false, 0, 0, 0);
        HeldItem.blocking = (arm == HumanoidArm.RIGHT ? state.rightArmPose : state.leftArmPose) == HumanoidModel.ArmPose.BLOCK;
    }

    @Inject(method = "submitArmWithItem", at = @At("RETURN"))
    private void cuttlefish$leave(CallbackInfo ci) { HeldItem.thirdPerson = false; }
}
