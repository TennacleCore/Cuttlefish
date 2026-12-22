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

import java.util.Arrays;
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
            if (group == Setting.Group.MECHANICS && Minecraft.getInstance().level != null) rules(settings);
            config.category(settings.build());
        }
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

    private static void rules(ConfigCategory.Builder page) {
        List<Rule> on = Arrays.stream(Rule.values()).filter(Rule::on).toList();
        if (on.isEmpty()) {
            page.option(LabelOption.create(Texts.text("rules.none")));
            return;
        }
        if (Link.held()) page.option(LabelOption.create(Texts.text("rules.held")));
        for (boolean visual : new boolean[]{false, true}) {
            List<Rule> part = on.stream().filter(rule -> rule.visual() == visual).toList();
            if (part.isEmpty()) continue;
            page.option(LabelOption.create(Texts.text(visual ? "rules.visuals" : "rules.mechanics")));
            for (Rule rule : part) {
                page.option(ButtonOption.createBuilder()
                        .name(Texts.text("rule." + rule.id()))
                        .description(OptionDescription.of(Texts.text("rule." + rule.id() + ".hint")))
                        .action((screen, button) -> {})
                        .build());
            }
        }
    }
}
