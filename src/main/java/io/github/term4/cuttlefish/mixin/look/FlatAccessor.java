package io.github.term4.cuttlefish.mixin.look;

import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ClientLevel.ClientLevelData.class)
public interface FlatAccessor {

    @Accessor("isFlat")
    boolean cuttlefish$flat();
}
