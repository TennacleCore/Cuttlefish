package io.github.term4.cuttlefish.mixin.look;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.term4.cuttlefish.Setting;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EquipmentLayerRenderer.class)
abstract class ArmorTintMixin {

    @ModifyExpressionValue(method = "renderLayers*", require = 1, at = @At(value = "FIELD", opcode = Opcodes.GETSTATIC,
            target = "Lnet/minecraft/client/renderer/texture/OverlayTexture;NO_OVERLAY:I"))
    private int cuttlefish$hurt(int none, @Local(argsOnly = true) Object state) {
        if (!(state instanceof LivingEntityRenderState body) || !Setting.HURT_TINT.value().equals("1.7")) return none;
        return LivingEntityRenderer.getOverlayCoords(body, 0.0F);
    }
}
