package io.github.term4.cuttlefish.mixin.place;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import io.github.term4.cuttlefish.place.LegacyPlacement;
import io.github.term4.cuttlefish.rule.Rule;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A click on a block that comes to nothing goes on to use the item, and a block that does not fit is never sent. */
@Mixin(MultiPlayerGameMode.class)
abstract class ClickMixin {

    private boolean cuttlefish$refused;

    @Inject(method = "useItemOn", at = @At("HEAD"), cancellable = true)
    private void cuttlefish$gone(LocalPlayer player, InteractionHand hand, BlockHitResult hit, CallbackInfoReturnable<InteractionResult> cir) {
        if (Rule.LEGACY_PLACEMENT.on() && player.level().getBlockState(hit.getBlockPos()).isAir()) cir.setReturnValue(InteractionResult.PASS);
    }

    @Inject(method = "performUseItemOn", at = @At(value = "NEW", target = "net/minecraft/world/item/context/UseOnContext"), cancellable = true)
    private void cuttlefish$refuse(LocalPlayer player, InteractionHand hand, BlockHitResult hit, CallbackInfoReturnable<InteractionResult> cir) {
        if (!Rule.LEGACY_PLACEMENT.on() || !LegacyPlacement.refuses(new UseOnContext(player, hand, hit))) return;
        cuttlefish$refused = true;
        cir.setReturnValue(InteractionResult.PASS);
    }

    @WrapWithCondition(method = "startPrediction", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/multiplayer/ClientPacketListener;send(Lnet/minecraft/network/protocol/Packet;)V"))
    private boolean cuttlefish$sends(ClientPacketListener connection, Packet<?> packet) {
        boolean refused = cuttlefish$refused;
        cuttlefish$refused = false;
        return !refused;
    }

    @ModifyReturnValue(method = "useItemOn", at = @At("RETURN"))
    private InteractionResult cuttlefish$goOn(InteractionResult result) {
        return result == InteractionResult.FAIL && Rule.LEGACY_PLACEMENT.on() ? InteractionResult.PASS : result;
    }
}
