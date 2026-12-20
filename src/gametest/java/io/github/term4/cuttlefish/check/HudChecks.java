package io.github.term4.cuttlefish.check;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball;
import net.minecraft.world.phys.Vec3;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;

/** What a server has drawn as 1.8: bars, counts, and what breaks. */
public final class HudChecks extends Checks {

    private static final int HEART = 0xFF1313, EXPERIENCE = 0x80FF20, ZERO = 0xFF5555;

    @Override
    protected void run() {
        bars();
        counts();
        impacts();
    }

    private void bars() {
        server("gamemode survival @a");
        server("clear @a");
        server("xp set @a 5 levels");
        context.waitTicks(10);
        BufferedImage modern = shot("bars-modern");
        atLeast("modern hearts", 20, pixels(modern, HEART));
        atLeast("modern level", 5, pixels(modern, EXPERIENCE));
        rules("hud_bars_off");
        BufferedImage off = shot("bars-off");
        equal("hud_bars_off hearts", 0, pixels(off, HEART));
        equal("hud_bars_off level", 0, pixels(off, EXPERIENCE));
        rules();
        server("gamemode creative @a");
    }

    private void counts() {
        server("clear @a");
        server("item replace entity @p hotbar.0 with stone[custom_data={\"viabridge:legacy_count\":0b}]");
        server("item replace entity @p hotbar.1 with dirt");
        context.waitTicks(60); // past the item's name
        equal("modern zero", 0, pixels(shot("count-modern"), ZERO));
        rules("zero_counts");
        BufferedImage zero = shot("count-zero");
        atLeast("zero_counts", 5, pixels(zero, ZERO));
        rules();
        server("clear @a");
    }

    private void impacts() {
        int modern = broken();
        rules("impact_particles");
        int legacy = broken();
        rules();
        equal("a modern snowball waits for the server", 0, modern);
        equal("impact_particles", 8, legacy);
    }

    // one only the client has
    private int broken() {
        context.waitTicks(60); // the last one's are gone
        int before = context.computeOnClient(client -> count(client.particleEngine.countParticles()));
        context.runOnClient(client -> {
            Snowball ball = new Snowball(client.level, client.player.getX() + 2, client.player.getY() + 1, client.player.getZ() + 2, new ItemStack(Items.SNOWBALL));
            ball.setDeltaMovement(new Vec3(0, -0.6, 0));
            for (int i = 0; i < 4; i++) ball.tick();
        });
        context.waitTick();
        return context.computeOnClient(client -> count(client.particleEngine.countParticles())) - before;
    }

    private static int count(String shown) { return Integer.parseInt(shown.replaceAll(".*\\D", "")); }

    private BufferedImage shot(String name) {
        Path path = context.takeScreenshot(name);
        try {
            return ImageIO.read(path.toFile());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static int pixels(BufferedImage image, int color) {
        int n = 0;
        for (int y = image.getHeight() * 3 / 4; y < image.getHeight(); y++) {
            for (int x = image.getWidth() / 4; x < image.getWidth() * 3 / 4; x++) if (close(image.getRGB(x, y), color)) n++;
        }
        return n;
    }

    // 1.21.11 draws text a shade off
    private static boolean close(int drawn, int color) {
        for (int shift = 0; shift < 24; shift += 8) if (Math.abs((drawn >> shift & 0xFF) - (color >> shift & 0xFF)) > 8) return false;
        return true;
    }
}
