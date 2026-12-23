package io.github.term4.cuttlefish.check;

import io.github.term4.cuttlefish.Setting;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.SingleQuadParticle;
//? if >=26.1 {
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
//?} else {
/*import net.minecraft.client.renderer.state.QuadParticleRenderState;
*///?}
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.ParticleTypes;

import java.lang.reflect.Field;
import java.util.List;
import java.util.stream.Stream;

/** What only the player sees, by the player's own settings. */
public final class LookChecks extends Checks {

    private static com.mojang.brigadier.CommandDispatcher<?> dispatcher() {
        //? if >=26.1 {
        return net.fabricmc.fabric.api.client.command.v2.ClientCommands.getActiveDispatcher();
        //?} else {
        /*return net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.getActiveDispatcher();
        *///?}
    }

    @Override
    protected void run() {
        equal("smooth_particles at first", true, Setting.SMOOTH_PARTICLES.on());
        // 16 pictures in 6 to 9 ticks
        equal("smooth_particles within a tick", true, pictures().distinct().count() > 1);
        for (String name : new String[] {"cuttlefish", "cf"}) {
            equal("/" + name + " offers", "[games, profiles, set, settings]", context.computeOnClient(client ->
                    new java.util.TreeSet<>(dispatcher().getRoot().getChild(name).getChildren().stream().map(c -> c.getName()).toList()).toString()));
        }
        context.runOnClient(client -> client.player.connection.sendCommand("cf set smooth_particles false"));
        context.waitTicks(2);
        equal("smooth_particles off by command", false, Setting.SMOOTH_PARTICLES.on());
        List<TextureAtlasSprite> ticked = pictures().toList();
        equal("modern particle within a tick", 1L, ticked.stream().distinct().count());
        context.runOnClient(client -> Setting.SMOOTH_PARTICLES.set("true"));
    }

    private Stream<TextureAtlasSprite> pictures() {
        return context.computeOnClient(client -> {
            SingleQuadParticle particle = (SingleQuadParticle) client.particleEngine.createParticle(ParticleTypes.EXPLOSION, 0, 200, 0, 0, 0, 0);
            for (int i = 0; i < 3; i++) particle.tick();
            TextureAtlasSprite ticked = sprite(particle);
            List<TextureAtlasSprite> seen = Stream.of(0f, 0.25f, 0.5f, 0.75f, 0.99f).map(partial -> drawn(client, particle, partial)).toList();
            equal("a particle on the tick", ticked, seen.getFirst());
            return seen;
        }).stream();
    }

    private static TextureAtlasSprite drawn(Minecraft client, SingleQuadParticle particle, float partial) {
        particle.extract(new QuadParticleRenderState(), camera(client), partial);
        return sprite(particle);
    }

    static Camera camera(Minecraft client) {
        //? if >=26.1 {
        return client.gameRenderer.mainCamera();
        //?} else {
        /*return client.gameRenderer.getMainCamera();
        *///?}
    }

    private static TextureAtlasSprite sprite(SingleQuadParticle particle) {
        try {
            Field sprite = SingleQuadParticle.class.getDeclaredField("sprite");
            sprite.setAccessible(true);
            return (TextureAtlasSprite) sprite.get(particle);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
    }
}
