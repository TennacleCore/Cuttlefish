package io.github.term4.cuttlefish.mixin.look;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import io.github.term4.cuttlefish.look.NameTags;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if >=26.3 {
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.renderer.SubmitNodeCollection;

@Mixin(SubmitNodeCollection.class)
//?} else if >=26.2 {
/*import net.minecraft.client.renderer.SubmitNodeCollection;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(SubmitNodeCollection.class)
*///?} else {
/*import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(targets = "net.minecraft.client.renderer.feature.NameTagFeatureRenderer$Storage")
*///?}
abstract class NameTagMixin {

    //? if >=26.2 {
    private static final String TAG = "submitNameTag";
    //?} else {
    /*private static final String TAG = "add";
    *///?}

    @Inject(method = TAG, at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;scale(FFF)V", shift = At.Shift.AFTER))
    private void cuttlefish$grow(CallbackInfo ci, @Local(argsOnly = true) PoseStack poseStack) {
        if (NameTags.legacy()) poseStack.scale(NameTags.GROWTH, NameTags.GROWTH, NameTags.GROWTH);
    }

    //? if >=26.3 {
    @ModifyExpressionValue(method = TAG, at = @At(value = "INVOKE", target = "Ljava/lang/Math;max(FF)F"))
    private float cuttlefish$faint(float alpha) { return NameTags.legacy() ? (NameTags.FAINT_TEXT >>> 24) / 255F : alpha; }
    //?} else {
    /*@ModifyConstant(method = TAG, constant = @Constant(intValue = 0x80FFFFFF))
    private int cuttlefish$faint(int color) { return NameTags.legacy() ? NameTags.FAINT_TEXT : color; }
    *///?}
}
