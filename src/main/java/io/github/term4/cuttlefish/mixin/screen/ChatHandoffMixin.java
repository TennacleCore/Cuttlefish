package io.github.term4.cuttlefish.mixin.screen;

import io.github.term4.cuttlefish.screen.Screens;
import net.minecraft.client.gui.screens.Screen;
//? if >=26.1 {
import net.minecraft.client.gui.Gui;
//?} else {
/*import net.minecraft.client.Minecraft;
*///?}
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** A screen a chat command opened replaces the chat directly: closing first grabs the mouse, and Windows hides the cursor until it moves. */
//? if >=26.1 {
@Mixin(Gui.class)
//?} else {
/*@Mixin(Minecraft.class)
*///?}
abstract class ChatHandoffMixin {

    @ModifyVariable(method = "setScreen", at = @At("HEAD"), argsOnly = true)
    private @Nullable Screen cuttlefish$handoff(@Nullable Screen screen) {
        return screen == null ? Screens.takeAfterChat() : screen;
    }
}
