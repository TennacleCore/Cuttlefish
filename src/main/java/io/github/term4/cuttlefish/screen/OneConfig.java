package io.github.term4.cuttlefish.screen;

import io.github.term4.cuttlefish.Setting;
import org.polyfrost.oneconfig.api.config.v1.Config;
import org.polyfrost.oneconfig.api.config.v1.ConfigEntrypoint;
import org.polyfrost.oneconfig.api.config.v1.Property;
import org.polyfrost.oneconfig.api.config.v1.Tree;
import org.polyfrost.oneconfig.api.config.v1.TreeBuilders;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Only loaded by OneConfig. Our own file stays the record; OneConfig shows and sets it. */
public final class OneConfig implements ConfigEntrypoint {

    @Override
    public void registerConfigs(Context context) {
        context.register(new Page());
        context.originalScreen(() -> SettingsScreen.open(new SettingsScreen(null)));
    }

    private static final class Page extends Config {

        private final Map<Setting, Property<Integer>> shown = new EnumMap<>(Setting.class);

        Page() {
            super("cuttlefish.json", "Cuttlefish", Category.COMBAT);
            Setting.watch(setting -> {
                Property<Integer> property = shown.get(setting);
                if (property != null) property.setAsSilently(index(setting));
            });
        }

        @Override
        protected Tree makeTree() {
            Tree tree = Tree.tree("cuttlefish");
            for (Setting setting : Setting.values()) {
                String title = Texts.english(setting.id());
                String hint = Texts.english(setting.id() + ".hint");
                List<String> names = setting.options().stream().map(Texts::englishValue).toList();
                Property<Integer> property = TreeBuilders.dropdown(tree, setting.id(), title, 0, names, Map.of(), hint);
                property.addCallback(index -> {
                    setting.set(setting.options().get(index));
                    return false;
                });
                shown.put(setting, property);
            }
            return tree;
        }

        @Override
        protected void onInitialized(Tree tree) {
            shown.forEach((setting, property) -> property.setAsSilently(index(setting)));
        }

        private static int index(Setting setting) { return setting.options().indexOf(setting.value()); }
    }
}
