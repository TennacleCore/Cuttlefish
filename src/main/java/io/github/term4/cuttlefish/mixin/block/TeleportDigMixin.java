package io.github.term4.cuttlefish.mixin.block;

//? if >=26.3 {
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.term4.cuttlefish.rule.Rule;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import org.spongepowered.asm.mixin.injection.At;
//?}
import net.minecraft.client.multiplayer.ClientPacketListener;
import org.spongepowered.asm.mixin.Mixin;

/** A teleport does not stop a dig; since 26.3 it does. */
@Mixin(ClientPacketListener.class)
abstract class TeleportDigMixin {

    //? if >=26.3 {
    @WrapOperation(method = "handleMovePlayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;stopDestroyBlock()V"))
    private void cuttlefish$digOn(MultiPlayerGameMode game, Operation<Void> original) {
        if (!Rule.LEGACY_MINING.on()) original.call(game);
    }
    //?}
}
