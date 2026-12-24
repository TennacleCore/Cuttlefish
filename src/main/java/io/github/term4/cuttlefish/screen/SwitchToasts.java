package io.github.term4.cuttlefish.screen;

import io.github.term4.cuttlefish.Setting;
import io.github.term4.cuttlefish.profile.Profiles;
import net.minecraft.client.Minecraft;
import io.github.term4.cuttlefish.screen.ui.Toast;
import net.minecraft.client.gui.components.toasts.ToastManager;
import net.minecraft.network.chat.Component;

/** Says when a game switches the profile, and when leaving it switches back. */
public final class SwitchToasts {

    private static final Object ID = new Object();

    private SwitchToasts() {}

    public static void register() {
        Profiles.onSwitch(game -> {
            if (!Setting.SWITCH_TOASTS.on()) return;
            Component line = game.isEmpty() ? Texts.text("toast.switched.back") : Component.translatable(Texts.key("toast.switched.for"), game);
            Toast.show(toasts(), ID, Component.translatable(Texts.key("toast.switched"), Texts.base(Profiles.base())), line);
        });
    }

    public static boolean shown() { return Toast.showing(toasts(), ID); }

    public static ToastManager toasts() {
        //? if >=26.2 {
        return Minecraft.getInstance().gui.toastManager();
        //?} else {
        /*return Minecraft.getInstance().getToastManager();
        *///?}
    }
}
