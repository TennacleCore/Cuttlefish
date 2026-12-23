package io.github.term4.cuttlefish.mixin.look;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.term4.cuttlefish.look.Potions;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.item.alchemy.PotionContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// the bottle's tint; the integrated server blends here too, so singleplayer splashes follow
@Mixin(PotionContents.class)
abstract class PotionColorMixin {

    @WrapOperation(method = "getColorOptional", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/effect/MobEffect;getColor()I"))
    private static int cuttlefish$legacy(MobEffect effect, Operation<Integer> original) { return Potions.color(original.call(effect)); }
}
