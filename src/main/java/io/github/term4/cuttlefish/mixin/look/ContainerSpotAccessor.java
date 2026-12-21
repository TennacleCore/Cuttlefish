package io.github.term4.cuttlefish.mixin.look;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(AbstractContainerScreen.class)
public interface ContainerSpotAccessor {

    @Accessor("leftPos")
    int cuttlefish$left();

    @Accessor("topPos")
    int cuttlefish$top();
}
