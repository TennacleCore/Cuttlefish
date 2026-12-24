package io.github.term4.cuttlefish.harness;

import io.github.term4.cuttlefish.link.HandlerSaw;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Stands in for another mod watching the native motion handler. */
@Mixin(ClientPacketListener.class)
abstract class MotionSeen {

    @Inject(method = "handleSetEntityMotion", at = @At("HEAD"))
    private void cuttlefish$seen(ClientboundSetEntityMotionPacket packet, CallbackInfo ci) {
        //? if >=26.1 {
        HandlerSaw.motion = packet.movement();
        //?} else {
        /*HandlerSaw.motion = packet.getMovement();
        *///?}
    }
}
