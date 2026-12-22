package io.github.term4.cuttlefish.mixin.look;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.term4.cuttlefish.look.TextLook;
import net.minecraft.client.gui.font.TextRenderable;
import net.minecraft.client.gui.font.glyphs.EffectGlyph;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "net.minecraft.client.gui.Font$PreparedTextBuilder")
abstract class TextEffectMixin {

    private static final String ACCEPT = "accept(ILnet/minecraft/network/chat/Style;Lnet/minecraft/client/gui/font/glyphs/BakedGlyph;)Z";
    private static final String EFFECT = "Lnet/minecraft/client/gui/font/glyphs/EffectGlyph;createEffect(FFFFFIIF)Lnet/minecraft/client/gui/font/TextRenderable;";

    @Shadow float x;
    @Shadow float y;

    // modern starts both lines a pixel early on the first letter only; 1.8 never does for strikethrough, always for underline
    @WrapOperation(method = ACCEPT, at = @At(value = "INVOKE", target = EFFECT, ordinal = 0))
    private TextRenderable cuttlefish$strike(EffectGlyph glyph, float x0, float y0, float x1, float y1, float depth, int color, int shadow,
            float offset, Operation<TextRenderable> original) {
        if (!TextLook.legacy()) return original.call(glyph, x0, y0, x1, y1, depth, color, shadow, offset);
        return original.call(glyph, x, y + TextLook.STRIKE_TOP, x1, y + TextLook.STRIKE_BOTTOM, depth, color, shadow, offset);
    }

    @WrapOperation(method = ACCEPT, at = @At(value = "INVOKE", target = EFFECT, ordinal = 1))
    private TextRenderable cuttlefish$underline(EffectGlyph glyph, float x0, float y0, float x1, float y1, float depth, int color, int shadow,
            float offset, Operation<TextRenderable> original) {
        return original.call(glyph, TextLook.legacy() ? x - 1 : x0, y0, x1, y1, depth, color, shadow, offset);
    }
}
