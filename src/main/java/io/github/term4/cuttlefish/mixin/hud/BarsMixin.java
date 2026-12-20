package io.github.term4.cuttlefish.mixin.hud;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import io.github.term4.cuttlefish.rule.Rule;
//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
//?} else {
/*import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
*///?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** 1.8's game mode without stats: no health, hunger, armor, air, mount or experience, and the hotbar stays. */
//? if >=26.1 {
@Mixin(Hud.class)
//?} else {
/*@Mixin(Gui.class)
*///?}
abstract class BarsMixin {

    //? if >=26.1 {
    private static final String HOTBAR = "extractHotbarAndDecorations";
    private static final String ITEM_NAME = "extractSelectedItemName";
    private static final String MOUNT = "extractVehicleHealth";
    //?} else {
    /*private static final String HOTBAR = "renderHotbarAndDecorations";
    private static final String ITEM_NAME = "renderSelectedItemName";
    private static final String MOUNT = "renderVehicleHealth";
    *///?}

    @ModifyExpressionValue(method = {HOTBAR, ITEM_NAME}, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;canHurtPlayer()Z"))
    private boolean cuttlefish$stats(boolean shown) { return shown && !Rule.HUD_BARS_OFF.on(); }

    @ModifyExpressionValue(method = {HOTBAR, "nextContextualInfoState"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;hasExperience()Z"))
    private boolean cuttlefish$experience(boolean shown) { return shown && !Rule.HUD_BARS_OFF.on(); }

    @WrapMethod(method = MOUNT)
    //? if >=26.1 {
    private void cuttlefish$mount(GuiGraphicsExtractor graphics, Operation<Void> draw) {
    //?} else {
    /*private void cuttlefish$mount(GuiGraphics graphics, Operation<Void> draw) {
    *///?}
        if (!Rule.HUD_BARS_OFF.on()) draw.call(graphics);
    }
}
