package io.github.term4.cuttlefish.mixin.look;

import com.llamalad7.mixinextras.sugar.Local;
import io.github.term4.cuttlefish.Setting;
import io.github.term4.cuttlefish.look.FlatHead;
import io.github.term4.cuttlefish.look.HeldShape;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.SpecialModelWrapper;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if >=26.2 {
import org.joml.Matrix4f;
import net.minecraft.client.resources.model.cuboid.ItemTransform;
//?} else {
/*import net.minecraft.client.renderer.block.model.ItemTransform;
*///?}

/** 1.7 heads: drawn like a generated item, in every hand and slot. */
@Mixin(SpecialModelWrapper.class)
abstract class FlatHeadMixin {

    @Inject(method = "update", at = @At("TAIL"))
    private void cuttlefish$flat(CallbackInfo ci, @Local(argsOnly = true) ItemStackRenderState output, @Local(argsOnly = true) ItemStack item,
                                 @Local(argsOnly = true) ItemDisplayContext context, @Local ItemStackRenderState.LayerRenderState layer) {
        if (!Setting.HELD_ITEM.value().equals("1.7")) return;
        int height = FlatHead.height(item, context);
        if (height == 0) return;
        ItemTransform transform = FlatHead.generated(context);
        //? if >=26.2 {
        layer.setItemTransform(transform != null ? transform : ItemTransform.NO_TRANSFORM);
        layer.setLocalTransform(new Matrix4f());
        //?} else {
        /*layer.setTransform(transform != null ? transform : ItemTransform.NO_TRANSFORM);
        *///?}
        layer.setUsesBlockLight(false);
        layer.setExtents(FlatHead.EXTENTS);
        ((HeldShape.Holder) output).cuttlefish$flat(height);
    }
}
