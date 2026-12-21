package io.github.term4.cuttlefish.mixin.look;

import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ClientLevel.class)
public interface SkyFlashAccessor {

    @Accessor("skyFlashTime")
    int cuttlefish$skyFlashTime();
}
