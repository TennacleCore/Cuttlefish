package io.github.term4.cuttlefish.mixin.look;

import io.github.term4.cuttlefish.look.LegacyDebug;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if >=26.4 {
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.debug.DebugColumn;
import net.minecraft.client.gui.components.debug.DebugGroupContents;
//?} else if >=26.2 {
/*import net.minecraft.client.gui.GuiGraphicsExtractor;
import java.util.List;
*///?} else {
/*import net.minecraft.client.gui.GuiGraphics;
import java.util.List;
*///?}

@Mixin(DebugScreenOverlay.class)
abstract class LegacyDebugMixin {

    @Shadow
    private @Nullable ServerLevel getServerLevel() { throw new AssertionError(); }

    @Shadow
    private @Nullable LevelChunk getServerChunk() { throw new AssertionError(); }

    //? if >=26.4 {
    @WrapOperation(method = "extractRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/debug/DebugColumn;add(Lnet/minecraft/client/gui/components/debug/DebugGroupContents;Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/gui/Font;I)V"))
    private void cuttlefish$columns(DebugColumn column, DebugGroupContents contents, GuiGraphicsExtractor graphics, Font font, int width, Operation<Void> original) {
        if (!LegacyDebug.on()) original.call(column, contents, graphics, font, width);
    }

    // before the charts' stratum, still under the debug scale
    @Inject(method = "extractRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;nextStratum()V", ordinal = 1))
    private void cuttlefish$legacy(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        if (!LegacyDebug.on()) return;
        LegacyDebug.draw(graphics, true, getServerLevel(), getServerChunk());
        LegacyDebug.draw(graphics, false, getServerLevel(), getServerChunk());
    }
    //?} else if >=26.3 {
    /*@Inject(method = "extractLines", at = @At("HEAD"), cancellable = true)
    private void cuttlefish$legacy(GuiGraphicsExtractor graphics, List<String> lines, boolean left, int width, CallbackInfo ci) {
        if (!LegacyDebug.on()) return;
        LegacyDebug.draw(graphics, left, getServerLevel(), getServerChunk());
        ci.cancel();
    }
    *///?} else if >=26.2 {
    /*@Inject(method = "extractLines", at = @At("HEAD"), cancellable = true)
    private void cuttlefish$legacy(GuiGraphicsExtractor graphics, List<String> lines, boolean left, CallbackInfo ci) {
        if (!LegacyDebug.on()) return;
        LegacyDebug.draw(graphics, left, getServerLevel(), getServerChunk());
        ci.cancel();
    }
    *///?} else {
    /*@Inject(method = "renderLines", at = @At("HEAD"), cancellable = true)
    private void cuttlefish$legacy(GuiGraphics graphics, List<String> lines, boolean left, CallbackInfo ci) {
        if (!LegacyDebug.on()) return;
        LegacyDebug.draw(graphics, left, getServerLevel(), getServerChunk());
        ci.cancel();
    }
    *///?}
}
