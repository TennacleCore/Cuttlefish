package io.github.term4.cuttlefish.mixin.look;

import io.github.term4.cuttlefish.Setting;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if >=26.3 {
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuSampler;
//?} else {
/*import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuSampler;
*///?}

/** 1.8's block sampling: nearest both ways. Mip levels still blend, as 1.8's NEAREST_MIPMAP_LINEAR. */
@Mixin(LevelRenderer.class)
abstract class TexelsMixin {

    //? if >=26.2 {
    private static final String PASS = "lambda$addMainPass$0";
    //?} else {
    /*private static final String PASS = "method_62214";
    *///?}
    //? if >=26.3 {
    private static final String CREATE = "Lcom/mojang/renderpearl/api/device/GpuDevice;createSampler";
    //?} else {
    /*private static final String CREATE = "Lcom/mojang/blaze3d/systems/GpuDevice;createSampler";
    *///?}

    @Shadow private GpuSampler chunkLayerSampler;

    @Unique private static boolean cuttlefish$hard;
    @Unique private static boolean cuttlefish$flat;

    // the sampler is kept until the options change
    @Inject(method = PASS, at = @At("HEAD"))
    private void cuttlefish$rebuild(CallbackInfo ci) {
        boolean hard = Setting.BLOCK_TEXTURES.value().equals("1.8"), flat = !Setting.ANISOTROPY.on();
        if (hard == cuttlefish$hard && flat == cuttlefish$flat) return;
        cuttlefish$hard = hard;
        cuttlefish$flat = flat;
        if (chunkLayerSampler == null) return;
        chunkLayerSampler.close();
        chunkLayerSampler = null;
    }

    @ModifyArg(method = PASS, at = @At(value = "INVOKE", target = CREATE), index = 2)
    private FilterMode cuttlefish$min(FilterMode mode) { return cuttlefish$hard ? FilterMode.NEAREST : mode; }

    @ModifyArg(method = PASS, at = @At(value = "INVOKE", target = CREATE), index = 3)
    private FilterMode cuttlefish$mag(FilterMode mode) { return cuttlefish$hard ? FilterMode.NEAREST : mode; }

    @ModifyArg(method = PASS, at = @At(value = "INVOKE", target = CREATE), index = 4)
    private int cuttlefish$anisotropy(int most) { return cuttlefish$flat ? 1 : most; }
}
