package io.github.term4.cuttlefish.mixin.look;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.blaze3d.vertex.PoseStack;
import io.github.term4.cuttlefish.Setting;
import net.minecraft.client.renderer.entity.layers.CapeLayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(CapeLayer.class)
abstract class CapeArmorMixin {

    @WrapWithCondition(method = "submit*", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V"))
    private boolean cuttlefish$clearOfArmor(PoseStack pose, float x, float y, float z) { return !Setting.CAPE.value().equals("1.8"); }
}
