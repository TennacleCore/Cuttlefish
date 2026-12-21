package io.github.term4.cuttlefish.mixin.look;

import io.github.term4.cuttlefish.look.NameTags;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
//? if >=26.2 {
import net.minecraft.client.renderer.entity.EntityRenderer;

@Mixin(EntityRenderer.class)
//?} else {
/*import net.minecraft.client.renderer.entity.player.AvatarRenderer;

@Mixin(AvatarRenderer.class)
*///?}
abstract class ScoreLineMixin {

    //? if >=26.2 {
    @ModifyArg(method = "submitNameDisplay(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;I)V", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V"), index = 1)
    //?} else {
    /*@ModifyArg(method = "submitNameTag", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V"), index = 1)
    *///?}
    private float cuttlefish$lift(float y) { return NameTags.legacy() ? y * NameTags.GROWTH : y; }
}
