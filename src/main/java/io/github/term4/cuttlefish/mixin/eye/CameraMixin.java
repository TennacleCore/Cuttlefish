package io.github.term4.cuttlefish.mixin.eye;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import io.github.term4.cuttlefish.legacy.EyeGlide;
import io.github.term4.cuttlefish.legacy.SneakEyes;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import org.jspecify.annotations.Nullable;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Camera.class)
abstract class CameraMixin {

    //? if >=26.1 {
    private static final String PLACES = "alignWithEntity";
    //?} else {
    /*private static final String PLACES = "setup";
    *///?}

    @Shadow private Entity entity;

    @ModifyExpressionValue(method = PLACES, at = @At(value = "FIELD", opcode = Opcodes.GETFIELD, target = "Lnet/minecraft/client/Camera;eyeHeightOld:F"))
    private float cuttlefish$before(float height) {
        EyeGlide eye = cuttlefish$eye();
        return eye == null ? height : eye.before();
    }

    @ModifyExpressionValue(method = PLACES, at = @At(value = "FIELD", opcode = Opcodes.GETFIELD, target = "Lnet/minecraft/client/Camera;eyeHeight:F"))
    private float cuttlefish$now(float height) {
        EyeGlide eye = cuttlefish$eye();
        return eye == null ? height : eye.now();
    }

    @Unique
    private @Nullable EyeGlide cuttlefish$eye() { return entity instanceof SneakEyes eyes ? eyes.cuttlefish$camera() : null; }
}
