package io.github.term4.cuttlefish.mixin.other;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.term4.cuttlefish.look.LocalBreak;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** The server's break of a projectile already broken here is not drawn again. */
@Mixin(ClientPacketListener.class)
abstract class ImpactEchoMixin {

    @WrapOperation(method = "handleEntityEvent", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;handleEntityEvent(B)V"))
    private void cuttlefish$once(Entity entity, byte event, Operation<Void> original) {
        if (event == EntityEvent.DEATH && entity instanceof LocalBreak broken && broken.cuttlefish$brokenHere()) return;
        original.call(entity, event);
    }
}
