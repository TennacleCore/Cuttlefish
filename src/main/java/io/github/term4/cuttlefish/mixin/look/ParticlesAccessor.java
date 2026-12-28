package io.github.term4.cuttlefish.mixin.look;

import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleGroup;
import net.minecraft.client.particle.ParticleRenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;

@Mixin(ParticleEngine.class)
public interface ParticlesAccessor {

    @Accessor("particles")
    Map<ParticleRenderType, ParticleGroup<?>> cuttlefish$groups();
}
