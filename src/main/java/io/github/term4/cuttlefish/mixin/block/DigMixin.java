package io.github.term4.cuttlefish.mixin.block;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.term4.cuttlefish.block.LegacyMining;
import io.github.term4.cuttlefish.rule.Rule;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(MultiPlayerGameMode.class)
abstract class DigMixin {

    @WrapOperation(method = "sameDestroyTarget", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/world/item/ItemStack;isSameItemSameComponents(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;)Z"))
    private boolean cuttlefish$worn(ItemStack held, ItemStack digging, Operation<Boolean> original) {
        return original.call(held, digging) || Rule.LEGACY_MINING.on() && LegacyMining.same(held, digging);
    }
}
