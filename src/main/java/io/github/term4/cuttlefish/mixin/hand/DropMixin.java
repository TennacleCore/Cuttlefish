package io.github.term4.cuttlefish.mixin.hand;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.term4.cuttlefish.rule.Rule;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
//? if >=26.3 {
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.component.SwingAnimation;

@Mixin(MultiPlayerGameMode.class)
//?} else {
/*import net.minecraft.client.player.LocalPlayer;

@Mixin(LocalPlayer.class)
*///?}
abstract class DropMixin {

    //? if >=26.3 {
    private static final String DROP = "dropItem";

    @WrapWithCondition(method = DROP, at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/player/LocalPlayer;swing(Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/item/component/SwingAnimation;Z)Z"))
    private boolean cuttlefish$swings(LocalPlayer self, InteractionHand hand, SwingAnimation animation, boolean toSelf) { return !Rule.DROP_SWING_OFF.on(); }
    //?} else {
    /*private static final String DROP = "drop";
    *///?}

    @WrapOperation(method = DROP, at = @At(value = "INVOKE", target =
            "Lnet/minecraft/world/entity/player/Inventory;removeFromSelected(Z)Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack cuttlefish$keeps(Inventory inventory, boolean all, Operation<ItemStack> remove) {
        return Rule.LEGACY_DROP.on() ? inventory.getSelectedItem() : remove.call(inventory, all);
    }
}
