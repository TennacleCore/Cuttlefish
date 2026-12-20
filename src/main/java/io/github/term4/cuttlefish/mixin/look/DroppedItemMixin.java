package io.github.term4.cuttlefish.mixin.look;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import io.github.term4.cuttlefish.Setting;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(ItemEntityRenderer.class)
abstract class DroppedItemMixin {

    // 1.8 centers every model 0.25 above the bob; modern sets its bottom 1/16 above it
    @ModifyArg(method = "submit*", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V", ordinal = 0), index = 1)
    private float cuttlefish$height(float y, @Local AABB box) {
        if (!Setting.DROPPED_ITEMS.value().equals("1.8")) return y;
        return y + (float) box.minY - 0.0625F + 0.25F - (float) (box.minY + box.maxY) / 2;
    }

    // a flat stack: not centered, not spread
    @WrapWithCondition(method = "submitMultipleFromCount*", at = {
            @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V", ordinal = 1),
            @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V", ordinal = 3)})
    private static boolean cuttlefish$stack(PoseStack pose, float x, float y, float z) { return !Setting.DROPPED_ITEMS.value().equals("1.8"); }
}
