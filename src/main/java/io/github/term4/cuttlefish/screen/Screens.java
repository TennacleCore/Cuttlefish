package io.github.term4.cuttlefish.screen;

import io.github.term4.cuttlefish.Setting;
import io.github.term4.cuttlefish.screen.ui.Frame;
import io.github.term4.cuttlefish.screen.ui.GamesPage;
import io.github.term4.cuttlefish.screen.ui.LooksPage;
import io.github.term4.cuttlefish.screen.ui.ProfilesPage;
import io.github.term4.cuttlefish.screen.ui.RulesPage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.jspecify.annotations.Nullable;

import java.util.function.Supplier;

/** What every entry point opens. */
public final class Screens {

    private Screens() {}

    public static Screen settings(@Nullable Screen before) {
        Frame.begin();
        return vanilla() ? new SettingsScreen(before) : new LooksPage(before);
    }

    public static Screen profiles(@Nullable Screen before) {
        Frame.begin();
        return vanilla() ? new ProfilesScreen(before) : new ProfilesPage(before);
    }

    public static Screen rules(@Nullable Screen before) {
        Frame.begin();
        return vanilla() ? new RulesScreen(before) : new RulesPage(before);
    }

    public static Screen games(@Nullable Screen before) {
        Frame.begin();
        return vanilla() ? new BindingsScreen(before) : new GamesPage(before);
    }

    private static boolean vanilla() { return Setting.MENU_STYLE.value().equals("vanilla"); }

    private static @Nullable Screen afterChat;

    /** Opened in place of the chat closing after this command; on the next task if nothing closes. */
    public static void afterChat(Supplier<Screen> screen) {
        afterChat = screen.get();
        Minecraft.getInstance().schedule(() -> {
            Screen left = takeAfterChat();
            if (left != null) SettingsScreen.open(left);
        });
    }

    public static @Nullable Screen takeAfterChat() {
        Screen screen = afterChat;
        afterChat = null;
        return screen;
    }
}
