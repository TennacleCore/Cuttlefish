package io.github.term4.cuttlefish.mixin.look;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.platform.Lighting;
import io.github.term4.cuttlefish.look.Shading;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(Lighting.class)
abstract class LightingMixin implements Shading.Lights {

    // 1.8's GUI lights; its GUI frame matches modern's item atlas
    @Unique private static final Matrix4f LEGACY_ITEMS = new Matrix4f().rotationY((float) Math.toRadians(-30)).rotateX((float) Math.toRadians(165));

    @Unique private Vector3f cuttlefish$modern0, cuttlefish$modern1;

    @Unique
    private void cuttlefish$keep(Lighting.Entry entry, Vector3fc light0, Vector3fc light1) {
        if (entry != Lighting.Entry.ITEMS_3D) return;
        cuttlefish$modern0 = new Vector3f(light0);
        cuttlefish$modern1 = new Vector3f(light1);
    }

    @Override
    public void cuttlefish$items3d(boolean legacy) {
        if (cuttlefish$modern0 == null) return;
        if (!legacy) updateBuffer(Lighting.Entry.ITEMS_3D, cuttlefish$modern0, cuttlefish$modern1);
        else updateBuffer(Lighting.Entry.ITEMS_3D, LEGACY_ITEMS.transformDirection(DIFFUSE_LIGHT_0, new Vector3f()), LEGACY_ITEMS.transformDirection(DIFFUSE_LIGHT_1, new Vector3f()));
    }

    //? if >=26.2 {
    @Shadow @Final private static Vector3fc DIFFUSE_LIGHT_0;
    @Shadow @Final private static Vector3fc DIFFUSE_LIGHT_1;

    @Shadow private void updateBuffer(Lighting.Entry entry, Vector3fc light0, Vector3fc light1) {}

    @WrapOperation(method = "<init>", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/Lighting;updateBuffer(Lcom/mojang/blaze3d/platform/Lighting$Entry;Lorg/joml/Vector3fc;Lorg/joml/Vector3fc;)V"))
    private void cuttlefish$keep(Lighting lighting, Lighting.Entry entry, Vector3fc light0, Vector3fc light1, Operation<Void> original) {
        cuttlefish$keep(entry, light0, light1);
        original.call(lighting, entry, light0, light1);
    }

    @ModifyArg(method = "updateLevel", index = 2, at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/Lighting;updateBuffer(Lcom/mojang/blaze3d/platform/Lighting$Entry;Lorg/joml/Vector3fc;Lorg/joml/Vector3fc;)V"))
    private Vector3fc cuttlefish$overworldInNether(Vector3fc light1) { return Shading.legacy() ? DIFFUSE_LIGHT_1 : light1; }
    //?} else {
    /*@Shadow @Final private static Vector3f DIFFUSE_LIGHT_0;
    @Shadow @Final private static Vector3f DIFFUSE_LIGHT_1;

    @Shadow private void updateBuffer(Lighting.Entry entry, Vector3f light0, Vector3f light1) {}

    @WrapOperation(method = "<init>", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/Lighting;updateBuffer(Lcom/mojang/blaze3d/platform/Lighting$Entry;Lorg/joml/Vector3f;Lorg/joml/Vector3f;)V"))
    private void cuttlefish$keep(Lighting lighting, Lighting.Entry entry, Vector3f light0, Vector3f light1, Operation<Void> original) {
        cuttlefish$keep(entry, light0, light1);
        original.call(lighting, entry, light0, light1);
    }

    @ModifyArg(method = "updateLevel", index = 2, at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/Lighting;updateBuffer(Lcom/mojang/blaze3d/platform/Lighting$Entry;Lorg/joml/Vector3f;Lorg/joml/Vector3f;)V"))
    private Vector3f cuttlefish$overworldInNether(Vector3f light1) { return Shading.legacy() ? DIFFUSE_LIGHT_1 : light1; }
    *///?}
}
