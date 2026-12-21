package io.github.term4.cuttlefish.mixin.look;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import io.github.term4.cuttlefish.look.ItemLooks;
import net.minecraft.world.item.Rarity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
//? if >=26.2 {
import net.minecraft.client.gui.Hud;

@Mixin(Hud.class)
//?} else {
/*import net.minecraft.client.gui.Gui;

@Mixin(Gui.class)
*///?}
abstract class SelectedNameMixin {

    // 1.8 colored only tooltips by rarity
    //? if >=26.2 {
    @ModifyExpressionValue(method = "extractSelectedItemName", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;getRarity()Lnet/minecraft/world/item/Rarity;"))
    //?} else {
    /*@ModifyExpressionValue(method = "renderSelectedItemName", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;getRarity()Lnet/minecraft/world/item/Rarity;"))
    *///?}
    private Rarity cuttlefish$plain(Rarity rarity) { return ItemLooks.legacyRarity() ? Rarity.COMMON : rarity; }
}
