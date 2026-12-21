package io.github.term4.cuttlefish.mixin.look;

import com.llamalad7.mixinextras.sugar.Local;
import io.github.term4.cuttlefish.Setting;
import io.github.term4.cuttlefish.look.HeldShape;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemModelResolver.class)
abstract class HeldShapeResolverMixin {

    @Inject(method = "appendItemLayers", at = @At("HEAD"))
    private void cuttlefish$shape(CallbackInfo ci, @Local(argsOnly = true) ItemStackRenderState output, @Local(argsOnly = true) ItemStack item) {
        HeldShape shape = HeldShape.of(item);
        ((HeldShape.Holder) output).cuttlefish$shape(shape);
        // slots are drawn once and cached by these elements
        if (shape != HeldShape.NONE) output.appendModelIdentityElement("cuttlefish:held_item=" + Setting.HELD_ITEM.value());
    }
}
