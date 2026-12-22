package io.github.term4.cuttlefish.mixin.look;

import io.github.term4.cuttlefish.look.TextLook;
import net.minecraft.client.gui.Font;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(Font.class)
abstract class ObfuscatedMixin {

    // modern leaves spaces alone; 1.8 scrambles them too
    @ModifyConstant(method = "getGlyph", constant = @Constant(intValue = 32))
    private int cuttlefish$space(int space) { return TextLook.legacy() ? -1 : space; }
}
