package io.github.term4.cuttlefish.screen;

import io.github.term4.cuttlefish.Setting;
import io.github.term4.cuttlefish.profile.Profiles;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import java.util.function.Predicate;

/** Asks for a profile name; the screen stays while {@code save} refuses it. */
public final class NameScreen extends Screen {

    private final Screen before;
    private final String start;
    private final Predicate<String> taken, named;
    private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);
    private EditBox name;
    private Button save;
    private StringWidget rule;

    public NameScreen(Screen before, Component title, String start, Predicate<String> taken, Predicate<String> named) {
        super(title);
        this.before = before;
        this.start = start;
        this.taken = taken;
        this.named = named;
    }

    @Override
    protected void init() {
        layout.addTitleHeader(title, font);
        LinearLayout body = layout.addToContents(LinearLayout.vertical().spacing(6));
        body.defaultCellSetting().alignHorizontallyCenter();
        name = body.addChild(new EditBox(font, 200, 20, Texts.text("profiles.name")));
        name.setMaxLength(32);
        name.setValue(start);
        name.setHint(Texts.text("profiles.name").copy().withStyle(ChatFormatting.DARK_GRAY));
        name.setResponder(text -> updateSave());
        int wide = Math.max(font.width(Texts.text("profiles.name.rule")), font.width(Texts.text("profiles.name.taken")));
        rule = body.addChild(new StringWidget(wide, font.lineHeight, Texts.text("profiles.name.rule"), font));
        LinearLayout buttons = layout.addToFooter(LinearLayout.horizontal().spacing(8));
        save = buttons.addChild(Button.builder(Texts.text("profiles.save"), b -> {
            if (named.test(name.getValue().strip())) onClose();
        }).width(150).build());
        buttons.addChild(Button.builder(CommonComponents.GUI_CANCEL, b -> onClose()).width(150).build());
        layout.visitWidgets(this::addRenderableWidget);
        layout.arrangeElements();
        setInitialFocus(name);
        updateSave();
    }

    @Override
    protected void repositionElements() { layout.arrangeElements(); }

    private void updateSave() {
        String wanted = name.getValue().strip();
        boolean clash = taken.test(wanted);
        save.active = Profiles.valid(wanted) && !clash;
        rule.setMessage(Texts.text(clash ? "profiles.name.taken" : "profiles.name.rule").copy()
                .withStyle(clash ? ChatFormatting.RED : ChatFormatting.GRAY));
        layout.arrangeElements();
    }

    @Override
    public void onClose() { SettingsScreen.open(before); }
}
