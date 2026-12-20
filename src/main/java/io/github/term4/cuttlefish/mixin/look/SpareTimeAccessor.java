package io.github.term4.cuttlefish.mixin.look;

import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Entity.class)
public interface SpareTimeAccessor {

    @Accessor("invulnerableTime")
    int cuttlefish$invulnerableTime();
}
