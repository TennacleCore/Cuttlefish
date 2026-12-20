package io.github.term4.cuttlefish.mixin.hand;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.term4.cuttlefish.rule.Rule;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntity.class)
abstract class UsedStackMixin {

    @WrapOperation(method = "updatingUsingItem", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/world/item/ItemStack;isSameItem(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;)Z"))
    private boolean cuttlefish$sameStack(ItemStack held, ItemStack used, Operation<Boolean> sameItem) {
        if ((Object) this instanceof LocalPlayer && Rule.LEGACY_ITEM_USE.on()) return held == used;
        return sameItem.call(held, used);
    }
}
