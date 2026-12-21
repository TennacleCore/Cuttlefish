package io.github.term4.cuttlefish.check;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.minecraft.sounds.SoundSource;

/** Test clients play nothing. */
public final class Quiet implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ClientLifecycleEvents.CLIENT_STARTED.register(client -> client.options.getSoundSourceOptionInstance(SoundSource.MASTER).set(0.0));
    }
}
