package io.github.term4.cuttlefish.mixin.place;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.term4.cuttlefish.rule.Rule;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;

@Mixin(BucketItem.class)
abstract class BucketMixin {

    @WrapOperation(method = {"use", "emptyContents"}, constant = @Constant(classValue = LiquidBlockContainer.class, ordinal = 0))
    private boolean cuttlefish$holds(Object block, Operation<Boolean> original, @Local(argsOnly = true) Level level) {
        return original.call(block) && !cuttlefish$dry(block, level);
    }

    @WrapOperation(method = "use", constant = @Constant(classValue = BucketPickup.class, ordinal = 0))
    private boolean cuttlefish$gives(Object block, Operation<Boolean> original, @Local(argsOnly = true) Level level) {
        return original.call(block) && !cuttlefish$dry(block, level);
    }

    @Unique
    private static boolean cuttlefish$dry(Object block, Level level) {
        return Rule.WATERLOGGING_OFF.on() && level.isClientSide() && block instanceof SimpleWaterloggedBlock;
    }
}
