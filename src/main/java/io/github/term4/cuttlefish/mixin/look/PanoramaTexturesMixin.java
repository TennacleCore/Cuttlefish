package io.github.term4.cuttlefish.mixin.look;

import io.github.term4.cuttlefish.look.Title;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.renderer.texture.TextureManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
abstract class PanoramaTexturesMixin {

    @Inject(method = "registerTextures", at = @At("TAIL"))
    private static void cuttlefish$old(TextureManager textures, CallbackInfo ci) { Title.registerTextures(textures); }
}
