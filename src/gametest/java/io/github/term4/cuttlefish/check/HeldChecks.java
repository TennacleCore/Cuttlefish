package io.github.term4.cuttlefish.check;

import io.github.term4.cuttlefish.Setting;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;

import java.awt.image.BufferedImage;

/** Where held items sit, the glint, the fog and the sky, by the player's own settings. */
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
        shapes();
        glint();
        server("clear @a");
        fog();
        sky();
        lowFog();
        water();
        shading();
        lightmap();
    }

    private void lightmap() {
        server("tp @p 4000.5 101 4000.5 0 30");
        context.waitTicks(60);
        server("fill 3995 99 3995 4005 106 4005 stone hollow");
        server("setblock 4000 100 4003 torch");
        context.waitTicks(40);
        BufferedImage modern = shot("lightmap-modern");
        context.runOnClient(client -> Setting.LIGHTMAP.set("1.8"));
        context.waitTicks(2);
        BufferedImage legacy = shot("lightmap-1.8");
        context.runOnClient(client -> Setting.LIGHTMAP.set("modern"));
        server("fill 3995 99 3995 4005 106 4005 air");
        // 1.8's dim block light is far less yellow
        atLeast("1.8 torch light, less yellow", 4, (int) (yellow(modern) - yellow(legacy)));
    }

    private static double yellow(BufferedImage image) {
        long sum = 0;
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                int p = image.getRGB(x, y);
                sum += (p >> 16 & 0xFF) - (p & 0xFF);
            }
        }
        return (double) sum / (image.getWidth() * image.getHeight());
    }

    private void shading() {
        // hotbar slot 1 at gui scale 2; 1.8 over modern, from each side face's normal and light
        server("item replace entity @a hotbar.1 with white_concrete");
        context.waitTicks(20);
        BufferedImage modern = shot("shading-modern");
        context.runOnClient(client -> Setting.SHADING.set("1.8"));
        context.waitTicks(2);
        BufferedImage legacy = shot("shading-1.8");
        context.runOnClient(client -> Setting.SHADING.set("modern"));
        server("item replace entity @a hotbar.1 with air");
        within("1.8 inventory block, left face", 0.637 / 0.651, red(legacy, 297, 463) / red(modern, 297, 463), 0.02);
        within("1.8 inventory block, right face", 0.435 / 0.400, red(legacy, 309, 463) / red(modern, 309, 463), 0.02);
    }

    private static double red(BufferedImage image, int cx, int cy) {
        double sum = 0;
        for (int y = cy - 1; y <= cy + 1; y++) for (int x = cx - 1; x <= cx + 1; x++) sum += image.getRGB(x, y) >> 16 & 0xFF;
        return sum / 9;
    }

    private void lowFog() {
        // a flat world darkens under y 1 in 1.8, only at its floor in modern
        server("gamemode spectator @a");
        server("tp @p 3000.5 0.2 3000.5 0 0");
        context.waitTicks(60);
        BufferedImage modern = shot("low-fog-modern");
        context.runOnClient(client -> Setting.FOG.set("1.8"));
        context.waitTicks(2);
        BufferedImage legacy = shot("low-fog-1.8");
        context.runOnClient(client -> Setting.FOG.set("modern"));
        server("gamemode creative @a");
        atLeast("1.8 fog under y 32", 1000, changed(modern, legacy));
    }

    private void water() {
        server("tp @p 2000.5 100 2000.5 0 0");
        context.waitTicks(60);
        server("fill 1990 90 1990 2010 110 2010 water");
        context.waitTicks(20);
        BufferedImage modern = shot("water-modern");
        for (String look : new String[]{"1.8", "1.7"}) {
            context.runOnClient(client -> Setting.WATER.set(look));
            context.waitTicks(2);
            atLeast(look + " water", 1000, changed(modern, shot("water-" + look)));
        }
        context.runOnClient(client -> Setting.WATER.set("modern"));
        server("fill 1990 90 1990 2010 110 2010 air");
    }

    private void sky() {
        // a hole in the flat floor, far from the other checks, looked into from the horizon's height up
        server("gamemode spectator @a");
        server("tp @p 1000.5 0 1000.5 0 90");
        context.waitTicks(100);
        server("fill 980 -64 980 1020 -60 1020 air");
        context.waitTicks(20);
        BufferedImage modern = shot("sky-modern");
        context.runOnClient(client -> Setting.SKY.set("1.8"));
        context.waitTicks(1);
        BufferedImage legacy = shot("sky-1.8");
        context.runOnClient(client -> Setting.SKY.set("modern"));
        server("gamemode creative @a");
        atLeast("1.8 void", 1000, changed(modern, legacy));
    }

    private void glint() {
        glint("first-person");
        context.runOnClient(client -> client.options.setCameraType(CameraType.THIRD_PERSON_FRONT));
        glint("third-person");
        context.runOnClient(client -> client.options.setCameraType(CameraType.FIRST_PERSON));
        context.setScreen(() -> new InventoryScreen(Minecraft.getInstance().player));
        glint("inventory");
        context.setScreen(() -> null);
    }

    // the glint moves, so each look is held against the same items without it
    private void glint(String view) {
        equip("");
        context.waitTicks(5);
        BufferedImage plain = shot("glint-" + view + "-plain");
        equip("[enchantment_glint_override=true]");
        context.waitTicks(5);
        for (String look : Setting.GLINT.options()) {
            context.runOnClient(client -> Setting.GLINT.set(look));
            context.waitTicks(1);
            atLeast(view + " " + look + " glint", 50, changed(plain, shot("glint-" + view + "-" + look)));
        }
        context.runOnClient(client -> Setting.GLINT.set("modern"));
    }

    private void equip(String components) {
        server("item replace entity @p hotbar.0 with diamond_sword" + components);
        server("item replace entity @p armor.chest with diamond_chestplate" + components);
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

    // a head and a carpet in hand and in the hotbar: each old look draws them its own way
    private void shapes() {
        for (String item : new String[] {"skeleton_skull", "white_carpet"}) {
            server("item replace entity @p hotbar.0 with " + item);
            context.waitTicks(40);
            BufferedImage modern = shot(item + "-modern");
            set("1.8");
            BufferedImage legacy18 = shot(item + "-1.8");
            set("1.7");
            BufferedImage legacy17 = shot(item + "-1.7");
            set("modern");
            atLeast("1.8 " + item, 200, changed(modern, legacy18));
            atLeast("1.7 " + item, 200, changed(modern, legacy17));
            atLeast("1.7 and 1.8 " + item, 200, changed(legacy18, legacy17));
        }
        server("item replace entity @p hotbar.0 with diamond_sword");
        context.waitTicks(40);
    }

    private void set(String value) {
        context.runOnClient(client -> Setting.HELD_ITEM.set(value));
        context.waitTicks(1);
    }

    private BufferedImage shot(String name) { return shot("held", name); }
}
