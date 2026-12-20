package io.github.term4.cuttlefish.mixin.eye;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.term4.cuttlefish.rule.Rule;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Avatar.class)
abstract class SneakHeightMixin {

    @Shadow @Final protected static EntityDimensions STANDING_DIMENSIONS;

    // every player's: 1.8 keeps the box you aim at tall too
    @ModifyReturnValue(method = "getDefaultDimensions", at = @At("RETURN"))
    private EntityDimensions cuttlefish$sneaking(EntityDimensions dimensions, Pose pose) {
        if (pose != Pose.CROUCHING || !Rule.LEGACY_SNEAK_HEIGHT.on()) return dimensions;
        if (!((Object) this instanceof Player player) || !player.level().isClientSide()) return dimensions;
        return new EntityDimensions(STANDING_DIMENSIONS.width(), (float) Rule.LEGACY_SNEAK_HEIGHT.get("box"),
                (float) Rule.LEGACY_SNEAK_HEIGHT.get("eye"), STANDING_DIMENSIONS.attachments(), false);
    }
}
