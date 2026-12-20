package io.github.term4.cuttlefish.screen;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screens.Screen;
import org.jspecify.annotations.Nullable;

/** Cuttlefish's settings in YACL when it's installed, else our own screen. */
public final class Screens {

    private Screens() {}

    public static Screen settings(@Nullable Screen before) {
        return FabricLoader.getInstance().isModLoaded("yet_another_config_lib_v3") ? Yacl.screen(before) : new SettingsScreen(before);
    }
}
