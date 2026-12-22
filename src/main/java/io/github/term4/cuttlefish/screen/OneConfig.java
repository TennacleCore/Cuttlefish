package io.github.term4.cuttlefish.screen;

import io.github.term4.cuttlefish.Setting;
import io.github.term4.cuttlefish.profile.ProfileCode;
import io.github.term4.cuttlefish.profile.Profiles;
import kotlin.Unit;
import net.minecraft.client.Minecraft;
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
        private final Map<Setting, Property<Boolean>> switches = new EnumMap<>(Setting.class);

        Page() {
            super("cuttlefish.json", "Cuttlefish", Category.COMBAT);
            Setting.watch(setting -> {
                Property<Integer> property = shown.get(setting);
                if (property != null) property.setAsSilently(index(setting));
                Property<Float> number = numbers.get(setting);
                if (number != null) number.setAsSilently((float) setting.number());
                Property<Boolean> on = switches.get(setting);
                if (on != null) on.setAsSilently(setting.on());
            });
        }

        @Override
        protected Tree makeTree() {
            Tree tree = Tree.tree("cuttlefish");
            profiles(tree);
            for (Setting setting : Setting.values()) {
                String title = Texts.english(setting.id());
                String hint = Texts.english(setting.id() + ".hint");
                String group = Texts.english("group." + setting.group().name().toLowerCase(Locale.ROOT));
                Setting.Range range = setting.range();
                if (range != null) {
                    Property<Float> number = TreeBuilders.slider(tree, setting.id(), title, (float) setting.number(),
                            (float) range.min(), (float) range.max(), (float) range.step(), "", hint, group, Texts.english("oneconfig.numbers"));
                    number.addCallback(value -> {
                        setting.set(String.valueOf(value));
                        return false;
                    });
                    numbers.put(setting, number);
                    continue;
                }
                if (setting.options().equals(List.of("true", "false")) || setting.options().equals(List.of("false", "true"))) {
                    Property<Boolean> on = toggle(tree, setting.id(), title, setting.on(), hint, group, Texts.english("oneconfig.switches"));
                    on.addCallback(value -> {
                        setting.set(String.valueOf(value));
                        return false;
                    });
                    switches.put(setting, on);
                    continue;
                }
                List<String> names = setting.options().stream().map(Texts::englishValue).toList();
                Property<Integer> property = TreeBuilders.dropdown(tree, setting.id(), title, 0, names, Map.of(), hint, group, Texts.english("oneconfig.versions"));
                property.addCallback(index -> {
                    setting.set(setting.options().get(index));
                    return false;
                });
                shown.put(setting, property);
            }
            button(tree, "open_rules", Texts.english("rules.open"), Texts.english("oneconfig.open"), Texts.english("group.mechanics"), Texts.english("rules.tab"),
                    () -> SettingsScreen.open(new RulesScreen(null)));
            return tree;
        }

        private static void profiles(Tree tree) {
            String page = Texts.english("profiles.tab"), presets = Texts.english("profiles.eras"), share = Texts.english("profiles.share");
            for (String era : Profiles.ERAS)
                button(tree, "era_" + era.replace('.', '_'), Texts.english("profiles.era." + era), Texts.english("oneconfig.use"), page, presets, () -> Setting.apply(Profiles.era(era)));
            button(tree, "copy_code", Texts.english("profiles.copy"), Texts.english("oneconfig.copy"), page, share,
                    () -> Minecraft.getInstance().keyboardHandler.setClipboard(ProfileCode.encode(Profiles.changed())));
            button(tree, "paste_code", Texts.english("profiles.paste"), Texts.english("oneconfig.paste"), page, share, () -> {
                Map<String, String> looks = ProfileCode.decode(Minecraft.getInstance().keyboardHandler.getClipboard());
                if (looks != null) Setting.apply(looks);
            });
            String more = Texts.english("oneconfig.more");
            button(tree, "open_profiles", Texts.english("oneconfig.profiles"), Texts.english("oneconfig.open"), page, more, () -> SettingsScreen.open(new ProfilesScreen(null)));
        }

        // Kotlin's name for it is a Java keyword
        @SuppressWarnings("unchecked")
        private static Property<Boolean> toggle(Tree tree, String id, String title, boolean on, String hint, String page, String part) {
            try {
                return (Property<Boolean>) TreeBuilders.class.getMethod("switch", Tree.class, String.class, String.class, boolean.class, String.class, String.class, String.class)
                        .invoke(null, tree, id, title, on, hint, page, part);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException(e);
            }
        }

        private static void button(Tree tree, String id, String title, String text, String page, String part, Runnable action) {
            TreeBuilders.button(tree, id, title, text, "", page, part, () -> {
                action.run();
                return Unit.INSTANCE;
            });
        }

        @Override
        protected void onInitialized(Tree tree) {
            shown.forEach((setting, property) -> property.setAsSilently(index(setting)));
            numbers.forEach((setting, property) -> property.setAsSilently((float) setting.number()));
            switches.forEach((setting, property) -> property.setAsSilently(setting.on()));
        }

        private static int index(Setting setting) { return setting.options().indexOf(setting.value()); }
    }
}
