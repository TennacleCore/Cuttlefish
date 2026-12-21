package io.github.term4.cuttlefish.mixin.look;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.term4.cuttlefish.look.Fog;
import io.github.term4.cuttlefish.look.Water;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.client.renderer.fog.environment.FogEnvironment;
import net.minecraft.world.entity.Entity;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
//? if >=26.3 {
import org.joml.Vector3f;
import org.joml.Vector3fc;
//?} else {
/*import net.minecraft.util.ARGB;
*///?}

@Mixin(FogRenderer.class)
abstract class FogMixin {

    //? if >=26.4 {
    private static final String CLAMP = "Ljava/lang/Math;clamp(FFF)F";
    //?} else {
    /*private static final String CLAMP = "Lnet/minecraft/util/Mth;clamp(FFF)F";
    *///?}

    @WrapOperation(method = "setupFog", at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/fog/FogData;renderDistanceEnd:F", opcode = Opcodes.PUTFIELD))
    private void cuttlefish$legacy(FogData fog, float end, Operation<Void> original) {
        original.call(fog, end);
        if (Fog.legacy()) fog.renderDistanceStart = end * 0.75F;
    }

    //? if >=26.3 {
    @WrapOperation(method = "computeFogColor", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/fog/environment/FogEnvironment;getBaseColor(Lnet/minecraft/client/multiplayer/ClientLevel;Lnet/minecraft/client/Camera;IF)Lorg/joml/Vector3fc;"))
    private Vector3fc cuttlefish$dim(FogEnvironment environment, ClientLevel level, Camera camera, int distance, float partialTicks, Operation<Vector3fc> original) {
        Vector3fc color = original.call(environment, level, camera, distance, partialTicks);
        return Fog.legacy() ? new Vector3f(color).mul(Fog.light(partialTicks)) : color;
    }
    //?} else {
    /*@WrapOperation(method = "computeFogColor", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/fog/environment/FogEnvironment;getBaseColor(Lnet/minecraft/client/multiplayer/ClientLevel;Lnet/minecraft/client/Camera;IF)I"))
    private int cuttlefish$dim(FogEnvironment environment, ClientLevel level, Camera camera, int distance, float partialTicks, Operation<Integer> original) {
        int color = original.call(environment, level, camera, distance, partialTicks);
        if (!Fog.legacy()) return color;
        float light = Fog.light(partialTicks);
        return ARGB.colorFromFloat(ARGB.alphaFloat(color), ARGB.redFloat(color) * light, ARGB.greenFloat(color) * light, ARGB.blueFloat(color) * light);
    }
    *///?}

    // the first clamp is the void's darkness, from the eye and the world's floor
    @WrapOperation(method = "computeFogColor", at = @At(value = "INVOKE", target = CLAMP, ordinal = 0))
    private float cuttlefish$void(float share, float min, float max, Operation<Float> original,
            @Local(argsOnly = true) Camera camera, @Local(argsOnly = true, ordinal = 0) float partialTicks, @Local(argsOnly = true) ClientLevel level) {
        Entity viewer = camera.entity();
        if (!Fog.legacy() || viewer == null) return original.call(share, min, max);
        return Fog.darkness(viewer, partialTicks, level.getLevelData().voidDarknessOnsetRange());
    }

    @ModifyExpressionValue(method = "computeFogColor", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getWaterVision()F"))
    private float cuttlefish$noBrightening(float vision) { return Water.legacy() ? 0 : vision; }
}
