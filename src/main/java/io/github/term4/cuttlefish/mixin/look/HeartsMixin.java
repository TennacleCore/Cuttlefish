package io.github.term4.cuttlefish.mixin.look;

import com.llamalad7.mixinextras.sugar.Local;
import io.github.term4.cuttlefish.Setting;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
//? if >=26.1 {
import net.minecraft.client.gui.Hud;

@Mixin(Hud.class)
//?} else {
/*import net.minecraft.client.gui.Gui;

@Mixin(Gui.class)
*///?}
abstract class HeartsMixin {

    //? if >=26.1 {
    private static final String HEALTH = "extractPlayerHealth";
    //?} else {
    /*private static final String HEALTH = "renderPlayerHealth";
    *///?}

    @ModifyVariable(method = HEALTH, at = @At("STORE"), ordinal = 0)
    private boolean cuttlefish$legacyFlash(boolean flashes, @Local Player player) {
        if (!Setting.HEARTS.value().equals("1.7")) return flashes;
        int spared = ((SpareTimeAccessor) player).cuttlefish$invulnerableTime();
        return spared >= 10 && spared / 3 % 2 == 1;
    }
}
