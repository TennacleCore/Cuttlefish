package io.github.term4.cuttlefish.mixin.look;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import io.github.term4.cuttlefish.Setting;
import net.minecraft.client.TextureFilteringMethod;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.objectweb.asm.Opcodes;

/** No RGSS for 1.8's block textures, whatever the video setting. */
@Mixin(GameRenderer.class)
abstract class RgssMixin {

    @ModifyExpressionValue(method = "render", at = @At(value = "FIELD", target = "Lnet/minecraft/client/TextureFilteringMethod;RGSS:Lnet/minecraft/client/TextureFilteringMethod;", opcode = Opcodes.GETSTATIC))
    private TextureFilteringMethod cuttlefish$rgss(TextureFilteringMethod rgss) {
        return Setting.BLOCK_TEXTURES.value().equals("1.8") ? null : rgss;
    }
}
