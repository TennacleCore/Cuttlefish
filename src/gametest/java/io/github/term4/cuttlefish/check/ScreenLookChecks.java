package io.github.term4.cuttlefish.check;

import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.Entity;
import net.minecraft.gizmos.SimpleGizmoCollector;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.client.renderer.debug.EntityHitboxDebugRenderer;
import java.util.Map;
import java.util.TreeMap;
import java.lang.reflect.Method;
import io.github.term4.cuttlefish.Setting;
import io.github.term4.cuttlefish.mixin.look.ContainerSpotAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.resources.Identifier;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.world.inventory.Slot;
import com.mojang.blaze3d.platform.InputConstants;

import java.awt.image.BufferedImage;

/** Tooltips, slot hover, buttons and lists, the debug screen and text effects. */
public final class ScreenLookChecks extends Checks {

    @Override
    protected void run() {
        server("tp @a 0.5 100 0.5 0 0");
        server("time set noon");
        context.waitTicks(5);
        text();
        debug();
        hitboxes();
        slots();
        lists();
        menus();
        escape();
    }

    private void text() {
        server("tellraw @a {text:\"------------------------------\",strikethrough:true}");
        context.waitTicks(2);
        context.runOnClient(client -> Setting.TEXT.set("modern"));
        BufferedImage modern = shot("screen", "strike-modern");
        context.runOnClient(client -> Setting.TEXT.set("1.8"));
        context.waitTicks(2);
        atLeast("1.8 strikethrough higher", 20, changed(modern, shot("screen", "strike-1.8")));
        context.runOnClient(client -> Setting.TEXT.set("modern"));
    }

    // the fps line changes every frame, so only the boxes behind the text can tell them apart
    private void debug() {
        BufferedImage off = shot("screen", "debug-off");
        context.getInput().pressKey(InputConstants.KEY_F3);
        context.waitTicks(5);
        int modern = changed(off, shot("screen", "debug-modern"));
        context.runOnClient(client -> Setting.DEBUG_SCREEN.set("1.7"));
        context.waitTicks(2);
        BufferedImage oldCross = center(shot("screen", "debug-1.7-crosshair"));
        int flat = changed(off, shot("screen", "debug-1.7"));
        context.runOnClient(client -> Setting.DEBUG_SCREEN.set("1.8"));
        context.waitTicks(2);
        BufferedImage axes = center(shot("screen", "debug-1.8"));
        context.runOnClient(client -> Setting.DEBUG_SCREEN.set("modern"));
        context.waitTicks(2);
        BufferedImage gizmo = center(shot("screen", "debug-modern-again"));
        context.getInput().pressKey(InputConstants.KEY_F3);
        context.runOnClient(client -> Setting.DEBUG_SCREEN.set("modern"));
        context.waitTicks(2);
        atMost("1.7 debug screen has no boxes", modern / 2, flat);
        atLeast("1.8 axes differ from modern's", 10, changed(gizmo, axes));
        atLeast("1.7 crosshair differs from modern's axes", 10, changed(gizmo, oldCross));
    }

    // headless frames draw no gizmos, so this counts what the hitbox code emits
    private void hitboxes() {
        server("summon pig 0.5 100 3.5 {NoAI:1b,Rotation:[90f,0f]}");
        context.waitTicks(5);
        Map<String, Integer> modern = hitboxShapes("modern");
        Map<String, Integer> old = hitboxShapes("1.8");
        Map<String, Integer> oldest = hitboxShapes("1.7");
        context.runOnClient(client -> Setting.HITBOXES.set("modern"));
        server("kill @e[type=pig]");
        equal("modern feet point", 1, modern.getOrDefault("PointGizmo", 0));
        atLeast("modern view arrow", 1, modern.getOrDefault("ArrowGizmo", 0));
        equal("1.8 box and eye line", 2, old.getOrDefault("CuboidGizmo", 0));
        equal("1.8 plain look line", 1, old.getOrDefault("LineGizmo", 0));
        equal("1.8 has no feet point", 0, old.getOrDefault("PointGizmo", 0));
        equal("1.8 has no arrows", 0, old.getOrDefault("ArrowGizmo", 0));
        equal("1.7 shapes", Map.of("CuboidGizmo", 1), oldest);
    }

