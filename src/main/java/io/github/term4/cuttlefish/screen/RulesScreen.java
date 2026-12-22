package io.github.term4.cuttlefish.screen;

import io.github.term4.cuttlefish.link.Link;
import io.github.term4.cuttlefish.rule.Rule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import org.jspecify.annotations.Nullable;

import java.util.List;

/** What this server has on, with what each one does under the mouse. */
public final class RulesScreen extends OptionsSubScreen {

    private final List<String> shown = Rule.active();

    public RulesScreen(@Nullable Screen before) {
        super(before, Minecraft.getInstance().options, Texts.text("rules.tab"));
    }

    @Override
    protected void addOptions() {
        list.addHeader(Texts.text(shown.isEmpty() ? "rules.none" : Link.held() ? "rules.held" : "rules"));
        list.addSmall(shown.stream().<AbstractWidget>map(this::rule).toList());
    }

    private AbstractWidget rule(String id) {
        StringWidget name = new StringWidget(150, 20, Texts.text("rule." + id), font);
        name.setTooltip(Tooltip.create(Texts.text("rule." + id + ".hint")));
        return name;
    }

    @Override
    public void tick() {
        super.tick();
        // laid out once: another list is another screen
        if (!shown.equals(Rule.active())) SettingsScreen.open(new RulesScreen(lastScreen));
    }
}
