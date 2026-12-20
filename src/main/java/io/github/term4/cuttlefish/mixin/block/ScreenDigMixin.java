package io.github.term4.cuttlefish.mixin.block;

//? if >=26.3 {
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.term4.cuttlefish.rule.Rule;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import org.spongepowered.asm.mixin.injection.At;
//?}
//? if >=26.4 {
import net.minecraft.client.gui.Gui;
//?} else {
/*import net.minecraft.client.Minecraft;
*///?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/** A dig waits behind an open screen; since 26.3 the screen stops it. */
//? if >=26.4 {
@Mixin(Gui.class)
//?} else {
/*@Mixin(Minecraft.class)
*///?}
abstract class ScreenDigMixin {

    //? if >=26.4 {
    @Unique private static final String OPENS = "setScreen";
    //?} else {
    /*@Unique private static final String OPENS = "pauseGame";
    *///?}

    //? if >=26.3 {
    @WrapOperation(method = OPENS, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;stopDestroyBlock()V"))
    private void cuttlefish$digOn(MultiPlayerGameMode game, Operation<Void> original) {
        if (!Rule.LEGACY_MINING.on()) original.call(game);
    }
    //?}
}
