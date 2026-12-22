package io.github.term4.cuttlefish.mixin.look;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.term4.cuttlefish.look.InventoryLook;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.InventoryMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if >=26.2 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?} else {
/*import net.minecraft.client.gui.GuiGraphics;
*///?}

@Mixin(InventoryScreen.class)
abstract class InventoryScreenMixin extends AbstractRecipeBookScreen<InventoryMenu> {

    @Unique private static final Identifier TEXTURE = Identifier.withDefaultNamespace("textures/gui/container/inventory.png");

    private InventoryScreenMixin(InventoryMenu menu, RecipeBookComponent<?> book, Inventory inventory, Component title) { super(menu, book, inventory, title); }

    //? if >=26.4 {
    @Inject(method = "extractBackground", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit", ordinal = 0, shift = At.Shift.AFTER))
    private void cuttlefish$crafting(GuiGraphicsExtractor graphics, CallbackInfo ci) {
    //?} else if >=26.2 {
    /*@Inject(method = "extractBackground", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit", ordinal = 0, shift = At.Shift.AFTER))
    private void cuttlefish$crafting(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partial, CallbackInfo ci) {
    *///?} else {
    /*@Inject(method = "renderBg", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;blit", ordinal = 0, shift = At.Shift.AFTER))
    private void cuttlefish$crafting(GuiGraphics graphics, float partial, int mouseX, int mouseY, CallbackInfo ci) {
    *///?}
        if (InventoryLook.legacy()) InventoryLook.craftingArt(graphics, TEXTURE, leftPos, topPos);
        if (!menu.getSlot(InventoryMenu.SHIELD_SLOT).isActive()) InventoryLook.coverOffhand(graphics, TEXTURE, leftPos, topPos);
    }

    // 1.8 moved over as effects came and went
    @Inject(method = "containerTick", at = @At("TAIL"))
    private void cuttlefish$follow(CallbackInfo ci) {
        if (!InventoryLook.legacy() || leftPos == (width - imageWidth) / 2 + InventoryLook.shift()) return;
        //? if >=26.4 {
        updateScreenPositions();
        //?} else {
        /*leftPos = (width - imageWidth) / 2 + InventoryLook.shift();
        *///?}
    }

    @ModifyReturnValue(method = "showsActiveEffects", at = @At("RETURN"))
    private boolean cuttlefish$shows(boolean shows) { return InventoryLook.legacy() ? InventoryLook.shift() > 0 : shows; }
}
