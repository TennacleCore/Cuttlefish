package io.github.term4.cuttlefish.mixin.look;

import io.github.term4.cuttlefish.look.Potions;
import net.minecraft.client.renderer.LevelEventHandler;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(LevelEventHandler.class)
abstract class SplashColorMixin {

    @ModifyVariable(method = "levelEvent", at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private int cuttlefish$legacy(int data, int type, BlockPos pos) {
        return type == 2002 || type == 2007 ? Potions.color(data) : data;
    }
}
