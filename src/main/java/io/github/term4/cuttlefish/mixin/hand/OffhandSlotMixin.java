package io.github.term4.cuttlefish.mixin.hand;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.term4.cuttlefish.rule.Rule;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Slot.class)
abstract class OffhandSlotMixin {

    @Shadow @Final public Container container;
    @Shadow @Final private int slot;

    @ModifyReturnValue(method = {"isActive", "mayPlace"}, at = @At("RETURN"))
    private boolean cuttlefish$offhand(boolean there) {
        return there && !(Rule.OFFHAND_OFF.on() && slot == Inventory.SLOT_OFFHAND
                && container instanceof Inventory inventory && inventory.player.level().isClientSide());
    }
}
