package io.github.term4.cuttlefish;

import io.github.term4.cuttlefish.legacy.FullscreenHold;
import io.github.term4.cuttlefish.api.CuttlefishApi;
import io.github.term4.cuttlefish.link.Link;
import io.github.term4.cuttlefish.look.Fog;
import io.github.term4.cuttlefish.look.Grass;
import io.github.term4.cuttlefish.look.Light;
import io.github.term4.cuttlefish.look.Menus;
import io.github.term4.cuttlefish.look.Rotations;
import io.github.term4.cuttlefish.profile.Profiles;
import io.github.term4.cuttlefish.screen.SettingsKey;
import io.github.term4.cuttlefish.screen.SwitchToasts;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;

public final class Cuttlefish implements ClientModInitializer {

    public static final String ID = "cuttlefish", NAME = "Cuttlefish";
    public static final Logger LOGGER = LoggerFactory.getLogger("Cuttlefish");

    @Override
    public void onInitializeClient() {
        Setting.load();
        Profiles.settle();
        Link.init();
        CuttlefishCommand.register();
        SettingsKey.register();
        Fog.register();
        Light.register();
        Rotations.register();
        Grass.register();
        Menus.register();
        CuttlefishApi.register();
        SwitchToasts.register();
        FullscreenHold.register();
    }

    private static volatile @Nullable Path config;

    /** {@code config/}, or a test's own folder. */
    public static Path config() {
        Path dir = config;
        return dir != null ? dir : FabricLoader.getInstance().getConfigDir();
    }

    public static void config(@Nullable Path dir) { config = dir; }

    public static String version() {
        return FabricLoader.getInstance().getModContainer(ID).orElseThrow().getMetadata().getVersion().getFriendlyString();
    }
}
