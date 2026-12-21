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
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Avatar.class)
abstract class PlayerBoxMixin {

    @Shadow @Final protected static EntityDimensions STANDING_DIMENSIONS;

    // every player's: the box you aim at too
    @ModifyReturnValue(method = "getDefaultDimensions", at = @At("RETURN"))
    private EntityDimensions cuttlefish$box(EntityDimensions dimensions, Pose pose) {
        if (!((Object) this instanceof Player player) || !player.level().isClientSide()) return dimensions;
        boolean box = Rule.PLAYER_BOX.on();
        float width = box ? cuttlefish$size(Rule.PLAYER_BOX.get("width")) : STANDING_DIMENSIONS.width();
        if (pose == Pose.STANDING && box)
            return cuttlefish$sized(width, cuttlefish$size(Rule.PLAYER_BOX.get("height")), (float) Math.max(0, Rule.PLAYER_BOX.get("eye")));
        if (pose == Pose.CROUCHING && Rule.LEGACY_SNEAK_HEIGHT.on())
            return cuttlefish$sized(width, cuttlefish$size(Rule.LEGACY_SNEAK_HEIGHT.get("box")), (float) Rule.LEGACY_SNEAK_HEIGHT.get("eye"));
        return dimensions;
    }

    @Unique
    private static float cuttlefish$size(double value) { return (float) Math.max(0.01, value); }

    // name tags and riders keep their place on the box
    @Unique
    private static EntityDimensions cuttlefish$sized(float width, float height, float eye) {
        float across = width / STANDING_DIMENSIONS.width();
        return new EntityDimensions(width, height, eye,
                STANDING_DIMENSIONS.attachments().scale(across, height / STANDING_DIMENSIONS.height(), across), false);
    }
}
