package io.github.term4.cuttlefish.check;

import io.github.term4.cuttlefish.Setting;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;

/** Item name colors, the durability bar, and a drawn bow in the hotbar. */
public final class ItemLookChecks extends Checks {

    @Override
    protected void run() {
        server("clear @a");
        server("gamemode survival @a");
        server("tp @a 0.5 100 0.5 0 0");
        context.waitTicks(10);
        rarity();
        durability();
        useIcons();
        server("clear @a");
        server("gamemode creative @a");
    }

    private void rarity() {
        equal("modern nether star colored", true, rarity(Items.NETHER_STAR) != Rarity.COMMON);
        context.runOnClient(client -> Setting.RARITY.set("1.8"));
        equal("1.8 nether star", Rarity.COMMON, rarity(Items.NETHER_STAR));
        equal("1.8 golden apple", Rarity.RARE, rarity(Items.GOLDEN_APPLE));
        equal("1.8 enchanted golden apple", Rarity.EPIC, rarity(Items.ENCHANTED_GOLDEN_APPLE));
        context.runOnClient(client -> Setting.RARITY.set("modern"));
    }

    private Rarity rarity(net.minecraft.world.item.Item item) { return context.computeOnClient(client -> new ItemStack(item).getRarity()); }

    private void durability() {
        server("item replace entity @a hotbar.1 with diamond_sword[damage=780]");
        context.waitTicks(20);
        BufferedImage modern = shot("bar-modern");
        context.runOnClient(client -> Setting.DURABILITY.set("1.8"));
        context.waitTicks(1);
        atLeast("1.8 durability bar", 20, hotbarChanged(modern, shot("bar-1.8")));
        context.runOnClient(client -> Setting.DURABILITY.set("modern"));
        server("item replace entity @a hotbar.1 with air");
    }

    private void useIcons() {
        server("item replace entity @a hotbar.0 with bow");
        server("item replace entity @a hotbar.8 with arrow 64");
        context.runOnClient(client -> client.player.getInventory().setSelectedSlot(0));
        context.waitTicks(20);
        context.getInput().holdKey(o -> o.keyUse);
        context.waitTicks(30);
        BufferedImage modern = shot("bow-modern");
        context.runOnClient(client -> Setting.USE_ICONS.set("1.8"));
        context.waitTicks(1);
        atLeast("1.8 bow in the hotbar", 20, hotbarChanged(modern, shot("bow-1.8")));
        context.getInput().releaseKey(o -> o.keyUse);
        context.runOnClient(client -> Setting.USE_ICONS.set("modern"));
        context.waitTicks(10);
    }

    // the hotbar's slots at gui scale 2, under the hand
    private static int hotbarChanged(BufferedImage a, BufferedImage b) {
        int n = 0;
        for (int y = 440; y < 476; y++) {
            for (int x = 247; x < 607; x++) {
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
            return ImageIO.read(context.takeScreenshot("items-" + name).toFile());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
