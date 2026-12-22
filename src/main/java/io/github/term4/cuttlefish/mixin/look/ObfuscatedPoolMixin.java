package io.github.term4.cuttlefish.mixin.look;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.term4.cuttlefish.look.TextLook;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.client.gui.font.FontSet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FontSet.class)
abstract class ObfuscatedPoolMixin {

    @Unique private final Int2ObjectMap<IntList> cuttlefish$page = new Int2ObjectOpenHashMap<>();

    @Inject(method = "resetTextures", at = @At("TAIL"))
    private void cuttlefish$reset(CallbackInfo ci) { cuttlefish$page.clear(); }

    @ModifyExpressionValue(method = "getRandomGlyph", at = @At(value = "INVOKE", target = "Lit/unimi/dsi/fastutil/ints/Int2ObjectMap;get(I)Ljava/lang/Object;"))
    private Object cuttlefish$page(Object any, @Local(argsOnly = true) int width) {
        if (!TextLook.legacy() || any == null) return any;
        return cuttlefish$page.computeIfAbsent(width, w -> {
            IntList page = new IntArrayList();
            for (int codepoint : (IntList) any) if (TextLook.PAGE.contains(codepoint)) page.add(codepoint);
            return page.isEmpty() ? (IntList) any : page;
        });
    }
}
