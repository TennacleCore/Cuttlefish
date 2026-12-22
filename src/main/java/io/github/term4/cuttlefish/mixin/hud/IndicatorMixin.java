package io.github.term4.cuttlefish.mixin.hud;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import io.github.term4.cuttlefish.rule.Rule;
import net.minecraft.client.AttackIndicatorStatus;
//? if >=26.1 {
import net.minecraft.client.gui.Hud;
//?} else {
/*import net.minecraft.client.gui.Gui;
*///?}
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** {@link Rule#ATTACK_INDICATOR_OFF}: no option equals null, so neither place draws it. */
//? if >=26.1 {
@Mixin(Hud.class)
//?} else {
/*@Mixin(Gui.class)
*///?}
abstract class IndicatorMixin {

    //? if >=26.1 {
    private static final String CROSSHAIR = "extractCrosshair";
    private static final String HOTBAR = "extractItemHotbar";
    //?} else {
    /*private static final String CROSSHAIR = "renderCrosshair";
    private static final String HOTBAR = "renderItemHotbar";
    *///?}

    @ModifyExpressionValue(method = CROSSHAIR, at = @At(value = "FIELD", target = "Lnet/minecraft/client/AttackIndicatorStatus;CROSSHAIR:Lnet/minecraft/client/AttackIndicatorStatus;"))
    private @Nullable AttackIndicatorStatus cuttlefish$crosshair(AttackIndicatorStatus status) { return Rule.ATTACK_INDICATOR_OFF.shown() ? null : status; }

    @ModifyExpressionValue(method = HOTBAR, at = @At(value = "FIELD", target = "Lnet/minecraft/client/AttackIndicatorStatus;HOTBAR:Lnet/minecraft/client/AttackIndicatorStatus;"))
    private @Nullable AttackIndicatorStatus cuttlefish$hotbar(AttackIndicatorStatus status) { return Rule.ATTACK_INDICATOR_OFF.shown() ? null : status; }
}
