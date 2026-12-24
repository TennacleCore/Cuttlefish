package io.github.term4.cuttlefish.screen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.jspecify.annotations.Nullable;

import java.util.function.Supplier;

/** What every entry point opens. */
public final class Screens {

    private Screens() {}

    public static Screen settings(@Nullable Screen before) { return new SettingsScreen(before); }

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
