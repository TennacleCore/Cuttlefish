package io.github.term4.cuttlefish.mixin.block;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
//? if >=26.3 {
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
//?}
import com.llamalad7.mixinextras.sugar.Local;
import io.github.term4.cuttlefish.block.LegacyMining;
import io.github.term4.cuttlefish.rule.Rule;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Player.class)
abstract class ToolMixin {

    @ModifyExpressionValue(method = "getDestroySpeed", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/world/item/ItemStack;getDestroySpeed(Lnet/minecraft/world/level/block/state/BlockState;)F"))
    private float cuttlefish$speed(float speed, @Local(argsOnly = true) BlockState state) {
        return cuttlefish$digs() ? LegacyMining.speed(((Player) (Object) this).getMainHandItem(), state, speed) : speed;
    }

    @ModifyReturnValue(method = "hasCorrectToolForDrops", at = @At("RETURN"))
    private boolean cuttlefish$harvests(boolean harvests, BlockState state) {
        return cuttlefish$digs() ? LegacyMining.harvests(((Player) (Object) this).getMainHandItem(), state, harvests) : harvests;
    }

    //? if >=26.3 {
    // newer versions carry 0.3, 0.09 on; 1.8 breaks off there
    @WrapOperation(method = "getDestroySpeed", at = @At(value = "INVOKE", target = "Ljava/lang/Math;pow(DD)D"))
    private double cuttlefish$fatigue(double base, double level, Operation<Double> original) {
        if (level <= 2 || !cuttlefish$digs()) return original.call(base, level);
        return level == 3 ? 0.0027F : 8.1E-4F;
    }
    //?}

    @Unique
    private boolean cuttlefish$digs() { return Rule.LEGACY_MINING.on() && (Object) this instanceof LocalPlayer; }
}
