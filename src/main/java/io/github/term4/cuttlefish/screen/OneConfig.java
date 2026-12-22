package io.github.term4.cuttlefish.screen;

import io.github.term4.cuttlefish.Setting;
import org.polyfrost.oneconfig.api.config.v1.Config;
import org.polyfrost.oneconfig.api.config.v1.ConfigEntrypoint;
import org.polyfrost.oneconfig.api.config.v1.Property;
import org.polyfrost.oneconfig.api.config.v1.Tree;
import org.polyfrost.oneconfig.api.config.v1.TreeBuilders;

import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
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
        private final Map<Setting, Property<Float>> numbers = new EnumMap<>(Setting.class);

        Page() {
            super("cuttlefish.json", "Cuttlefish", Category.COMBAT);
            Setting.watch(setting -> {
                Property<Integer> property = shown.get(setting);
                if (property != null) property.setAsSilently(index(setting));
                Property<Float> number = numbers.get(setting);
                if (number != null) number.setAsSilently((float) setting.number());
            });
        }

        @Override
        protected Tree makeTree() {
            Tree tree = Tree.tree("cuttlefish");
            for (Setting setting : Setting.values()) {
                String title = Texts.english(setting.id());
                String hint = Texts.english(setting.id() + ".hint");
                String group = Texts.english("group." + setting.group().name().toLowerCase(Locale.ROOT));
                Setting.Range range = setting.range();
                if (range != null) {
                    Property<Float> number = TreeBuilders.slider(tree, setting.id(), title, (float) setting.number(),
                            (float) range.min(), (float) range.max(), (float) range.step(), "", hint, group, "");
                    number.addCallback(value -> {
                        setting.set(String.valueOf(value));
                        return false;
                    });
                    numbers.put(setting, number);
                    continue;
                }
                List<String> names = setting.options().stream().map(Texts::englishValue).toList();
                Property<Integer> property = TreeBuilders.dropdown(tree, setting.id(), title, 0, names, Map.of(), hint, group, "");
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
            numbers.forEach((setting, property) -> property.setAsSilently((float) setting.number()));
        }

        private static int index(Setting setting) { return setting.options().indexOf(setting.value()); }
    }
}
