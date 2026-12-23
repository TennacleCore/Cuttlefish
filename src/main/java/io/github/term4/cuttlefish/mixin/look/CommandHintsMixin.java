package io.github.term4.cuttlefish.mixin.look;

import io.github.term4.cuttlefish.Setting;
import net.minecraft.client.gui.components.CommandSuggestions;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.util.FormattedCharSequence;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CommandSuggestions.class)
abstract class CommandHintsMixin {

    //? if >=26.1 {
    private static final String DRAW = "extractRenderState";
    //?} else {
    /*private static final String DRAW = "render";
    *///?}

    @Shadow @Final Screen screen;
    @Shadow @Final EditBox input;
    @Shadow CommandSuggestions.@Nullable SuggestionsList suggestions;

    @Shadow public abstract void showSuggestions(boolean immediateNarration);

    @Shadow public abstract void hide();

    private static boolean cuttlefish$bare() { return Setting.COMMAND_HINTS.value().equals("1.8"); }

    @Inject(method = DRAW, at = @At("HEAD"), cancellable = true)
    private void cuttlefish$draw(CallbackInfo ci) {
        if (cuttlefish$bare()) ci.cancel();
    }

    @Inject(method = "formatChat", at = @At("HEAD"), cancellable = true)
    private void cuttlefish$plain(String text, int offset, CallbackInfoReturnable<@Nullable FormattedCharSequence> cir) {
        if (cuttlefish$bare()) cir.setReturnValue(null);
    }

    // the unseen list still does the completing: Tab makes one and fills in its first match; the arrows and Escape are chat's again
    @Inject(method = "keyPressed", at = @At("HEAD"))
    private void cuttlefish$key(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
        if (!cuttlefish$bare()) return;
        if (event.isUp() || event.isDown() || event.isEscape()) hide();
        else if (event.isCycleFocus() && suggestions == null && screen.getFocused() == input) showSuggestions(false);
    }

    @Inject(method = {"mouseClicked", "mouseScrolled"}, at = @At("HEAD"), cancellable = true)
    private void cuttlefish$mouse(CallbackInfoReturnable<Boolean> cir) {
        if (cuttlefish$bare()) cir.setReturnValue(false);
    }
}
