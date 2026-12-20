package io.github.term4.cuttlefish.mixin.hand;

import io.github.term4.cuttlefish.rule.Rule;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.Equippable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Equippable.class)
abstract class ArmorSwapMixin {

    @Shadow @Final private EquipmentSlot slot;

    @Inject(method = "swapWithEquipmentSlot", at = @At("HEAD"), cancellable = true)
    private void cuttlefish$fillsOnly(ItemStack held, Player player, CallbackInfoReturnable<InteractionResult> cir) {
        if (Rule.ARMOR_SWAP_OFF.on() && player.level().isClientSide() && !player.getItemBySlot(slot).isEmpty()) cir.setReturnValue(InteractionResult.PASS);
    }
}
