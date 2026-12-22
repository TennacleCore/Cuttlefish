package io.github.term4.cuttlefish.screen;

import io.github.term4.cuttlefish.link.Link;
import io.github.term4.cuttlefish.rule.Picks;
import io.github.term4.cuttlefish.rule.Rule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** The server's rules, grayed out where it holds them; in singleplayer every rule is the player's. */
public final class RulesScreen extends OptionsSubScreen {

    private final List<String> shown = Link.listed();
    private final Map<String, Map<String, List<Double>>> choices = Link.choices();

    public RulesScreen(@Nullable Screen before) {
        super(before, Minecraft.getInstance().options, Texts.text("rules.tab"));
    }

    @Override
    protected void addOptions() {
        if (shown.isEmpty()) list.addHeader(Texts.text("rules.none"));
        List<AbstractWidget> picks = new ArrayList<>();
        List<AbstractWidget> mechanics = new ArrayList<>();
        List<AbstractWidget> visuals = new ArrayList<>();
        for (String id : shown) {
            Map<String, List<Double>> keys = choices.get(id);
            Rule rule = Rule.byId(id);
            if (keys == null) {
                if (rule == null || rule.page(Picks.ON) == null) (rule != null && rule.visual() ? visuals : mechanics).add(locked(id));
            } else keys.forEach((key, offered) -> {
                if (rule == null || rule.page(key) == null) picks.add(pick(id, key, offered));
            });
        }
        if (!picks.isEmpty()) {
            list.addHeader(Texts.text(Link.local() ? "rules.local" : "rules.picks"));
            list.addSmall(picks);
        }
        if (Link.held() && !(mechanics.isEmpty() && visuals.isEmpty())) list.addHeader(Texts.text("rules.held"));
        if (!mechanics.isEmpty()) {
            list.addHeader(Texts.text("rules.mechanics"));
            list.addSmall(mechanics);
        }
        if (!visuals.isEmpty()) {
            list.addHeader(Texts.text("rules.visuals"));
            list.addSmall(visuals);
        }
    }

    private static AbstractWidget locked(String id) {
        Button button = Button.builder(CommonComponents.optionNameValue(Texts.text("rule." + id), CommonComponents.OPTION_ON), b -> {})
                .width(150).tooltip(Tooltip.create(Texts.text("rule." + id + ".hint"))).build();
        button.active = false;
        return button;
    }

    private static AbstractWidget pick(String id, String key, List<Double> offered) {
        String text = key.equals(Picks.ON) ? "rule." + id : "rule." + id + "." + key;
        Component name = Texts.text(text);
        Component hint = Texts.text(text + ".hint");
        return CycleButton.<Double>builder(value -> label(id, key, value), Link.picked(id, key))
                .withValues(offered)
                .withTooltip(value -> Tooltip.create(hint))
                .create(0, 0, 150, 20, name, (button, value) -> Link.pick(id, key, value));
    }

    static Component label(String id, String key, double value) {
        if (key.equals(Picks.ON)) return value == 0 ? CommonComponents.OPTION_OFF : CommonComponents.OPTION_ON;
        String number = BigDecimal.valueOf(value).stripTrailingZeros().toPlainString();
        return Component.translatableWithFallback(Texts.key("rule." + id + "." + key + "." + number), number);
    }

    @Override
    public void tick() {
        super.tick();
        // laid out once: another list is another screen
        if (!shown.equals(Link.listed()) || !choices.equals(Link.choices())) SettingsScreen.open(new RulesScreen(lastScreen));
    }
}
