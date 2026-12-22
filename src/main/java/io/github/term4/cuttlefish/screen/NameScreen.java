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

/** Names the current looks as a profile; a taken name is overwritten. */
final class NameScreen extends Screen {

    private final ProfilesScreen before;
    private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);
    private EditBox name;
    private Button save;

    NameScreen(ProfilesScreen before) {
        super(Texts.text("profiles.save_as.title"));
        this.before = before;
    }

    @Override
    protected void init() {
        layout.addTitleHeader(title, font);
        LinearLayout body = layout.addToContents(LinearLayout.vertical().spacing(6));
        body.defaultCellSetting().alignHorizontallyCenter();
        name = body.addChild(new EditBox(font, 200, 20, Texts.text("profiles.name")));
        name.setMaxLength(32);
        name.setHint(Texts.text("profiles.name").copy().withStyle(ChatFormatting.DARK_GRAY));
        name.setResponder(text -> updateSave());
        body.addChild(new StringWidget(Texts.text("profiles.name.rule").copy().withStyle(ChatFormatting.GRAY), font));
        LinearLayout buttons = layout.addToFooter(LinearLayout.horizontal().spacing(8));
        save = buttons.addChild(Button.builder(Texts.text("profiles.save"), b -> {
            if (Profiles.save(name.getValue().strip(), Setting.looks())) onClose();
        }).width(150).build());
        buttons.addChild(Button.builder(CommonComponents.GUI_CANCEL, b -> onClose()).width(150).build());
        layout.visitWidgets(this::addRenderableWidget);
        layout.arrangeElements();
        setInitialFocus(name);
        updateSave();
    }

    @Override
    protected void repositionElements() { layout.arrangeElements(); }

    private void updateSave() { save.active = Profiles.valid(name.getValue().strip()); }

    @Override
    public void onClose() { SettingsScreen.open(before); }
}
