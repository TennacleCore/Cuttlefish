package io.github.term4.cuttlefish.mixin.look;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.term4.cuttlefish.look.ItemLooks;
import net.minecraft.client.renderer.item.properties.conditional.FishingRodCast;
import net.minecraft.client.renderer.item.properties.conditional.IsUsingItem;
import net.minecraft.world.item.ItemDisplayContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({IsUsingItem.class, FishingRodCast.class})
abstract class UseIconsMixin {

    @ModifyReturnValue(method = "get", at = @At("RETURN"))
    private boolean cuttlefish$inHandOnly(boolean used, @Local(argsOnly = true) ItemDisplayContext context) {
        return used && (context != ItemDisplayContext.GUI || ItemLooks.usedInInventory());
    }
}
