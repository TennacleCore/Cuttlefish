package io.github.term4.cuttlefish.mixin.look;

import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Slot.class)
public interface SlotSpotAccessor {

    @Mutable
    @Accessor("x")
    void cuttlefish$setX(int x);

    @Mutable
    @Accessor("y")
    void cuttlefish$setY(int y);
}
