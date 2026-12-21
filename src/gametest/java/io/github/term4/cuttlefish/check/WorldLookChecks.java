package io.github.term4.cuttlefish.check;

import io.github.term4.cuttlefish.Setting;
import io.github.term4.cuttlefish.look.Flames;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.EntityDimensions;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;

/** Mining cracks, block outlines, block turns, and the fire on a crouching player. */
public final class WorldLookChecks extends Checks {

    @Override
    protected void run() {
        server("clear @a");
        server("gamemode survival @a");
        server("fill -8 99 -8 8 99 8 stone");
        server("fill -8 100 -8 8 104 8 air");
        server("setblock 0 100 2 obsidian");
        server("tp @a 0.5 100 0.5 0 45");
        context.waitTicks(20);
        cracks();
        outline();
        flames();
        rotations();
        grass();
        server("fill -8 99 -8 8 99 8 stone");
        server("fill -8 100 -8 8 104 8 air");
        server("gamemode creative @a");
    }

    private void cracks() {
        equal("modern first crack", 0, firstCrack());
        context.runOnClient(client -> Setting.CRACKS.set("1.8"));
        equal("1.8 first crack", -1, firstCrack());
        context.runOnClient(client -> Setting.CRACKS.set("modern"));
    }

    private int firstCrack() {
        context.getInput().holdKey(o -> o.keyAttack);
        context.waitTicks(3);
        int stage = context.computeOnClient(client -> client.gameMode.getDestroyStage());
        context.getInput().releaseKey(o -> o.keyAttack);
        context.waitTicks(10);
        return stage;
    }

    private void outline() {
        server("setblock 0 100 2 oak_stairs[facing=south]");
        context.waitTicks(5);
        BufferedImage modern = shot("outline-modern");
        context.runOnClient(client -> Setting.OUTLINE.set("1.8"));
        context.waitTicks(1);
        atLeast("1.8 outline", 50, changed(modern, shot("outline-1.8")));
        context.runOnClient(client -> Setting.OUTLINE.set("modern"));
        server("gamemode adventure @a");
        context.waitTicks(5);
        BufferedImage adventure = shot("outline-adventure");
        context.runOnClient(client -> Setting.OUTLINE.set("1.7"));
        context.waitTicks(1);
        atLeast("1.7 outline in adventure", 50, changed(adventure, shot("outline-adventure-1.7")));
        context.runOnClient(client -> Setting.OUTLINE.set("modern"));
        server("gamemode survival @a");
        server("setblock 0 100 2 air");
    }

    private void flames() {
        context.getInput().holdKey(o -> o.keyShift);
        context.waitTicks(5);
        equal("modern flame", null, flameHeight());
        context.runOnClient(client -> Setting.FLAMES.set("1.8"));
        equal("1.8 flame while sneaking", 1.8F, flameHeight());
        context.runOnClient(client -> Setting.FLAMES.set("modern"));
        context.getInput().releaseKey(o -> o.keyShift);
        context.waitTicks(5);
    }

    private Float flameHeight() {
        return context.computeOnClient(client -> {
            AvatarRenderState state = new AvatarRenderState();
            state.id = client.player.getId();
            EntityDimensions standing = Flames.standing(state);
            return standing == null ? null : standing.height();
        });
    }

    private void rotations() {
        // straight down at a field of mycelium, then dirt: modern turns both, 1.8 only dirt, 1.7 neither
        server("fill -8 99 -8 8 99 8 mycelium");
        server("tp @a 0.5 104 0.5 0 90");
        context.waitTicks(30);
        BufferedImage modern = shot("rotations-modern");
        context.runOnClient(client -> Setting.ROTATIONS.set("1.8"));
        context.waitTicks(30);
        atLeast("1.8 mycelium unturned", 1000, changed(modern, shot("rotations-1.8")));
        server("fill -8 99 -8 8 99 8 dirt");
        context.waitTicks(30);
        BufferedImage dirt = shot("rotations-dirt-1.8");
        context.runOnClient(client -> Setting.ROTATIONS.set("1.7"));
        context.waitTicks(30);
        atLeast("1.7 dirt unturned", 1000, changed(dirt, shot("rotations-dirt-1.7")));
        context.runOnClient(client -> Setting.ROTATIONS.set("modern"));
        context.waitTicks(30);
    }

    private void grass() {
        server("fill -8 99 -8 8 99 8 stone");
        server("fill -1 100 2 1 101 2 grass_block");
        server("tp @a 0.5 100 0.5 0 0");
        context.waitTicks(30);
        BufferedImage tinted = shot("grass-modern");
        context.runOnClient(client -> Setting.FAST_GRASS.set("true"));
        context.waitTicks(30);
        atLeast("fast grass sides", 1000, changed(tinted, shot("grass-fast")));
        context.runOnClient(client -> Setting.FAST_GRASS.set("false"));
        server("fill -1 100 2 1 101 2 air");
        context.waitTicks(30);
    }

    private static int changed(BufferedImage a, BufferedImage b) {
        int n = 0;
        for (int y = 0; y < a.getHeight(); y++) {
            for (int x = 0; x < a.getWidth(); x++) {
                int p = a.getRGB(x, y), q = b.getRGB(x, y);
                for (int shift = 0; shift < 24; shift += 8) {
                    if (Math.abs((p >> shift & 0xFF) - (q >> shift & 0xFF)) > 16) {
                        n++;
                        break;
                    }
                }
            }
        }
        return n;
    }

    private BufferedImage shot(String name) {
        try {
            return ImageIO.read(context.takeScreenshot("world-" + name).toFile());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
