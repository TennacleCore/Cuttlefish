package io.github.term4.cuttlefish.mixin.look;

import com.llamalad7.mixinextras.sugar.Local;
import io.github.term4.cuttlefish.look.Chat;
import net.minecraft.client.gui.components.ChatComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Slice;

@Mixin(ChatComponent.class)
abstract class ChatMixin {

    //? if >=26.2 {
    private static final String DRAW = "extractRenderState(Lnet/minecraft/client/gui/components/ChatComponent$ChatGraphicsAccess;IILnet/minecraft/client/gui/components/ChatComponent$DisplayMode;)V";
    private static final String POSE = "lambda$extractRenderState$0";
    private static final String ROW = "lambda$extractRenderState$1";
    //?} else {
    /*private static final String DRAW = "render(Lnet/minecraft/client/gui/components/ChatComponent$ChatGraphicsAccess;IIZ)V";
    private static final String POSE = "method_75801";
    private static final String ROW = "method_75802";
    *///?}
    private static final String FILL = "Lnet/minecraft/client/gui/components/ChatComponent$ChatGraphicsAccess;fill(IIIII)V";
    private static final String SCROLLBAR_COLOR = "intValue=3355562";

    @ModifyConstant(method = DRAW, constant = @Constant(intValue = 40))
    private int cuttlefish$bottom(int bottom) { return Chat.legacy() ? Chat.BOTTOM : bottom; }

    // 1.8 moves in before it scales
    @ModifyArg(method = POSE, at = @At(value = "INVOKE", target = "Lorg/joml/Matrix3x2f;translate(FF)Lorg/joml/Matrix3x2f;"), index = 0)
    private static float cuttlefish$left(float x, @Local(argsOnly = true) float scale) { return Chat.legacy() ? Chat.LEFT / scale : x; }

    @ModifyArg(method = ROW, at = @At(value = "INVOKE", target = FILL), index = 0)
    private static int cuttlefish$rowLeft(int x) { return Chat.legacy() ? 0 : x; }

    @ModifyArg(method = ROW, at = @At(value = "INVOKE", target = FILL), index = 2)
    private static int cuttlefish$rowRight(int x) { return Chat.legacy() ? x - 4 : x; }

    @ModifyArg(method = DRAW, slice = @Slice(from = @At(value = "CONSTANT", args = SCROLLBAR_COLOR)), at = @At(value = "INVOKE", target = FILL, ordinal = 0), index = 0)
    private int cuttlefish$barLeft(int x) { return Chat.legacy() ? -3 : x; }

    @ModifyArg(method = DRAW, slice = @Slice(from = @At(value = "CONSTANT", args = SCROLLBAR_COLOR)), at = @At(value = "INVOKE", target = FILL, ordinal = 0), index = 2)
    private int cuttlefish$barRight(int x) { return Chat.legacy() ? -1 : x; }

    @ModifyArg(method = DRAW, slice = @Slice(from = @At(value = "CONSTANT", args = SCROLLBAR_COLOR)), at = @At(value = "INVOKE", target = FILL, ordinal = 1), index = 0)
    private int cuttlefish$edgeLeft(int x) { return Chat.legacy() ? -1 : x; }

    @ModifyArg(method = DRAW, slice = @Slice(from = @At(value = "CONSTANT", args = SCROLLBAR_COLOR)), at = @At(value = "INVOKE", target = FILL, ordinal = 1), index = 2)
    private int cuttlefish$edgeRight(int x) { return Chat.legacy() ? -2 : x; }
}
