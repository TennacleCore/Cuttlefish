package io.github.term4.cuttlefish.mixin.look;

import io.github.term4.cuttlefish.look.Glint;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if >=26.2 {
import net.minecraft.client.renderer.feature.ItemFeatureRenderer;
import net.minecraft.client.renderer.feature.RenderTypeFeatureRenderer;
//?} else {
/*import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.world.item.ItemDisplayContext;
import java.util.List;
*///?}
//? if >=26.3
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

//? if >=26.2 {
@Mixin(ItemFeatureRenderer.class)
abstract class GlintItemMixin extends RenderTypeFeatureRenderer<ItemFeatureRenderer.Submit> {
//?} else {
/*@Mixin(ItemRenderer.class)
abstract class GlintItemMixin {
*///?}

    //? if >=26.3 {
    @ModifyExpressionValue(method = "prepareMainSubmit", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/feature/ItemFeatureRenderer$Submit;foilType()Lnet/minecraft/client/renderer/item/ItemStackRenderState$FoilType;"))
    private ItemStackRenderState.FoilType cuttlefish$plain(ItemStackRenderState.FoilType foil) {
        return Glint.legacy() ? ItemStackRenderState.FoilType.NONE : foil;
    }

    @Inject(method = "prepareMainSubmit", at = @At("TAIL"))
    private void cuttlefish$glint(ItemFeatureRenderer.Submit submit, CallbackInfo ci) {
        if (submit.foilType() != ItemStackRenderState.FoilType.NONE && Glint.legacy()) {
            Glint.items(this::getVertexBuilder, submit.pose(), submit.quads(), submit.displayContext());
        }
    }
    //?} else if >=26.2 {
    /*@Inject(method = "prepareFoilSubmit", at = @At("HEAD"), cancellable = true)
    private void cuttlefish$glint(ItemFeatureRenderer.Submit submit, CallbackInfo ci) {
        if (submit.foilType() == ItemStackRenderState.FoilType.NONE || !Glint.legacy()) return;
        Glint.items(this::getVertexBuilder, submit.pose(), submit.quads(), submit.displayContext());
        ci.cancel();
    }
    *///?} else {
    /*@Inject(method = "renderItem", at = @At("HEAD"), cancellable = true)
    private static void cuttlefish$glint(ItemDisplayContext context, PoseStack poses, MultiBufferSource buffers, int light, int overlay, int[] tints,
                                         List<BakedQuad> quads, RenderType type, ItemStackRenderState.FoilType foil, CallbackInfo ci) {
        if (foil == ItemStackRenderState.FoilType.NONE || !Glint.legacy()) return;
        ItemRenderer.renderItem(context, poses, buffers, light, overlay, tints, quads, type, ItemStackRenderState.FoilType.NONE);
        Glint.items(buffers::getBuffer, poses.last(), quads, context);
        ci.cancel();
    }
    *///?}
}
