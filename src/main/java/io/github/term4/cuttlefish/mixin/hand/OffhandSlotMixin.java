package io.github.term4.cuttlefish.mixin.hand;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.term4.cuttlefish.rule.Rule;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Slot.class)
abstract class OffhandSlotMixin {

    @Shadow @Final public Container container;
    @Shadow @Final private int slot;

    @Shadow public abstract ItemStack getItem();

    // something already there can still be taken out
    @ModifyReturnValue(method = "isActive", at = @At("RETURN"))
    private boolean cuttlefish$shown(boolean shown) { return shown && !(cuttlefish$off() && getItem().isEmpty()); }

    @ModifyReturnValue(method = "mayPlace", at = @At("RETURN"))
    private boolean cuttlefish$place(boolean may) { return may && !cuttlefish$off(); }

    private boolean cuttlefish$off() {
        return Rule.OFFHAND_OFF.on() && slot == Inventory.SLOT_OFFHAND && container instanceof Inventory inventory && inventory.player.level().isClientSide();
    }
}
