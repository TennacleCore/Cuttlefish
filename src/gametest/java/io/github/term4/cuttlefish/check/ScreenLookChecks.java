package io.github.term4.cuttlefish.check;

import io.github.term4.cuttlefish.Setting;
import io.github.term4.cuttlefish.mixin.look.ContainerSpotAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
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

    private void menus() {
        context.runOnClient(client -> Setting.MENU_BUTTONS.set("1.8"));
        context.setScreen(() -> new PauseScreen(true));
        context.waitTicks(2);
        shot("screen", "pause-1.8");
        int[] pause = context.computeOnClient(client -> {
            Screen screen = ScreenChecks.screen(client);
            int back = shown(screen).stream().filter(b -> b.getMessage().getString().equals(Component.translatable("menu.returnToGame").getString()))
                    .mapToInt(AbstractWidget::getY).findFirst().orElse(-1);
            return new int[]{shown(screen).size(), back, screen.height / 4 + 8};
        });
        // back, advancements, statistics, options, the world's or LAN, quit
        equal("pause buttons", 6, pause[0]);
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
        context.runOnClient(client -> Setting.ESCAPE.set("1.8"));
        context.setScreen(() -> new io.github.term4.cuttlefish.screen.SettingsScreen(new PauseScreen(true), Setting.Group.WORLD));
        context.waitTicks(2);
        context.getInput().pressKey(InputConstants.KEY_ESCAPE);
        context.waitTicks(2);
        equal("1.8 escape leaves every menu", true, context.computeOnClient(client -> ScreenChecks.screen(client) == null));
        context.runOnClient(client -> Setting.ESCAPE.set("modern"));
        context.setScreen(() -> new io.github.term4.cuttlefish.screen.SettingsScreen(new PauseScreen(true), Setting.Group.WORLD));
        context.waitTicks(2);
        context.getInput().pressKey(InputConstants.KEY_ESCAPE);
        context.waitTicks(2);
        equal("modern escape goes back", true, context.computeOnClient(client -> ScreenChecks.screen(client) instanceof PauseScreen));
        context.setScreen(() -> null);
    }
}
