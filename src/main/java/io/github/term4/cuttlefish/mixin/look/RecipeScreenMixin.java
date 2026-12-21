package io.github.term4.cuttlefish.mixin.look;

import io.github.term4.cuttlefish.look.InventoryLook;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.RecipeBookMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractRecipeBookScreen.class)
abstract class RecipeScreenMixin<T extends RecipeBookMenu> extends AbstractContainerScreen<T> {

    private RecipeScreenMixin(T menu, Inventory inventory, Component title) { super(menu, inventory, title); }

    @Inject(method = "init", at = @At("HEAD"))
    private void cuttlefish$layout(CallbackInfo ci) {
        if (!((Object) this instanceof InventoryScreen)) return;
        InventoryLook.place((InventoryMenu) menu);
        boolean legacy = InventoryLook.legacy();
        titleLabelX = legacy ? InventoryLook.TITLE_X : 97;
        titleLabelY = legacy ? InventoryLook.TITLE_Y : 6;
    }

    //? if <26.4 {
    /*@Inject(method = "init", at = @At("TAIL"))
    private void cuttlefish$shift(CallbackInfo ci) {
        if ((Object) this instanceof InventoryScreen && InventoryLook.legacy()) leftPos = (width - imageWidth) / 2 + InventoryLook.shift();
    }
    *///?}

    @ModifyArg(method = "initButton", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/AbstractRecipeBookScreen;addRenderableWidget(Lnet/minecraft/client/gui/components/events/GuiEventListener;)Lnet/minecraft/client/gui/components/events/GuiEventListener;"))
    private GuiEventListener cuttlefish$noBook(GuiEventListener button) {
        //? if >=26.4 {
        if (InventoryLook.legacy() && button instanceof AbstractWidget widget) widget.setVisible(false);
        //?} else {
        /*if (InventoryLook.legacy() && button instanceof AbstractWidget widget) widget.visible = false;
        *///?}
        return button;
    }
}
