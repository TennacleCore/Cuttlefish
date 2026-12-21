package io.github.term4.cuttlefish.mixin.look;

import io.github.term4.cuttlefish.look.ItemDip;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import io.github.term4.cuttlefish.Setting;
//? if >=26.3 {
import net.minecraft.client.player.FirstPersonHandsAndItems;

@Mixin(FirstPersonHandsAndItems.class)
//?} else {
/*import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemInHandRenderer;
import org.spongepowered.asm.mixin.Final;

@Mixin(ItemInHandRenderer.class)
*///?}
abstract class ItemDipMixin {

    @Shadow private ItemStack mainHandItem;
    @Shadow private ItemStack offHandItem;
    @Shadow private float mainHandHeight;
    @Shadow private float oMainHandHeight;
    @Shadow private float offHandHeight;
    @Shadow private float oOffHandHeight;

    //? if >=26.3 {
    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void cuttlefish$legacy(LocalPlayer player, CallbackInfo ci) {
        if (ItemDip.legacy()) {
            cuttlefish$tick(player);
            ci.cancel();
        }
    }
    //?} else {
    /*@Shadow @Final private Minecraft minecraft;

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void cuttlefish$legacy(CallbackInfo ci) {
        if (ItemDip.legacy()) {
            cuttlefish$tick(minecraft.player);
            ci.cancel();
        }
    }
    *///?}

    @ModifyExpressionValue(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getItemSwapScale(F)F"))
    private float cuttlefish$cooldown(float scale) { return Setting.COOLDOWN_DIP.on() ? scale : 1.0F; }

    @Unique
    private void cuttlefish$tick(LocalPlayer player) {
        oMainHandHeight = mainHandHeight;
        oOffHandHeight = offHandHeight;
        ItemStack main = player.getMainHandItem();
        boolean dips = ItemDip.dips(mainHandItem, main);
        mainHandHeight = ItemDip.height(mainHandHeight, dips);
        if (!dips || mainHandHeight < 0.1F) mainHandItem = main;
        ItemStack off = player.getOffhandItem();
        boolean offDips = !ItemStack.isSameItemSameComponents(offHandItem, off);
        offHandHeight = ItemDip.height(offHandHeight, offDips);
        if (!offDips || offHandHeight < 0.1F) offHandItem = off;
    }
}
