package io.github.term4.cuttlefish.screen;

import io.github.term4.cuttlefish.profile.Profiles;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;

/** Shares the current looks as text, or adds a profile from someone's. */
public final class CodeScreen extends Screen {

    private final Screen before;
    private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);

    public CodeScreen(Screen before) {
        super(Texts.text("profiles.code.title"));
        this.before = before;
    }

    @Override
    protected void init() {
        layout.addTitleHeader(title, font);
        LinearLayout body = layout.addToContents(LinearLayout.vertical().spacing(8));
        body.defaultCellSetting().alignHorizontallyCenter();
        body.addChild(new StringWidget(Texts.text("profiles.code.about").copy().withStyle(ChatFormatting.GRAY), font));
        LinearLayout buttons = body.addChild(LinearLayout.horizontal().spacing(8));
        buttons.addChild(Button.builder(Texts.text("profiles.copy"), b -> {
            Minecraft.getInstance().keyboardHandler.setClipboard(Profiles.code());
            b.setMessage(Texts.text("profiles.copied"));
        }).width(150).build());
        buttons.addChild(Button.builder(Texts.text("profiles.paste"), b -> {
            if (Profiles.importCode(Minecraft.getInstance().keyboardHandler.getClipboard()) == null) b.setMessage(Texts.text("profiles.bad"));
            else onClose();
        }).width(150).build());
        layout.addToFooter(Button.builder(CommonComponents.GUI_DONE, b -> onClose()).width(200).build());
        layout.visitWidgets(this::addRenderableWidget);
        layout.arrangeElements();
    }

    @Override
    protected void repositionElements() { layout.arrangeElements(); }

    @Override
    public void onClose() { SettingsScreen.open(before); }
}