    private Map<String, Integer> hitboxShapes(String look) {
        return context.computeOnClient(client -> {
            Setting.HITBOXES.set(look);
            Entity pig = client.level.getEntities((Entity) null, client.player.getBoundingBox().inflate(8), e -> e instanceof Pig).getFirst();
            SimpleGizmoCollector collector = new SimpleGizmoCollector();
            try (Gizmos.TemporaryCollection scope = Gizmos.withCollector(collector)) {
                Method show = EntityHitboxDebugRenderer.class.getDeclaredMethod("showHitboxes", Entity.class, float.class, boolean.class);
                show.setAccessible(true);
                show.invoke(new EntityHitboxDebugRenderer(client), pig, 1f, false);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException(e);
            }
            Map<String, Integer> shapes = new TreeMap<>();
            for (SimpleGizmoCollector.GizmoInstance gizmo : collector.drainGizmos()) shapes.merge(gizmo.gizmo().getClass().getSimpleName(), 1, Integer::sum);
            return shapes;
        });
    }

    private void slots() {
        server("gamemode survival @a");
        server("item replace entity @a hotbar.0 with diamond_sword");
        context.waitTicks(5);
        context.setScreen(() -> new InventoryScreen(Minecraft.getInstance().player));
        context.waitForScreen(InventoryScreen.class);
        double[] at = context.computeOnClient(client -> {
            Slot slot = client.player.inventoryMenu.slots.get(36);
            ContainerSpotAccessor spot = (ContainerSpotAccessor) screen(client);
            double scale = (double) client.getWindow().getScreenWidth() / client.getWindow().getGuiScaledWidth();
            return new double[] {(spot.cuttlefish$left() + slot.x + 8) * scale, (spot.cuttlefish$top() + slot.y + 8) * scale};
        });
        context.getInput().setCursorPos(at[0], at[1]);
        context.waitTicks(3);
        BufferedImage modern = shot("screen", "slot-modern");
        context.runOnClient(client -> Setting.SLOT_HOVER.set("1.8"));
        context.waitTicks(2);
        BufferedImage hover = shot("screen", "slot-1.8");
        atLeast("1.8 slot hover", 50, changed(modern, hover));
        context.runOnClient(client -> Setting.TOOLTIPS.set("1.8"));
        context.waitTicks(2);
        atLeast("1.8 tooltip", 20, changed(hover, shot("screen", "tooltip-1.8")));
        context.runOnClient(client -> {
            Setting.SLOT_HOVER.set("modern");
            Setting.TOOLTIPS.set("modern");
        });
        context.setScreen(() -> null);
        server("gamemode creative @a");
    }

    private void lists() {
        context.setScreen(() -> new JoinMultiplayerScreen(null));
        context.waitForScreen(JoinMultiplayerScreen.class);
        context.waitTicks(5);
        BufferedImage modern = shot("screen", "list-modern");
        context.runOnClient(client -> Setting.WIDGETS.set("1.8"));
        context.waitTicks(2);
        atLeast("1.8 list edges", 100, changed(modern, shot("screen", "list-1.8")));
        equal("1.8 short list at the top", 0.0, context.computeOnClient(ScreenLookChecks::scroll));
        context.runOnClient(client -> Setting.WIDGETS.set("1.7"));
        context.waitTicks(2);
        context.takeScreenshot("screen-list-1.7");
        atMost("1.7 centers a short list", -1, (int) Math.ceil(context.computeOnClient(ScreenLookChecks::scroll)));
        context.runOnClient(client -> Setting.WIDGETS.set("modern"));
        context.waitTicks(2);
        equal("modern short list back at the top", 0.0, context.computeOnClient(ScreenLookChecks::scroll));
        context.setScreen(() -> null);
    }

    private static double scroll(Minecraft client) {
        return screen(client).children().stream().filter(child -> child instanceof AbstractSelectionList<?>).findFirst()
                .map(list -> ((AbstractSelectionList<?>) list).scrollAmount()).orElse(Double.NaN);
    }

    private static Screen screen(Minecraft client) {
        //? if >=26.1 {
        return client.gui.screen();
        //?} else {
        /*return client.screen;
        *///?}
    }

