package io.github.term4.cuttlefish.mixin.look;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.term4.cuttlefish.look.InventoryLook;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(RecipeBookComponent.class)
abstract class RecipeBookMixin {

    @ModifyReturnValue(method = "isVisibleAccordingToBookData", at = @At("RETURN"))
    private boolean cuttlefish$none(boolean visible) { return visible && !InventoryLook.legacy(); }
}
