package io.github.term4.cuttlefish.mixin.eye;

import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Entity.class)
interface EyeHeightAccessor {

    @Accessor("eyeHeight")
    void cuttlefish$eyeHeight(float height);
}
