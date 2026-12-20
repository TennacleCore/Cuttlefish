package io.github.term4.cuttlefish.mixin.hand;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.term4.cuttlefish.rule.Rule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
//? if >=26.3
import net.minecraft.world.item.component.SwingAnimation;

@Mixin(Minecraft.class)
abstract class UseItemMixin {

    private static final InteractionHand[] MAIN_HAND = {InteractionHand.MAIN_HAND};

    @ModifyExpressionValue(method = "startUseItem", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/world/InteractionHand;values()[Lnet/minecraft/world/InteractionHand;"))
    private InteractionHand[] cuttlefish$oneHand(InteractionHand[] hands) { return Rule.OFFHAND_OFF.on() ? MAIN_HAND : hands; }

    // ordinals 0 and 1 are for an entity and a block
    //? if >=26.3 {
    @WrapWithCondition(method = "startUseItem", at = @At(value = "INVOKE", ordinal = 2, target =
            "Lnet/minecraft/client/player/LocalPlayer;swing(Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/item/component/SwingAnimation;Z)Z"))
    private boolean cuttlefish$swings(LocalPlayer self, InteractionHand hand, SwingAnimation animation, boolean toSelf, @Local ItemStack held) {
        return cuttlefish$swings(held);
    }
    //?} else {
    /*@WrapWithCondition(method = "startUseItem", at = @At(value = "INVOKE", ordinal = 2, target =
            "Lnet/minecraft/client/player/LocalPlayer;swing(Lnet/minecraft/world/InteractionHand;)V"))
    private boolean cuttlefish$swings(LocalPlayer self, InteractionHand hand, @Local ItemStack held) {
        return cuttlefish$swings(held);
    }
    *///?}

    private static boolean cuttlefish$swings(ItemStack held) { return !Rule.THROW_SWING_OFF.on() || held.is(Items.FISHING_ROD); }
}
