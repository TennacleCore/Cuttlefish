package io.github.term4.cuttlefish.check;

import io.github.term4.cuttlefish.Setting;
import io.github.term4.cuttlefish.look.Potions;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

/** Item name colors, potion colors, the durability bar, a drawn bow in the hotbar, and the player's own hand. */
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
        swingSpeed();
        heldItem();
        castRod();
        potionColors();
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

    private void potionColors() {
        equal("modern swiftness", 0xFF33EBFF, swiftness());
        equal("modern splash", 0x33EBFF, context.computeOnClient(client -> Potions.color(0x33EBFF)));
        context.runOnClient(client -> Setting.POTION_COLORS.set("1.8"));
        equal("1.8 swiftness", 0xFF7CAFC6, swiftness());
        equal("a modern-only effect keeps its color", 0xCEFFFF, context.computeOnClient(client -> Potions.color(0xCEFFFF)));
        equal("speed and jump boost, one cloud of 1.8's colors", 0x264FD789, context.computeOnClient(client -> {
            ColorParticleOption blend = (ColorParticleOption) Potions.blend(List.of(
                    ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, 0x2633EBFF),
                    ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, 0x26FDFF84)));
            return Math.round(blend.getAlpha() * 255) << 24 | Math.round(blend.getRed() * 255) << 16
                    | Math.round(blend.getGreen() * 255) << 8 | Math.round(blend.getBlue() * 255);
        }));
        context.runOnClient(client -> Setting.POTION_COLORS.set("modern"));
    }

    private int swiftness() {
        return context.computeOnClient(client -> new PotionContents(net.minecraft.world.item.alchemy.Potions.SWIFTNESS).getColor());
    }

    private void swingSpeed() {
        int usual = swingTicks();
        context.runOnClient(client -> Setting.SWING_SPEED.set("2"));
        int fast = swingTicks();
        context.runOnClient(client -> Setting.SWING_SPEED.set("1"));
        atLeast("a swing at all", 2, fast);
        atMost("a swing twice as fast", usual / 2 + 1, fast);
    }

    private int swingTicks() {
        context.waitTicks(10);
        press(o -> o.keyAttack);
        int ticks = 0;
        //? if >=26.3 {
        while (player(LocalPlayer::isSwinging) && ticks < 40) {
        //?} else {
        /*while (player(p -> p.swinging) && ticks < 40) {
        *///?}
            context.waitTick();
            ticks++;
        }
        return ticks;
    }

    private void heldItem() {
        server("item replace entity @a weapon.mainhand with diamond_sword");
        context.waitTicks(20);
        BufferedImage usual = shot("held-usual");
        context.runOnClient(client -> Setting.ITEM_SCALE.set("1.5"));
        context.waitTicks(1);
        atLeast("a bigger held item", 500, changed(usual, shot("held-bigger")));
        context.runOnClient(client -> {
            Setting.ITEM_SCALE.set("1");
            Setting.ITEM_Y.set("0.3");
        });
        context.waitTicks(1);
        atLeast("a raised held item", 500, changed(usual, shot("held-raised")));
        context.runOnClient(client -> Setting.ITEM_Y.set("0"));
        context.waitTicks(1);
        atMost("the held item back", 50, changed(usual, shot("held-back")));
        server("item replace entity @a weapon.mainhand with air");
    }

    private void castRod() {
        server("item replace entity @a weapon.mainhand with fishing_rod");
        context.waitTicks(10);
        press(o -> o.keyUse);
        context.waitTicks(10);
        equal("a cast rod", true, player(p -> p.fishing != null));
        List<Object> stick = identity(new ItemStack(Items.STICK));
        context.runOnClient(client -> Setting.CAST_ROD.set("1.7"));
        equal("a 1.7 cast rod is a stick", stick, identity(new ItemStack(Items.FISHING_ROD)));
        context.runOnClient(client -> Setting.CAST_ROD.set("modern"));
        equal("a modern cast rod", false, stick.equals(identity(new ItemStack(Items.FISHING_ROD))));
        press(o -> o.keyUse);
        context.waitTicks(5);
        server("item replace entity @a weapon.mainhand with air");
    }

    // what the model cache tells items apart by
    private List<Object> identity(ItemStack item) {
        return context.computeOnClient(client -> {
            List<Object> seen = new ArrayList<>();
            ItemStackRenderState state = new ItemStackRenderState() {
                @Override
                public void appendModelIdentityElement(Object element) {
                    seen.add(element);
                    super.appendModelIdentityElement(element);
                }
            };
            client.getItemModelResolver().updateForLiving(state, item, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, client.player);
            return seen;
        });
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

    private BufferedImage shot(String name) { return shot("items", name); }
}
