package io.github.term4.cuttlefish.mixin.look;

import io.github.term4.cuttlefish.Setting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
//? if >=26.2 {
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import org.objectweb.asm.Opcodes;

@Mixin(LevelExtractor.class)
//?} else {
/*import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(LevelRenderer.class)
*///?}
abstract class CloudsMixin {

    // only the overworld's own height; a server's custom one stays
    @Unique
    private static float cuttlefish$height(float height) {
        return Setting.CLOUDS.value().equals("1.8") && height == 192.33F ? 128.33F : height;
    }

    //? if >=26.2 {
    @WrapOperation(method = "extract", at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/state/level/LevelRenderState;cloudHeight:F", opcode = Opcodes.PUTFIELD))
    private void cuttlefish$legacy(LevelRenderState state, float height, Operation<Void> original) {
        original.call(state, cuttlefish$height(height));
    }
    //?} else {
    /*@ModifyArg(method = "renderLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/LevelRenderer;addCloudsPass(Lcom/mojang/blaze3d/framegraph/FrameGraphBuilder;Lnet/minecraft/client/CloudStatus;Lnet/minecraft/world/phys/Vec3;JFIF)V"), index = 6)
    private float cuttlefish$legacy(float height) { return cuttlefish$height(height); }
    *///?}
}
