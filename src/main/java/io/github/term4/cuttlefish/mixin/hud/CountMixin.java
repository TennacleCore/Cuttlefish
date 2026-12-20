package io.github.term4.cuttlefish.mixin.hud;

import com.llamalad7.mixinextras.sugar.Local;
import io.github.term4.cuttlefish.rule.Rule;
import net.minecraft.ChatFormatting;
//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?} else {
/*import net.minecraft.client.gui.GuiGraphics;
*///?}
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

//? if >=26.1 {
@Mixin(GuiGraphicsExtractor.class)
//?} else {
/*@Mixin(GuiGraphics.class)
*///?}
abstract class CountMixin {

    //? if >=26.1 {
    @Unique
    private static final String COUNT = "itemCount";
    //?} else {
    /*@Unique
    private static final String COUNT = "renderItemCount";
    *///?}

    /** What the ViaBridge proxy plugin reads for a 1.8 client. */
    @Unique
    private static final String TAG = "viabridge:legacy_count";

    @ModifyVariable(method = COUNT, at = @At("HEAD"), argsOnly = true)
    private @Nullable String cuttlefish$legacy(@Nullable String count, @Local(argsOnly = true) ItemStack stack) {
        if (count != null || !Rule.ZERO_COUNTS.on()) return count;
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) return null;
        return data.copyTag().getInt(TAG).map(n -> n < 1 ? ChatFormatting.RED.toString() + n : n == 1 ? null : n.toString()).orElse(null);
    }
}
