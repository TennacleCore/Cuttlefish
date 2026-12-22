package io.github.term4.cuttlefish;

import io.github.term4.cuttlefish.link.Link;
import io.github.term4.cuttlefish.look.Fog;
import io.github.term4.cuttlefish.look.Grass;
import io.github.term4.cuttlefish.look.Light;
import io.github.term4.cuttlefish.look.Menus;
import io.github.term4.cuttlefish.look.Rotations;
import io.github.term4.cuttlefish.screen.SettingsKey;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Cuttlefish implements ClientModInitializer {

    public static final String ID = "cuttlefish";
    public static final Logger LOGGER = LoggerFactory.getLogger("Cuttlefish");

    @Override
    public void onInitializeClient() {
        Setting.load();
        Link.init();
        CuttlefishCommand.register();
        SettingsKey.register();
        Fog.register();
        Light.register();
        Rotations.register();
        Grass.register();
        Menus.register();
    }

    public static String version() {
        return FabricLoader.getInstance().getModContainer(ID).orElseThrow().getMetadata().getVersion().getFriendlyString();
    }
}