    private static BufferedImage center(BufferedImage all) {
        return all.getSubimage(all.getWidth() / 2 - 30, all.getHeight() / 2 - 30, 60, 60);
    }

    private static boolean modIcon;

    private void menus() {
        // a mod's icon beside Options, added the way OneConfig adds its own, and Mod Menu's full button
        context.runOnClient(client -> {
            ScreenEvents.AFTER_INIT.register((c, screen, width, height) -> {
                if (!modIcon || !(screen instanceof PauseScreen)) return;
                SpriteIconButton icon = SpriteIconButton.builder(Component.literal("mod"), b -> { }, true)
                        .sprite(Identifier.withDefaultNamespace("icon/language"), 16, 16).build();
                Button mods = Button.builder(Component.translatable("modmenu.title").append(" (3)"), b -> { }).width(98).build();
                //? if >=26.1 {
                Screens.getWidgets(screen).add(icon);
                Screens.getWidgets(screen).add(mods);
                //?} else {
                /*Screens.getButtons(screen).add(icon);
                Screens.getButtons(screen).add(mods);
                *///?}
            });
            modIcon = true;
            Setting.MENU_BUTTONS.set("1.8");
        });
        context.setScreen(() -> new PauseScreen(true));
        context.waitTicks(2);
        shot("screen", "pause-1.8");
        int[] pause = context.computeOnClient(client -> {
            Screen screen = ScreenChecks.screen(client);
            int back = shown(screen).stream().filter(b -> b.getMessage().getString().equals(Component.translatable("menu.returnToGame").getString()))
                    .mapToInt(AbstractWidget::getY).findFirst().orElse(-1);
            AbstractWidget mods = shown(screen).stream().filter(b -> b.getMessage().getContents() instanceof TranslatableContents t && t.getKey().equals("modmenu.title")).findFirst().orElseThrow();
            return new int[]{shown(screen).size(), back, screen.height / 4 + 8, mods.getY(), mods.getWidth()};
        });
        // back, advancements, statistics, Mod Menu's, options, the world's or LAN, quit
        equal("pause buttons", 7, pause[0]);
        equal("Mods in the empty row", pause[2] + 48, pause[3]);
        equal("Mods full width", 200, pause[4]);
        modIcon = false;
        equal("back to game row", pause[2], pause[1]);

        context.runOnClient(client -> Setting.PANORAMA.set("1.8"));
        context.setScreen(TitleScreen::new);
        context.waitTicks(5);
        shot("screen", "title-1.8");
        // singleplayer, multiplayer, realms, options, quit, the globe, the copyright line
        equal("title buttons", 7, context.computeOnClient(client -> shown(ScreenChecks.screen(client)).size()));
        context.runOnClient(client -> Setting.PANORAMA.set("modern"));
        context.waitTicks(2);
        shot("screen", "title-modern-panorama");
        context.runOnClient(client -> Setting.MENU_BUTTONS.set("modern"));
        context.setScreen(() -> null);
        context.waitTicks(2);
    }

    private static java.util.List<AbstractWidget> shown(Screen screen) {
        return screen.children().stream().filter(c -> c instanceof AbstractWidget b && b.isActive()).map(AbstractWidget.class::cast).toList();
    }

    private void escape() {
        context.runOnClient(client -> Setting.ESCAPE.set("true"));
        context.setScreen(() -> new io.github.term4.cuttlefish.screen.SettingsScreen(new PauseScreen(true), Setting.Group.WORLD));
        context.waitTicks(2);
        context.getInput().pressKey(InputConstants.KEY_ESCAPE);
        context.waitTicks(2);
        equal("1.8 escape leaves every menu", true, context.computeOnClient(client -> ScreenChecks.screen(client) == null));
        context.runOnClient(client -> Setting.ESCAPE.set("false"));
        context.setScreen(() -> new io.github.term4.cuttlefish.screen.SettingsScreen(new PauseScreen(true), Setting.Group.WORLD));
        context.waitTicks(2);
        context.getInput().pressKey(InputConstants.KEY_ESCAPE);
        context.waitTicks(2);
        equal("modern escape goes back", true, context.computeOnClient(client -> ScreenChecks.screen(client) instanceof PauseScreen));
        context.setScreen(() -> null);
    }
}
