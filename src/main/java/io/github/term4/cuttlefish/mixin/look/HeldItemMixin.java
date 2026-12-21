package io.github.term4.cuttlefish.mixin.look;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import io.github.term4.cuttlefish.look.HeldItem;
import io.github.term4.cuttlefish.look.HeldShape;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
//? if >=26.2 {
import net.minecraft.client.resources.model.cuboid.ItemTransform;
//?} else {
/*import net.minecraft.client.renderer.block.model.ItemTransform;
*///?}

@Mixin(ItemStackRenderState.LayerRenderState.class)
abstract class HeldItemMixin {

    @Shadow(aliases = "field_55345") @Final ItemStackRenderState this$0;

    //? if >=26.2 {
    @WrapOperation(method = "applyTransform", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/resources/model/cuboid/ItemTransform;apply(ZLcom/mojang/blaze3d/vertex/PoseStack$Pose;)V"))
    //?} else {
    /*@WrapOperation(method = "submit", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/block/model/ItemTransform;apply(ZLcom/mojang/blaze3d/vertex/PoseStack$Pose;)V"))
    *///?}
    private void cuttlefish$legacy(ItemTransform transform, boolean left, PoseStack.Pose pose, Operation<Void> original) {
        Matrix4f held = HeldItem.matrix(transform.rotation(), transform.translation(), transform.scale(), left,
                ((HeldShape.Holder) this$0).cuttlefish$shape());
        if (held == null) {
            original.call(transform, left, pose);
            return;
        }
        pose.mulPose(held);
        pose.translate(-0.5F, -0.5F, -0.5F);
    }
}
