package io.github.term4.cuttlefish.mixin.combat;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import io.github.term4.cuttlefish.rule.Rule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
//? if >=26.3 {
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundPunchPacket;
import net.minecraft.world.item.component.SwingAnimation;
//?}

@Mixin(Minecraft.class)
abstract class AttackOrderMixin {

    @Shadow public LocalPlayer player;

    private static final String HIT = "Lnet/minecraft/world/phys/HitResult;getType()Lnet/minecraft/world/phys/HitResult$Type;";

    //? if >=26.3 {
    @Inject(method = "startAttack", at = @At(value = "INVOKE", target = HIT))
    private void cuttlefish$swingFirst(CallbackInfoReturnable<Boolean> cir, @Local SwingAnimation animation) {
        if (!Rule.LEGACY_ATTACK.on()) return;
        player.swing(InteractionHand.MAIN_HAND, animation, false);
        player.connection.send(ServerboundPunchPacket.INSTANCE);
    }

    @WrapWithCondition(method = "startAttack", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/player/LocalPlayer;swing(Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/item/component/SwingAnimation;Z)Z"))
    private boolean cuttlefish$swungAlready(LocalPlayer self, InteractionHand hand, SwingAnimation animation, boolean toSelf) {
        return !Rule.LEGACY_ATTACK.on();
    }

    @WrapWithCondition(method = "startAttack", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/multiplayer/ClientPacketListener;send(Lnet/minecraft/network/protocol/Packet;)V"))
    private boolean cuttlefish$punchedAlready(ClientPacketListener connection, Packet<?> packet) {
        return !Rule.LEGACY_ATTACK.on();
    }
    //?} else {
    /*@Inject(method = "startAttack", at = @At(value = "INVOKE", target = HIT))
    private void cuttlefish$swingFirst(CallbackInfoReturnable<Boolean> cir) {
        if (Rule.LEGACY_ATTACK.on()) player.swing(InteractionHand.MAIN_HAND);
    }

    // ordinal 0 is the piercing attack's
    @WrapWithCondition(method = "startAttack", at = @At(value = "INVOKE", ordinal = 1, target =
            "Lnet/minecraft/client/player/LocalPlayer;swing(Lnet/minecraft/world/InteractionHand;)V"))
    private boolean cuttlefish$swungAlready(LocalPlayer self, InteractionHand hand) {
        return !Rule.LEGACY_ATTACK.on();
    }
    *///?}
}
