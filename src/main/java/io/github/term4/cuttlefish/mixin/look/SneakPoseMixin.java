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
abstract class SneakPoseMixin {

    @Shadow @Final public ModelPart head;
    @Shadow @Final public ModelPart body;
    @Shadow @Final public ModelPart rightArm;
    @Shadow @Final public ModelPart leftArm;
    @Shadow @Final public ModelPart rightLeg;
    @Shadow @Final public ModelPart leftLeg;

    // modern and 1.8 lower everything above the legs by 3.2 pixels; 1.7 raises the legs by 3 instead
    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V", at = @At("TAIL"))
    private void cuttlefish$legacy(HumanoidRenderState state, CallbackInfo ci) {
        if (!state.isCrouching || !Setting.SNEAK_POSE.value().equals("1.7")) return;
        for (ModelPart part : new ModelPart[] {head, body, rightArm, leftArm}) part.y -= 3.2F;
        rightLeg.y -= 3.0F;
        leftLeg.y -= 3.0F;
    }
}
