package io.github.term4.cuttlefish.screen;

import dev.isxander.yacl3.api.ButtonOption;
import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.LabelOption;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionDescription;
import dev.isxander.yacl3.api.YetAnotherConfigLib;
import dev.isxander.yacl3.api.controller.CyclingListControllerBuilder;
import dev.isxander.yacl3.api.controller.DoubleSliderControllerBuilder;
import io.github.term4.cuttlefish.Setting;
import io.github.term4.cuttlefish.link.Link;
import io.github.term4.cuttlefish.rule.Rule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import java.util.List;

/** Only loaded with YACL installed. */
final class Yacl {

    private Yacl() {}

    static Screen screen(@Nullable Screen before) {
        YetAnotherConfigLib.Builder config = YetAnotherConfigLib.createBuilder()
                .title(Component.literal("Cuttlefish"))
                .save(() -> {});
        for (Setting.Group group : Setting.Group.values()) {
            ConfigCategory.Builder settings = ConfigCategory.createBuilder().name(Texts.group(group));
            for (Setting setting : Setting.values()) if (setting.group() == group) settings.option(option(setting));
            config.category(settings.build());
        }
        if (Minecraft.getInstance().level != null) config.category(rules());
        return config.build().generateScreen(before);
    }

    private static Option<?> option(Setting setting) {
        Setting.Range range = setting.range();
        if (range != null) {
            return Option.<Double>createBuilder()
                    .name(Texts.name(setting))
                    .description(OptionDescription.of(Texts.hint(setting)))
                    .binding(Double.parseDouble(setting.initial()), setting::number, number -> setting.set(String.valueOf(number)))
                    .controller(option -> DoubleSliderControllerBuilder.create(option).range(range.min(), range.max()).step(range.step()))
                    .build();
        }
        return Option.<String>createBuilder()
                .name(Texts.name(setting))
                .description(OptionDescription.of(Texts.hint(setting)))
                .binding(setting.initial(), setting::value, setting::set)
                .controller(option -> CyclingListControllerBuilder.create(option).values(setting.options()).formatValue(Texts::value))
                .build();
    }

    private static ConfigCategory rules() {
        List<String> on = Rule.active();
        ConfigCategory.Builder rules = ConfigCategory.createBuilder()
                .name(Texts.text("rules.tab"))
                .option(LabelOption.create(Texts.text(on.isEmpty() ? "rules.none" : Link.held() ? "rules.held" : "rules")));
        for (String id : on) {
            rules.option(ButtonOption.createBuilder()
                    .name(Texts.text("rule." + id))
                    .description(OptionDescription.of(Texts.text("rule." + id + ".hint")))
                    .action((screen, button) -> {})
                    .build());
        }
        return rules.build();
    }
}
