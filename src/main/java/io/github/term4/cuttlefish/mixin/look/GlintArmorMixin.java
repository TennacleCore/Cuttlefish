package io.github.term4.cuttlefish.mixin.look;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import io.github.term4.cuttlefish.look.Glint;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
//? if >=26.3 {
import net.minecraft.client.renderer.texture.UvMapping;
//?} else {
/*import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
*///?}

/** Both passes over the first layer of the armor, and none over a trim. */
@Mixin(EquipmentLayerRenderer.class)
abstract class GlintArmorMixin {

    @Unique
    private boolean cuttlefish$pending;

    @ModifyExpressionValue(method = "renderLayers*", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;hasFoil()Z"))
    private boolean cuttlefish$plain(boolean foil) {
        cuttlefish$pending = foil && Glint.legacy();
        return foil && !cuttlefish$pending;
    }

    //? if >=26.3 {
    @WrapOperation(method = "renderLayers*", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/OrderedSubmitNodeCollector;submitModel(Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/rendertype/RenderType;IIILnet/minecraft/client/renderer/texture/UvMapping;I)V"))
    private <S> void cuttlefish$glint(OrderedSubmitNodeCollector collector, Model<? super S> model, S state, PoseStack poses, RenderType type,
                                      int light, int overlay, int color, UvMapping mapping, int outline, Operation<Void> original) {
        original.call(collector, model, state, poses, type, light, overlay, color, mapping, outline);
        if (!cuttlefish$pending) return;
        cuttlefish$pending = false;
        for (RenderType glint : Glint.armor()) original.call(collector, model, state, poses, glint, light, overlay, color, null, outline);
    }
    //?} else {
    /*@WrapOperation(method = "renderLayers*", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/OrderedSubmitNodeCollector;submitModel(Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/rendertype/RenderType;IIILnet/minecraft/client/renderer/texture/TextureAtlasSprite;ILnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;)V"))
    private <S> void cuttlefish$glint(OrderedSubmitNodeCollector collector, Model<? super S> model, S state, PoseStack poses, RenderType type, int light,
                                      int overlay, int color, TextureAtlasSprite sprite, int outline, ModelFeatureRenderer.CrumblingOverlay crumbling, Operation<Void> original) {
        original.call(collector, model, state, poses, type, light, overlay, color, sprite, outline, crumbling);
        if (!cuttlefish$pending) return;
        cuttlefish$pending = false;
        for (RenderType glint : Glint.armor()) original.call(collector, model, state, poses, glint, light, overlay, color, null, outline, null);
    }
    *///?}
}
