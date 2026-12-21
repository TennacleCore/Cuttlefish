package io.github.term4.cuttlefish.harness;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Minecraft.class)
public interface MissTimeAccessor {

    @Accessor("missTime")
    int cuttlefish$missTime();
}
