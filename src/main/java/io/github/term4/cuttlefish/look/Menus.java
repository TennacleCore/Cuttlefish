package io.github.term4.cuttlefish.look;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.term4.cuttlefish.Setting;
import io.github.term4.cuttlefish.screen.SettingsScreen;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.client.gui.screens.AlertScreen;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.contents.TranslatableContents;

import java.util.List;
import java.util.Set;

/** 1.8's title and pause buttons, and its Escape: out of every menu at once. */
public final class Menus {

    private Menus() {}

    public static void register() {
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (Setting.MENU_BUTTONS.value().equals("1.8")) {
                if (screen instanceof TitleScreen) title(widgets(screen), width, height);
                if (screen instanceof PauseScreen) pause(widgets(screen), width, height);
            }
            ScreenKeyboardEvents.afterKeyPress(screen).register((left, key) -> {
                if (key.key() == InputConstants.KEY_ESCAPE && Setting.ESCAPE.value().equals("1.8")) leave(left);
            });
        });
    }

    private static final Set<String> MODERN = Set.of("menu.sendFeedback", "menu.reportBugs", "menu.feedback", "menu.playerReporting",
            "menu.other_players", "options.accessibility");
    private static final Set<String> QUIT = Set.of("menu.returnToMenu", "menu.disconnect", "menu.quit");
    private static final Set<String> BESIDE_OPTIONS = Set.of("menu.shareToLan", "options.worldOptions.button", "menu.multiplayerOptions.button");

    // GuiMainMenu: rows 24 apart from a quarter down plus 48, options and quit 12 further, the globe left of options
    private static void title(List<AbstractWidget> buttons, int width, int height) {
        int top = height / 4 + 48, mid = width / 2;
        for (AbstractWidget b : buttons) {
            String key = key(b);
            if (extra(b, key)) hide(b);
            else if ("menu.singleplayer".equals(key)) place(b, mid - 100, top, 200);
            else if ("menu.multiplayer".equals(key)) place(b, mid - 100, top + 24, 200);
            else if ("menu.online".equals(key)) place(b, mid - 100, top + 48, 200);
            else if ("menu.options".equals(key)) place(b, mid - 100, top + 84, 98);
            else if ("menu.quit".equals(key)) place(b, mid + 2, top + 84, 98);
            else if ("options.language".equals(key)) b.setPosition(mid - 124, top + 84);
        }
    }

    // GuiIngameMenu: a row left empty between the stats and the options
    private static void pause(List<AbstractWidget> buttons, int width, int height) {
        int top = height / 4 + 8, mid = width / 2;
        for (AbstractWidget b : buttons) {
            String key = key(b);
            if (extra(b, key)) hide(b);
            else if ("menu.returnToGame".equals(key)) place(b, mid - 100, top, 200);
            else if ("gui.advancements".equals(key)) place(b, mid - 100, top + 24, 98);
            else if ("gui.stats".equals(key)) place(b, mid + 2, top + 24, 98);
            else if ("menu.options".equals(key)) place(b, mid - 100, top + 72, 98);
            else if (BESIDE_OPTIONS.contains(key)) place(b, mid + 2, top + 72, 98);
            else if (QUIT.contains(key)) place(b, mid - 100, top + 96, 200);
        }
    }

    // an icon with no 1.8 match: friends, social interactions; the globe and the quit button are icons too in 26.4
    private static boolean extra(AbstractWidget b, String key) {
        if (MODERN.contains(key)) return true;
        return b instanceof SpriteIconButton && !"options.language".equals(key) && !QUIT.contains(key);
    }

    private static void place(AbstractWidget b, int x, int y, int width) {
        b.setPosition(x, y);
        b.setWidth(width);
    }

    // the screen already went back a page, saving what it saves; a question it asks stays
    private static void leave(Screen left) {
        Minecraft client = Minecraft.getInstance();
        //? if >=26.1 {
        Screen now = client.gui.screen();
        //?} else {
        /*Screen now = client.screen;
        *///?}
        if (now == null || now == left || now instanceof TitleScreen || now instanceof ConfirmScreen || now instanceof AlertScreen) return;
        SettingsScreen.open(null);
    }

    // removing through Fabric's list takes the wrong widgets out
    private static void hide(AbstractWidget button) {
        //? if >=26.4 {
        button.setVisible(false);
        //?} else {
        /*button.visible = false;
        *///?}
        button.active = false;
    }

    private static List<AbstractWidget> widgets(Screen screen) {
        //? if >=26.1 {
        return Screens.getWidgets(screen);
        //?} else {
        /*return Screens.getButtons(screen);
        *///?}
    }

    private static String key(AbstractWidget button) {
        return button.getMessage().getContents() instanceof TranslatableContents t ? t.getKey() : "";
    }
}
