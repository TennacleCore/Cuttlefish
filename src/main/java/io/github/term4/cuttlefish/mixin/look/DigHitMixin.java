package io.github.term4.cuttlefish.mixin.look;

import io.github.term4.cuttlefish.look.DigUse;
import io.github.term4.cuttlefish.rule.Rule;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** {@link DigUse}: a use started while mining ends the mining, and digging while using only swings and throws chips. Nothing is sent. */
@Mixin(Minecraft.class)
abstract class DigHitMixin {

    @Shadow protected int missTime;

    @Inject(method = "startUseItem", at = @At("RETURN"))
    private void cuttlefish$useEndsDig(CallbackInfo ci) {
        Minecraft client = (Minecraft) (Object) this;
        if (DigUse.on() && !Rule.MINING_ITEM_USE.on() && client.player != null && client.player.isUsingItem()
                && client.gameMode != null && client.gameMode.isDestroying()) client.gameMode.stopDestroyBlock();
    }

    @Inject(method = "continueAttack", at = @At("HEAD"))
    private void cuttlefish$digHit(boolean attack, CallbackInfo ci) {
        if (!attack || missTime > 0 || !DigUse.hitting()) return;
        Minecraft client = (Minecraft) (Object) this;
        BlockHitResult hit = (BlockHitResult) client.hitResult;
        //? if >=26.3 {
        client.level.addBreakingBlockEffects(hit.getBlockPos(), hit.getDirection(), false);
        client.player.swing(InteractionHand.MAIN_HAND, client.player.getMainHandItem().getAttackAnimation(), false);
        //?} else {
        /*client.level.addBreakingBlockEffect(hit.getBlockPos(), hit.getDirection());
        client.player.swing(InteractionHand.MAIN_HAND, false);
        *///?}
    }
}
