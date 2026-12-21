package io.github.term4.cuttlefish.mixin.look;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import io.github.term4.cuttlefish.look.HandItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if >=26.3 {
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;

@Mixin(FirstPersonHandsAndItemsRenderer.class)
//?} else {
/*import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

@Mixin(ItemInHandRenderer.class)
*///?}
abstract class HandItemMixin {

    //? if >=26.3 {
    @Inject(method = "submitArmWithItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/item/ItemStackRenderState;submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;III)V"))
    private void cuttlefish$place(CallbackInfo ci, @Local(argsOnly = true) InteractionHand hand, @Local(argsOnly = true) PoseStack pose) {
        HumanoidArm main = Minecraft.getInstance().options.mainHand().get();
        HumanoidArm arm = hand == InteractionHand.MAIN_HAND ? main : main.getOpposite();
        HandItem.apply(pose, arm == HumanoidArm.LEFT);
    }
    //?} else {
    /*@Inject(method = "renderItem", at = @At("HEAD"))
    private void cuttlefish$place(LivingEntity mob, ItemStack item, ItemDisplayContext context, PoseStack pose, SubmitNodeCollector nodes, int light, CallbackInfo ci) {
        if (context.firstPerson() && !item.isEmpty()) HandItem.apply(pose, context == ItemDisplayContext.FIRST_PERSON_LEFT_HAND);
    }
    *///?}
}
