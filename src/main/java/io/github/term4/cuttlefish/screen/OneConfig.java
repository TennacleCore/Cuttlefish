package io.github.term4.cuttlefish.screen;

import kotlin.Unit;
import net.minecraft.client.gui.screens.Screen;
import org.polyfrost.oneconfig.api.config.v1.Config;
import org.polyfrost.oneconfig.api.config.v1.ConfigEntrypoint;
import org.polyfrost.oneconfig.api.config.v1.Tree;
import org.polyfrost.oneconfig.api.config.v1.TreeBuilders;

import java.util.function.Supplier;

/** Only loaded by OneConfig. Its page only opens ours, so every entry point shows the same screens. */
public final class OneConfig implements ConfigEntrypoint {

    @Override
    public void registerConfigs(Context context) {
        context.register(new Page());
        context.originalScreen(() -> SettingsScreen.open(Screens.settings(null)));
    }

    private static final class Page extends Config {

        Page() { super("cuttlefish.json", "Cuttlefish", Category.COMBAT); }

        @Override
        protected Tree makeTree() {
            Tree tree = Tree.tree("cuttlefish");
            String page = "Cuttlefish", part = Texts.english("settings");
            button(tree, "open_settings", Texts.english("customize.open"), page, part, () -> Screens.settings(null));
            button(tree, "open_profiles", Texts.english("profiles.open"), page, part, () -> new ProfilesScreen(null));
            button(tree, "open_rules", Texts.english("rules.open"), page, part, () -> new RulesScreen(null));
            return tree;
        }

        private static void button(Tree tree, String id, String title, String page, String part, Supplier<Screen> screen) {
            TreeBuilders.button(tree, id, title, Texts.english("oneconfig.open"), "", page, part, () -> {
                SettingsScreen.open(screen.get());
                return Unit.INSTANCE;
            });
        }
    }
}
