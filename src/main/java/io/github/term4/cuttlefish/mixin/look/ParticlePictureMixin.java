package io.github.term4.cuttlefish.mixin.look;

import com.llamalad7.mixinextras.sugar.Local;
import io.github.term4.cuttlefish.Setting;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SingleQuadParticle.class)
abstract class ParticlePictureMixin extends Particle {

    //? if >=26.1 {
    @Unique
    private static final String EXTRACT = "extractRotatedQuad(Lnet/minecraft/client/renderer/state/level/QuadParticleRenderState;Lorg/joml/Quaternionf;FFFF)V";
    //?} else {
    /*@Unique
    private static final String EXTRACT = "extractRotatedQuad(Lnet/minecraft/client/renderer/state/QuadParticleRenderState;Lorg/joml/Quaternionf;FFFF)V";
    *///?}

    /** SpriteSet#get takes whole numbers: ages and lifetimes are given in these. */
    @Unique
    private static final int STEPS = 256;

    @Shadow
    protected TextureAtlasSprite sprite;

    /** The pictures it goes through, and the age it last picked one at. */
    @Unique
    private SpriteSet cuttlefish$pictures;
    @Unique
    private int cuttlefish$pickedAt;

    private ParticlePictureMixin(ClientLevel level, double x, double y, double z) { super(level, x, y, z); }

    @Inject(method = "setSpriteFromAge", at = @At("TAIL"))
    private void cuttlefish$byAge(SpriteSet pictures, CallbackInfo ci) {
        cuttlefish$pictures = pictures;
        cuttlefish$pickedAt = age;
    }

    @Inject(method = "setSprite", at = @At("HEAD"))
    private void cuttlefish$byHand(TextureAtlasSprite picture, CallbackInfo ci) { cuttlefish$pictures = null; }

    @Inject(method = EXTRACT, at = @At("HEAD"))
    private void cuttlefish$between(CallbackInfo ci, @Local(argsOnly = true, ordinal = 3) float partial) {
        if (cuttlefish$pictures == null || lifetime <= 0 || !Setting.SMOOTH_PARTICLES.on()) return;
        // one that picks once and keeps it, or picks before it ages
        if (age - cuttlefish$pickedAt > 1) return;
        int at = Math.min((int) ((cuttlefish$pickedAt + partial) * STEPS), lifetime * STEPS);
        sprite = cuttlefish$pictures.get(at, lifetime * STEPS);
    }
}
