package io.github.term4.cuttlefish.look;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.term4.cuttlefish.Cuttlefish;
import io.github.term4.cuttlefish.Setting;
import io.github.term4.cuttlefish.screen.SettingsScreen;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.fabricmc.fabric.api.event.Event;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.PlainTextButton;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.client.gui.screens.AlertScreen;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.Identifier;


import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

/** 1.8's title and pause buttons, and its Escape: out of every menu at once. */
public final class Menus {

    private Menus() {}

    public static void register() {
        // after other mods' buttons, OneConfig's among them
        ScreenEvents.AFTER_INIT.addPhaseOrdering(Event.DEFAULT_PHASE, LATE);
        ScreenEvents.AFTER_INIT.register(LATE, (client, screen, width, height) -> {
            if (Setting.MENU_BUTTONS.value().equals("1.8") && (screen instanceof TitleScreen || screen instanceof PauseScreen)) {
                List<AbstractWidget> buttons = widgets(screen);
                List<AbstractWidget> spare = screen instanceof PauseScreen ? spare(buttons) : List.of();
                List<AbstractWidget> foreign = buttons.stream().filter(b -> unknown(b) && !spare.contains(b)).toList();
                if (!foreign.isEmpty() || spare.size() > 2) {
                    if (REPORTED.add(screen.getClass())) Cuttlefish.LOGGER.info("Keeping {}'s own layout for {}", screen.getClass().getSimpleName(),
                            (foreign.isEmpty() ? spare : foreign).stream().map(b -> b.getClass().getName() + " \"" + b.getMessage().getString() + "\"").toList());
                    return;
                }
                if (screen instanceof TitleScreen) title(buttons, width, height);
                else pause(buttons, spare, width, height);
            }
            ScreenKeyboardEvents.afterKeyPress(screen).register((left, key) -> {
                if (key.key() == InputConstants.KEY_ESCAPE && Setting.ESCAPE.on()) leave(left);
            });
        });
    }

    private static final Identifier LATE = Identifier.fromNamespaceAndPath("cuttlefish", "late");
    private static final Set<String> MODERN = Set.of("menu.sendFeedback", "menu.reportBugs", "menu.feedback", "menu.playerReporting",
            "menu.other_players", "options.accessibility");
    private static final String MODS = "modmenu.title";
    private static final Set<String> QUIT = Set.of("menu.returnToMenu", "menu.disconnect", "menu.quit");
    private static final Set<String> BESIDE_OPTIONS = Set.of("menu.shareToLan", "options.worldOptions.button", "menu.multiplayerOptions.button");
    private static final Set<String> KNOWN = Set.of(MODS, "menu.singleplayer", "menu.multiplayer", "menu.online", "menu.options", "options.language",
            "menu.returnToGame", "gui.advancements", "gui.stats");
    private static final Set<Class<?>> REPORTED = ConcurrentHashMap.newKeySet();
    private static final Pattern ONE_CONFIG = Pattern.compile("(?i)oneconfig|polyfrost");

    // GuiMainMenu: rows 24 apart from a quarter down plus 48, options and quit 12 further, the globe left of options
    // Forge 1.8.9 halved the Realms row for its Mods button
    private static void title(List<AbstractWidget> buttons, int width, int height) {
        int top = height / 4 + 48, mid = width / 2;
        boolean realms = buttons.stream().anyMatch(b -> "menu.online".equals(key(b)));
        boolean mods = buttons.stream().anyMatch(b -> MODS.equals(key(b)) && !(b instanceof SpriteIconButton));
        for (AbstractWidget b : buttons) {
            String key = key(b);
            if (extra(b, key)) hide(b);
            else if (MODS.equals(key)) {
                if (b instanceof SpriteIconButton) b.setPosition(mid + 104, top + 84);
                else place(b, realms ? mid + 2 : mid - 100, top + 48, realms ? 98 : 200);
            }
            else if ("menu.singleplayer".equals(key)) place(b, mid - 100, top, 200);
            else if ("menu.multiplayer".equals(key)) place(b, mid - 100, top + 24, 200);
            else if ("menu.online".equals(key)) place(b, mid - 100, top + 48, mods ? 98 : 200);
            else if ("menu.options".equals(key)) place(b, mid - 100, top + 84, 98);
            else if ("menu.quit".equals(key)) place(b, mid + 2, top + 84, 98);
            else if ("options.language".equals(key)) b.setPosition(mid - 124, top + 84);
        }
    }

    // GuiIngameMenu: a row left empty between the stats and the options, Forge 1.8.9's Mod Options there
    private static void pause(List<AbstractWidget> buttons, List<AbstractWidget> spare, int width, int height) {
        int top = height / 4 + 8, mid = width / 2;
        for (int i = 0; i < spare.size(); i++) {
            if (spare.size() == 1) place(spare.get(i), mid - 100, top + 48, 200);
            else place(spare.get(i), i == 0 ? mid - 100 : mid + 2, top + 48, 98);
        }
        for (AbstractWidget b : buttons) {
            String key = key(b);
            if (extra(b, key)) hide(b);
            else if (spare.contains(b)) continue;
            else if (MODS.equals(key)) b.setPosition(mid + 104, top + 72);
            else if ("menu.returnToGame".equals(key)) place(b, mid - 100, top, 200);
            else if ("gui.advancements".equals(key)) place(b, mid - 100, top + 24, 98);
            else if ("gui.stats".equals(key)) place(b, mid + 2, top + 24, 98);
            else if ("menu.options".equals(key)) place(b, mid - 100, top + 72, 98);
            else if (BESIDE_OPTIONS.contains(key)) place(b, mid + 2, top + 72, 98);
            else if (QUIT.contains(key)) place(b, mid - 100, top + 96, 200);
        }
    }

    // modern's icons have no 1.8 match; the globe and the quit button are icons too in 26.4
    private static boolean extra(AbstractWidget b, String key) {
        if (MODERN.contains(key) || oneConfig(b)) return true;
        return b instanceof SpriteIconButton && !"options.language".equals(key) && !QUIT.contains(key) && !MODS.equals(key);
    }

    private static boolean oneConfig(AbstractWidget b) { return ONE_CONFIG.matcher(b.getClass().getName()).find(); }

    // a client or mod's own button (Lunar's) we can't place would sit under ours; vanilla's icons (Friends) are hidden instead
    private static boolean unknown(AbstractWidget b) {
        if (!(b instanceof AbstractButton) || b instanceof PlainTextButton || oneConfig(b)) return false;
        String key = key(b);
        if (KNOWN.contains(key) || MODERN.contains(key) || QUIT.contains(key) || BESIDE_OPTIONS.contains(key)) return false;
        return !(b instanceof SpriteIconButton && b.getClass().getName().startsWith("net.minecraft."));
    }

    // the empty row's buttons: Mod Menu's, then a server's custom options or any other full button
    private static List<AbstractWidget> spare(List<AbstractWidget> buttons) {
        return buttons.stream().filter(b -> !(b instanceof SpriteIconButton) && (MODS.equals(key(b)) || unknown(b)))
                .sorted(Comparator.comparing(b -> !MODS.equals(key(b)))).toList();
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
