package io.github.term4.cuttlefish.mixin.look;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.term4.cuttlefish.Setting;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(MultiPlayerGameMode.class)
abstract class CracksMixin {

    @Shadow private float destroyProgress;

    // 1.8 shows the first crack at a tenth, modern at once
    @ModifyReturnValue(method = "getDestroyStage", at = @At("RETURN"))
    private int cuttlefish$legacy(int stage) {
        return Setting.CRACKS.value().equals("modern") ? stage : (int) (destroyProgress * 10) - 1;
    }
}
