package io.github.term4.cuttlefish.mixin.look;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.term4.cuttlefish.look.ItemLooks;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemStack.class)
abstract class RarityMixin {

    @ModifyReturnValue(method = "getRarity", at = @At("RETURN"))
    private Rarity cuttlefish$legacy(Rarity rarity) { return ItemLooks.rarity((ItemStack) (Object) this, rarity); }
}
