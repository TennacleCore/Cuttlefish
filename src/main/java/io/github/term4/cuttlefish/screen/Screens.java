package io.github.term4.cuttlefish.screen;

import net.minecraft.client.gui.screens.Screen;
import org.jspecify.annotations.Nullable;

/** What every entry point opens. */
public final class Screens {

    private Screens() {}

    public static Screen settings(@Nullable Screen before) { return new SettingsScreen(before); }
}
