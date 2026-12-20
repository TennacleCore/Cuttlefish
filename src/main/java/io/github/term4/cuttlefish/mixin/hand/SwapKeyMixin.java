package io.github.term4.cuttlefish.mixin.hand;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.term4.cuttlefish.rule.Rule;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** The swap key does nothing, in the world or in a screen. */
@Mixin(KeyMapping.class)
abstract class SwapKeyMixin {

    @ModifyReturnValue(method = {"consumeClick", "matches", "matchesMouse"}, at = @At("RETURN"))
    private boolean cuttlefish$swap(boolean pressed) {
        return pressed && !(Rule.OFFHAND_OFF.on() && (Object) this == Minecraft.getInstance().options.keySwapOffhand);
    }
}
