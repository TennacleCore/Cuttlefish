package io.github.term4.cuttlefish.screen;

import io.github.term4.cuttlefish.Cuttlefish;
import io.github.term4.cuttlefish.Setting;
import io.github.term4.cuttlefish.link.Link;
import io.github.term4.cuttlefish.rule.Rule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import java.util.Arrays;
import java.util.List;

/** The player's settings, then what the server has on. */
public final class SettingsScreen extends OptionsSubScreen {

    private final List<String> shown = Rule.active();

    public SettingsScreen(@Nullable Screen before) {
        super(before, Minecraft.getInstance().options, Component.literal("Cuttlefish"));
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
        list.addSmall(Arrays.stream(Setting.values()).map(SettingsScreen::button).toList());
        if (Minecraft.getInstance().level == null) return;
        list.addHeader(text(shown.isEmpty() ? "rules.none" : Link.held() ? "rules.held" : "rules"));
        list.addSmall(shown.stream().<AbstractWidget>map(id -> new StringWidget(150, 20, text("rule." + id), font)).toList());
    }

    @Override
    public void tick() {
        super.tick();
        // laid out once: another list is another screen
        if (!shown.equals(Rule.active())) open(new SettingsScreen(lastScreen));
    }

    private static AbstractWidget button(Setting setting) {
        Component hint = text(setting.id() + ".hint");
        return CycleButton.<String>builder(SettingsScreen::value, setting.value())
                .withValues(setting.options())
                .withTooltip(value -> Tooltip.create(hint))
                .create(0, 0, 150, 20, text(setting.id()), (button, value) -> setting.set(value));
    }

    private static Component value(String value) {
        return switch (value) {
            case "true" -> CommonComponents.OPTION_ON;
            case "false" -> CommonComponents.OPTION_OFF;
            case "server", "modern" -> text("value." + value);
            default -> Component.literal(value);
        };
    }

    private static Component text(String key) { return Component.translatable(Cuttlefish.ID + "." + key); }
}
