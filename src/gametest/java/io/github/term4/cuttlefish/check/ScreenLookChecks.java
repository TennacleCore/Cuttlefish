package io.github.term4.cuttlefish.check;

import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.Entity;
import net.minecraft.gizmos.SimpleGizmoCollector;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.client.renderer.debug.EntityHitboxDebugRenderer;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.lang.reflect.Method;
import io.github.term4.cuttlefish.Setting;
import io.github.term4.cuttlefish.mixin.look.ContainerSpotAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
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
        server("fill -3 99 -3 3 99 6 stone");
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
        commandHints();
    }

    private void commandHints() {
        context.runOnClient(client -> Setting.COMMAND_HINTS.set("modern"));
        BufferedImage modern = typed("modern");
        context.runOnClient(client -> Setting.COMMAND_HINTS.set("1.8"));
        BufferedImage legacy = typed("1.8");
        atLeast("1.8 shows no list of matches", 200, changed(modern, legacy));
        context.getInput().pressKey(InputConstants.KEY_TAB);
        context.waitTicks(2);
        String filled = context.computeOnClient(client -> chatInput(client).getValue());
        equal("1.8 Tab fills in a match: " + filled, true, filled.startsWith("/t") && filled.length() > 2);
        context.getInput().pressKey(InputConstants.KEY_ESCAPE);
        context.waitTicks(2);
        equal("one Escape closes 1.8's chat", true, context.computeOnClient(client -> ScreenChecks.screen(client) == null));
        context.runOnClient(client -> Setting.COMMAND_HINTS.set("modern"));
    }

    private BufferedImage typed(String look) {
        context.setScreen(() -> null);
        press(o -> o.keyChat);
        context.waitTicks(2);
        context.getInput().typeChars("/t");
        context.waitTicks(5);
        return shot("screen", "command-hints-" + look);
    }

    private static net.minecraft.client.gui.components.EditBox chatInput(Minecraft client) {
        return ScreenChecks.screen(client).children().stream().filter(net.minecraft.client.gui.components.EditBox.class::isInstance)
                .map(net.minecraft.client.gui.components.EditBox.class::cast).findFirst().orElseThrow();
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
        BufferedImage modernShot = shot("screen", "debug-modern");
        int modern = changed(off, modernShot);
        context.runOnClient(client -> Setting.DEBUG_SCREEN.set("1.7"));
        context.waitTicks(2);
        BufferedImage oldCross = center(shot("screen", "debug-1.7-crosshair"));
        BufferedImage flatShot = shot("screen", "debug-1.7");
        int flat = changed(off, flatShot);
        context.runOnClient(client -> Setting.DEBUG_SCREEN.set("1.8"));
        context.waitTicks(2);
        BufferedImage legacy = shot("screen", "debug-1.8");
        BufferedImage axes = center(legacy);
        context.runOnClient(client -> Setting.DEBUG_SCREEN.set("modern"));
        context.waitTicks(2);
        BufferedImage modernAgain = shot("screen", "debug-modern-again");
        BufferedImage gizmo = center(modernAgain);
        context.getInput().pressKey(InputConstants.KEY_F3);
        context.runOnClient(client -> Setting.DEBUG_SCREEN.set("modern"));
        context.waitTicks(2);
        atMost("1.7 debug screen has no boxes", modern / 2, flat);
        atLeast("1.8 axes differ from modern's", 10, changed(gizmo, axes));
        atLeast("1.8 lines differ from modern's", 2 * changed(modernShot, modernAgain) + 1000, changed(modernShot, legacy));
        atLeast("1.7 lines differ from 1.8's", 2 * changed(modernShot, modernAgain) + 1000, changed(flatShot, legacy));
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

    private static volatile int modIcon;

    private void menus() {
        // OneConfig's button beside Options and Mod Menu's full button; then a server's custom options; then three of a client's own
        context.runOnClient(client -> {
            ScreenEvents.AFTER_INIT.register((c, screen, width, height) -> {
                if (modIcon == 0 || !(screen instanceof PauseScreen)) return;
                List<AbstractWidget> added = modIcon == 1
                        ? List.of(new OneConfigIcon(), Button.builder(Component.translatable("modmenu.title").append(" (3)"), b -> { }).width(98).build())
                        : modIcon == 2 ? List.of(Button.builder(Component.literal("Tennacle Options"), b -> { }).width(98).build())
                        : List.of(Button.builder(Component.literal("A"), b -> { }).build(), Button.builder(Component.literal("B"), b -> { }).build(),
                                Button.builder(Component.literal("C"), b -> { }).build());
                //? if >=26.1 {
                Screens.getWidgets(screen).addAll(added);
                //?} else {
                /*Screens.getButtons(screen).addAll(added);
                *///?}
            });
            modIcon = 1;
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
        equal("back to game row", pause[2], pause[1]);
        modIcon = 2;
        context.setScreen(() -> new PauseScreen(true));
        context.waitTicks(2);
        shot("screen", "pause-1.8-custom-options");
        equal("custom options in the empty row", (pause[2] + 48) + " 200", context.computeOnClient(client -> shown(ScreenChecks.screen(client)).stream()
                .filter(b -> b.getMessage().getString().equals("Tennacle Options")).map(b -> b.getY() + " " + b.getWidth()).findFirst().orElse("none")));
        modIcon = 3;
        context.setScreen(() -> new PauseScreen(true));
        context.waitTicks(2);
        shot("screen", "pause-1.8-other-client");
        equal("too many to place leaves the layout alone", true, context.computeOnClient(client ->
                shown(ScreenChecks.screen(client)).stream().anyMatch(b -> b.getMessage().getContents() instanceof TranslatableContents t && MODERN_PAUSE.contains(t.getKey()))));
        modIcon = 0;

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

    private static final java.util.Set<String> MODERN_PAUSE = java.util.Set.of("menu.sendFeedback", "menu.reportBugs", "menu.feedback", "menu.playerReporting");

    private static final class OneConfigIcon extends Button.Plain {
        OneConfigIcon() { super(0, 0, 20, 20, Component.literal("oc"), b -> { }, DEFAULT_NARRATION); }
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
