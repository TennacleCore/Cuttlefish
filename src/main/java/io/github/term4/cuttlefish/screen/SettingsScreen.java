package io.github.term4.cuttlefish.screen;

import io.github.term4.cuttlefish.Setting;
import io.github.term4.cuttlefish.profile.Profiles;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;

/** The player's own settings, a page per group, and the server's rules behind a button. */
public final class SettingsScreen extends OptionsSubScreen {

    private final Setting.@Nullable Group group;

    public SettingsScreen(@Nullable Screen before) { this(before, null); }

    public SettingsScreen(@Nullable Screen before, Setting.@Nullable Group group) {
        super(before, Minecraft.getInstance().options, group == null ? Component.literal("Cuttlefish") : Texts.group(group));
        this.group = group;
    }

    public static void open(@Nullable Screen screen) {
        //? if >=26.1 {
        Minecraft.getInstance().gui.setScreen(screen);
        //?} else {
        /*Minecraft.getInstance().setScreen(screen);
        *///?}
    }

    @Override
    protected void addOptions() {
        if (group != null) {
            list.addSmall(settings(group));
            return;
        }
        list.addHeader(Texts.text("visuals"));
        List<AbstractWidget> visuals = new ArrayList<>();
        AbstractWidget profiles = page(Component.translatable(Texts.key("profiles.current"), current()), () -> new ProfilesScreen(this));
        profiles.setTooltip(Tooltip.create(Texts.text("profiles.open.hint")));
        visuals.add(profiles);
        for (Setting.Group page : Setting.Group.values()) {
            if (page != Setting.Group.MECHANICS) visuals.add(page(Texts.group(page), () -> new SettingsScreen(this, page)));
        }
        list.addSmall(visuals);
        list.addHeader(Texts.text("mechanics"));
        List<AbstractWidget> mechanics = new ArrayList<>(settings(Setting.Group.MECHANICS));
        AbstractWidget rules = page(Texts.text("rules.open"), () -> new RulesScreen(this));
        rules.active = Minecraft.getInstance().level != null;
        rules.setTooltip(Tooltip.create(Texts.text(rules.active ? "rules.open.hint" : "rules.open.offline")));
        mechanics.add(rules);
        list.addSmall(mechanics);
    }

    // a lender's, a preset, a saved one, else custom
    private static Component current() {
        if (!Profiles.lender().isEmpty()) return Component.literal(Profiles.lender());
        for (String era : Profiles.ERAS) if (Profiles.inUse(Profiles.era(era))) return Texts.text("profiles.era." + era);
        for (String name : Profiles.saved()) if (Profiles.inUse(Profiles.load(name))) return Component.literal(name);
        return Texts.text("profiles.custom");
    }

    private static List<AbstractWidget> settings(Setting.Group group) {
        return Arrays.stream(Setting.values()).filter(setting -> setting.group() == group).map(SettingsScreen::button).toList();
    }

    private static AbstractWidget page(Component name, Supplier<Screen> screen) {
        return Button.builder(name.copy().append("..."), button -> open(screen.get())).width(150).build();
    }

    private static AbstractWidget button(Setting setting) {
        Component hint = Texts.hint(setting);
        Setting.Range range = setting.range();
        if (range != null) {
            Slider slider = new Slider(setting, range);
            slider.setTooltip(Tooltip.create(hint));
            return slider;
        }
        return CycleButton.<String>builder(Texts::value, setting.value())
                .withValues(setting.options())
                .withTooltip(value -> Tooltip.create(hint))
                .create(0, 0, 150, 20, Texts.name(setting), (button, value) -> setting.set(value));
    }

    private static final class Slider extends AbstractSliderButton {

        private final Setting setting;
        private final Setting.Range range;

        Slider(Setting setting, Setting.Range range) {
            super(0, 0, 150, 20, Component.empty(), (setting.number() - range.min()) / (range.max() - range.min()));
            this.setting = setting;
            this.range = range;
            updateMessage();
        }

        @Override
        protected void updateMessage() { setMessage(CommonComponents.optionNameValue(Texts.name(setting), Component.literal(setting.value()))); }

        @Override
        protected void applyValue() { setting.set(String.valueOf(range.min() + value * (range.max() - range.min()))); }
    }
}
