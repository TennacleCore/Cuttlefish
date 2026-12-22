package io.github.term4.cuttlefish.check;

import io.github.term4.cuttlefish.Setting;
import io.github.term4.cuttlefish.look.Flames;
import net.minecraft.client.TextureFilteringMethod;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.EntityDimensions;

import java.awt.image.BufferedImage;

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
        texels();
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
        atLeast("1.8 mycelium unturned", 1000, rebuilt(modern, "rotations-1.8", 1000));
        server("fill -8 99 -8 8 99 8 dirt");
        context.waitTicks(30);
        BufferedImage dirt = shot("rotations-dirt-1.8");
        context.runOnClient(client -> Setting.ROTATIONS.set("1.7"));
        atLeast("1.7 dirt unturned", 1000, rebuilt(dirt, "rotations-dirt-1.7", 1000));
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
        atLeast("fast grass sides", 1000, rebuilt(tinted, "grass-fast", 1000));
        context.runOnClient(client -> Setting.FAST_GRASS.set("false"));
        server("fill -1 100 2 1 101 2 air");
        context.waitTicks(30);
    }

    // a soft edge is a blend: more colors than the texture has
    private void texels() {
        server("fill -3 100 3 3 104 3 cobblestone");
        server("tp @a 0.5 100 1.5 23 -17");
        context.waitTicks(30);
        int soft = colors(shot("texels-modern"));
        context.runOnClient(client -> Setting.BLOCK_TEXTURES.set("1.8"));
        context.waitTicks(3);
        int hard = colors(shot("texels-1.8"));
        context.runOnClient(client -> Setting.BLOCK_TEXTURES.set("modern"));
        atMost("1.8 block pixels unblended", soft * 2 / 3, hard);

        // both filters act on shrunken texels: a floor seen low
        server("fill -6 99 -60 6 99 -9 cobblestone");
        server("tp @a 0.5 100 0.5 180 8");
        context.runOnClient(client -> client.options.textureFiltering().set(TextureFilteringMethod.RGSS));
        context.waitTicks(5);
        BufferedImage rgss = shot("texels-rgss");
        context.runOnClient(client -> Setting.RGSS.set("false"));
        context.waitTicks(3);
        atLeast("RGSS off", 300, changed(rgss, shot("texels-rgss-off")));
        context.runOnClient(client -> Setting.RGSS.set("true"));

        context.runOnClient(client -> client.options.textureFiltering().set(TextureFilteringMethod.ANISOTROPIC));
        context.waitTicks(5);
        BufferedImage sharp = shot("texels-anisotropic");
        context.runOnClient(client -> Setting.ANISOTROPY.set("false"));
        context.waitTicks(3);
        atLeast("anisotropic off", 300, changed(sharp, shot("texels-anisotropic-off")));
        context.runOnClient(client -> {
            Setting.ANISOTROPY.set("true");
            client.options.textureFiltering().set(TextureFilteringMethod.NONE);
        });
        server("fill -3 100 3 3 104 3 air");
        server("fill -6 99 -60 6 99 -9 air");
        server("tp @a 0.5 100 0.5 0 45");
        context.waitTicks(10);
    }

    private static int colors(BufferedImage all) {
        java.util.Set<Integer> seen = new java.util.HashSet<>();
        int w = all.getWidth(), h = all.getHeight();
        for (int y = h / 4; y < h * 3 / 4; y++) for (int x = w / 4; x < w * 3 / 4; x++) seen.add(all.getRGB(x, y));
        return seen.size();
    }

    // a whole-world rebuild takes seconds under load
    private int rebuilt(BufferedImage before, String name, int least) {
        int changed = 0;
        for (int i = 0; i < 6 && changed < least; i++) {
            context.waitTicks(20);
            changed = changed(before, shot(name + "-" + i));
        }
        return changed;
    }

    private BufferedImage shot(String name) { return shot("world", name); }
}
