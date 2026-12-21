package io.github.term4.cuttlefish.mixin.look;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import io.github.term4.cuttlefish.look.FlatHead;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.SkullBlockRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.client.renderer.rendertype.RenderType;

@Mixin(SkullBlockRenderer.class)
abstract class FlatSkullMixin {

    @Inject(method = "submitSkull", at = @At("HEAD"), cancellable = true)
    private static void cuttlefish$flat(CallbackInfo ci, @Local(argsOnly = true) PoseStack pose, @Local(argsOnly = true) SubmitNodeCollector out,
                                        @Local(argsOnly = true) RenderType type, @Local(argsOnly = true, ordinal = 0) int light) {
        int tall = FlatHead.drawing;
        if (tall == 0) return;
        out.submitCustomGeometry(pose, type, (at, vertices) -> FlatHead.draw(at, vertices, light, tall));
        ci.cancel();
    }
}
