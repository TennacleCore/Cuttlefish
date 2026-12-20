package io.github.term4.cuttlefish.mixin.look;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import io.github.term4.cuttlefish.Setting;
import io.github.term4.cuttlefish.look.DigUse;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemUseAnimation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if >=26.3 {
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import org.objectweb.asm.Opcodes;

@Mixin(FirstPersonHandsAndItemsRenderer.class)
//?} else {
/*import net.minecraft.client.renderer.ItemInHandRenderer;

@Mixin(ItemInHandRenderer.class)
*///?}
abstract class UseLookMixin {

    //? if >=26.2 {
    @Unique private static final String ARM = "submitArmWithItem";
    //?} else {
    /*@Unique private static final String ARM = "renderArmWithItem";
    *///?}

    @Unique private float cuttlefish$swing = Float.NaN;

    @Shadow private void applyItemArmAttackTransform(PoseStack pose, HumanoidArm arm, float attack) {}

    @Inject(method = ARM, at = @At("HEAD"))
    private void cuttlefish$reset(CallbackInfo ci) { cuttlefish$swing = Float.NaN; }

    @ModifyExpressionValue(method = ARM, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;getUseAnimation()Lnet/minecraft/world/item/ItemUseAnimation;"))
    private ItemUseAnimation cuttlefish$swingWhileUsing(ItemUseAnimation animation, @Local(ordinal = 2, argsOnly = true) float attack) {
        if (Setting.USE_SWING.value().equals("1.7") && DigUse.oldUse(animation)) cuttlefish$swing = attack;
        return animation;
    }

    // 1.7 swings inside the arm placement, before the use pose
    @Inject(method = "applyItemArmTransform", at = @At("TAIL"))
    private void cuttlefish$swing(PoseStack pose, HumanoidArm arm, float height, CallbackInfo ci) {
        if (Float.isNaN(cuttlefish$swing)) return;
        float attack = cuttlefish$swing;
        cuttlefish$swing = Float.NaN;
        applyItemArmAttackTransform(pose, arm, attack);
    }

    //? if >=26.3 {
    @ModifyExpressionValue(method = ARM, at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;isUsingItem:Z", opcode = Opcodes.GETFIELD))
    private boolean cuttlefish$digUsing(boolean using) { return using || DigUse.active(); }

    @ModifyExpressionValue(method = ARM, at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/state/level/FirstPersonHandsAndItemsRenderState;useItemRemainingTicks:I", opcode = Opcodes.GETFIELD))
    private int cuttlefish$digTicks(int ticks) { return DigUse.active() ? DigUse.remaining() : ticks; }

    @ModifyExpressionValue(method = ARM, at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;useItemHand:Lnet/minecraft/world/InteractionHand;", opcode = Opcodes.GETFIELD))
    private InteractionHand cuttlefish$digHand(InteractionHand hand) { return DigUse.active() ? InteractionHand.MAIN_HAND : hand; }
    //?} else {
    /*@ModifyExpressionValue(method = ARM, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/AbstractClientPlayer;isUsingItem()Z"))
    private boolean cuttlefish$digUsing(boolean using) { return using || DigUse.active(); }

    @ModifyExpressionValue(method = ARM, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/AbstractClientPlayer;getUseItemRemainingTicks()I"))
    private int cuttlefish$digTicks(int ticks) { return DigUse.active() ? DigUse.remaining() : ticks; }

    @ModifyExpressionValue(method = ARM, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/AbstractClientPlayer;getUsedItemHand()Lnet/minecraft/world/InteractionHand;"))
    private InteractionHand cuttlefish$digHand(InteractionHand hand) { return DigUse.active() ? InteractionHand.MAIN_HAND : hand; }
    *///?}
}
