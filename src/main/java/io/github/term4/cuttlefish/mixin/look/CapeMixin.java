package io.github.term4.cuttlefish.mixin.look;

import io.github.term4.cuttlefish.Setting;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerCapeModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerCapeModel.class)
abstract class CapeMixin extends HumanoidModel<AvatarRenderState> {

    @Shadow @Final private ModelPart cape;

    private CapeMixin() { super(null); }

    // 1.7 and 1.8 hang the cape off the model, not the body, and add 25 degrees for sneaking
    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V", at = @At("TAIL"))
    private void cuttlefish$legacy(AvatarRenderState state, CallbackInfo ci) {
        if (!Setting.CAPE.value().equals("1.8")) return;
        float deg = (float) (Math.PI / 180);
        float lean = 6 + state.capeLean / 2 + state.capeFlap + (state.isCrouching ? 25 : 0);
        Quaternionf old = new Quaternionf().rotationX(lean * deg).rotateZ(state.capeLean2 / 2 * deg).rotateY((180 - state.capeLean2 / 2) * deg);
        Quaternionf unbody = new Quaternionf().rotationZYX(body.zRot, body.yRot, body.xRot).conjugate();
        // 1.8 sneaking: the cape's own point drops 2 after the tilt; the model's 3.2 drop skips the cape layer
        Vector3f hang = old.transform(new Vector3f(0, state.isCrouching ? 2 : 0, 0));
        Vector3f pivot = unbody.transform(new Vector3f(hang.x - body.x, hang.y - body.y, hang.z + 2 - body.z));
        Vector3f angles = unbody.mul(old).getEulerAnglesZYX(new Vector3f());
        cape.x = pivot.x;
        cape.y = pivot.y;
        cape.z = pivot.z;
        cape.xRot = angles.x;
        cape.yRot = angles.y;
        cape.zRot = angles.z;
    }
}
