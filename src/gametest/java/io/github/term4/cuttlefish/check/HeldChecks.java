package io.github.term4.cuttlefish.check;

import io.github.term4.cuttlefish.Setting;
import net.minecraft.client.CameraType;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;

/** Where held items sit, and the fog, by the player's own settings. */
public final class HeldChecks extends Checks {

    @Override
    protected void run() {
        server("clear @a");
        server("kill @e[type=item]");
        server("item replace entity @p hotbar.0 with diamond_sword");
        context.runOnClient(client -> client.player.getInventory().setSelectedSlot(0));
        context.waitTicks(100); // the last check's particles and the item's name are gone
        compare("first person");
        context.runOnClient(client -> client.options.setCameraType(CameraType.THIRD_PERSON_FRONT));
        context.waitTicks(5);
        compare("third person");
        context.runOnClient(client -> client.options.setCameraType(CameraType.FIRST_PERSON));
        server("clear @a");
        fog();
    }

    private void fog() {
        // a wall 66 out: at 5 chunks 1.8's fog starts at 60, modern's at 72
        server("tp @p 0.5 100 0.5 0 0");
        server("fill -12 100 66 12 120 66 white_concrete");
        int distance = context.computeOnClient(client -> client.options.renderDistance().get());
        context.runOnClient(client -> client.options.renderDistance().set(5));
        context.waitTicks(100);
        BufferedImage modern = shot("fog-modern");
        context.runOnClient(client -> Setting.FOG.set("1.8"));
        context.waitTicks(1);
        BufferedImage legacy = shot("fog-1.8");
        context.runOnClient(client -> Setting.FOG.set("modern"));
        server("fill -12 100 66 12 120 66 air");
        context.runOnClient(client -> client.options.renderDistance().set(distance));
        atLeast("1.8 fog", 1000, changed(modern, legacy));
    }

    private void compare(String view) {
        String name = view.replace(' ', '-');
        BufferedImage modern = shot(name + "-modern");
        set("1.8");
        BufferedImage legacy18 = shot(name + "-1.8");
        set("1.7");
        BufferedImage legacy17 = shot(name + "-1.7");
        set("modern");
        // a sword sits the same in 1.8 and modern
        atMost(view + " 1.8 sword", 200, changed(modern, legacy18));
        atLeast(view + " 1.7 sword", 300, changed(modern, legacy17));
    }

    private void set(String value) {
        context.runOnClient(client -> Setting.HELD_ITEM.set(value));
        context.waitTicks(1);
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
            return ImageIO.read(context.takeScreenshot("held-" + name).toFile());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
