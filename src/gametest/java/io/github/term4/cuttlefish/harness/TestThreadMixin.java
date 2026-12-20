package io.github.term4.cuttlefish.harness;

import net.fabricmc.fabric.impl.client.gametest.threading.ThreadingImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Fabric's client goes on without the thread it just started; one that registers a frame late waits for the client, and the client for it. */
@Mixin(value = ThreadingImpl.class, remap = false)
abstract class TestThreadMixin {

    @Inject(method = "runTestThread", at = @At("TAIL"))
    private static void cuttlefish$register(Runnable test, CallbackInfo ci) {
        while (ThreadingImpl.PHASER.getRegisteredParties() < 2) Thread.onSpinWait();
    }
}
