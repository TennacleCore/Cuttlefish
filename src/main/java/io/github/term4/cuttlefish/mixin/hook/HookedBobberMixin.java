package io.github.term4.cuttlefish.mixin.hook;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.term4.cuttlefish.rule.Rule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.FishingHookRenderer;
import net.minecraft.world.entity.projectile.FishingHook;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FishingHookRenderer.class)
abstract class HookedBobberMixin {

    //? if >=26.3 {
    private static final String SHOWN = "shouldRender(Lnet/minecraft/world/entity/projectile/FishingHook;Lnet/minecraft/client/renderer/culling/Frustum;DDDF)Z";
    //?} else {
    /*private static final String SHOWN = "shouldRender(Lnet/minecraft/world/entity/projectile/FishingHook;Lnet/minecraft/client/renderer/culling/Frustum;DDD)Z";
    *///?}

    @ModifyReturnValue(method = SHOWN, at = @At("RETURN"))
    private boolean cuttlefish$hooked(boolean shown, FishingHook hook) {
        if (!shown || !Rule.HIDE_ROD_BOBBER.shown()) return shown;
        Minecraft client = Minecraft.getInstance();
        return hook.getHookedIn() == null || hook.getHookedIn() != client.getCameraEntity() || !client.options.getCameraType().isFirstPerson();
    }
}
