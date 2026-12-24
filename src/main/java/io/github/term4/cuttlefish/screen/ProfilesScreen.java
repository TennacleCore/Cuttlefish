package io.github.term4.cuttlefish.screen;

import io.github.term4.cuttlefish.Setting;
import io.github.term4.cuttlefish.profile.ProfileCode;
import io.github.term4.cuttlefish.profile.Base;
import io.github.term4.cuttlefish.profile.Profiles;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;
//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?} else {
/*import net.minecraft.client.gui.GuiGraphics;
*///?}

import java.util.Map;
import java.util.Objects;

/** The built-in profiles, the player's and the server's, in a list like the world list. */
public final class ProfilesScreen extends Screen {

    private static final int ROW = 100;
    // four across the width of three
    private static final int NARROW = (3 * ROW + 2 * 4 - 3 * 4) / 4;

    private final @Nullable Screen before;
    private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this, 33, 60);
    private Choices list;
    private Button use, rename, delete;

    public ProfilesScreen(@Nullable Screen before) {
        super(Texts.text("profiles.tab"));
        this.before = before;
    }

    @Override
    protected void init() {
        layout.addTitleHeader(title, font);
        list = layout.addToContents(new Choices());
        LinearLayout footer = layout.addToFooter(LinearLayout.vertical().spacing(4));
        footer.defaultCellSetting().alignHorizontallyCenter();
        int height = 60;
        if (Setting.borrowed()) {
            StringWidget banner = new StringWidget(visit().withStyle(ChatFormatting.YELLOW), font);
            Button back = Button.builder(Texts.text("profiles.give_back"), b -> {
                Profiles.giveBack();
                SettingsScreen.open(new ProfilesScreen(before));
            }).width(ROW).build();
            if (Profiles.lender().isEmpty() && banner.getWidth() + 8 + ROW <= 3 * ROW + 8) {
                LinearLayout line = footer.addChild(LinearLayout.horizontal().spacing(8));
                line.defaultCellSetting().alignVerticallyMiddle();
                line.addChild(banner);
                line.addChild(back);
                height += 24;
            } else {
                footer.addChild(banner);
                LinearLayout lent = footer.addChild(LinearLayout.horizontal().spacing(4));
                // only a loan is the server's to keep; a game's switch is the player's own binding
                if (!Profiles.lender().isEmpty()) lent.addChild(Button.builder(Texts.text("profiles.keep"), b -> {
                    Profiles.keep();
                    SettingsScreen.open(new ProfilesScreen(before));
                }).width(ROW).build());
                lent.addChild(back);
                height += 37;
            }
        }
        layout.setFooterHeight(height);

        LinearLayout first = footer.addChild(LinearLayout.horizontal().spacing(4));
        use = first.addChild(button("profiles.use", NARROW, () -> {
            Choice chosen = list.getSelected();
            if (chosen != null) Profiles.use(chosen.base);
        }));
        first.addChild(Button.builder(Texts.text("profiles.duplicate"), b -> SettingsScreen.open(
                new NameScreen(this, Texts.text("profiles.duplicate.title"), "", n -> false, Profiles::saveAs))).width(NARROW).build());
        rename = first.addChild(Button.builder(Texts.text("profiles.rename"), b -> rename()).width(NARROW).build());
        delete = first.addChild(Button.builder(Texts.text("profiles.delete"), b -> confirmDelete()).width(NARROW).build());

        LinearLayout second = footer.addChild(LinearLayout.horizontal().spacing(4));
        second.addChild(Button.builder(Texts.text("profiles.code"), b -> SettingsScreen.open(new CodeScreen(this)))
                .tooltip(Tooltip.create(Texts.text("profiles.code.hint"))).width(ROW).build());
        second.addChild(Button.builder(Texts.text("profiles.games"), b -> SettingsScreen.open(new BindingsScreen(this)))
                .tooltip(Tooltip.create(Texts.text("profiles.games.hint"))).width(ROW).build());
        second.addChild(Button.builder(CommonComponents.GUI_DONE, b -> onClose()).width(ROW).build());

        layout.visitWidgets(this::addRenderableWidget);
        repositionElements();
        refresh();
    }

    @Override
    protected void repositionElements() {
        layout.arrangeElements();
        if (list != null) list.updateSize(width, layout);
    }

    @Override
    public void onClose() { SettingsScreen.open(before); }

    private static net.minecraft.network.chat.MutableComponent visit() {
        String lender = Profiles.lender(), game = Profiles.boundFor();
        if (!lender.isEmpty()) return Component.translatable(Texts.key("profiles.borrowed"), lender);
        Component profile = Texts.base(Profiles.base());
        return game.isEmpty() ? Component.translatable(Texts.key("profiles.visit"), profile)
                : Component.translatable(Texts.key("profiles.bound"), profile, game);
    }

    private Button button(String key, int width, Runnable action) {
        return Button.builder(Texts.text(key), b -> {
            action.run();
            refresh();
        }).width(width).build();
    }

    private void rename() {
        Choice chosen = list.getSelected();
        if (chosen == null || chosen.saved == null) return;
        String from = chosen.saved;
        SettingsScreen.open(new NameScreen(this, Component.translatable(Texts.key("profiles.rename.title"), from), from,
                to -> !to.equalsIgnoreCase(from) && Profiles.saved().stream().anyMatch(to::equalsIgnoreCase),
                to -> to.equals(from) || Profiles.rename(from, to)));
    }

    private void confirmDelete() {
        Choice chosen = list.getSelected();
        if (chosen == null || chosen.saved == null) return;
        String name = chosen.saved;
        SettingsScreen.open(new ConfirmScreen(yes -> {
            if (yes) Profiles.delete(name);
            SettingsScreen.open(this);
        }, Component.translatable(Texts.key("profiles.delete.question"), name), Texts.text("profiles.delete.warning")));
    }

    void refresh() {
        String selected = list.getSelected() == null ? null : list.getSelected().id;
        list.fill(selected);
        updateButtons();
    }

    private void updateButtons() {
        Choice chosen = list.getSelected();
        use.active = chosen != null && !chosen.inUse();
        delete.active = rename.active = chosen != null && chosen.saved != null;
    }

    private final class Choices extends ObjectSelectionList<Choice> {

        Choices() { super(Minecraft.getInstance(), ProfilesScreen.this.width, layout.getContentHeight(), layout.getHeaderHeight(), 26); }

        void fill(@Nullable String selected) {
            clearEntries();
            for (String era : Profiles.ERAS)
                add(new Choice("era:" + era, Texts.text("profiles.era." + era), Texts.text("profiles.era." + era + ".detail"), null), selected);
            for (String name : Profiles.saved()) {
                Map<String, String> looks = Profiles.load(name);
                add(new Choice("saved:" + name, Component.literal(name), Component.translatable(Texts.key("profiles.saved.detail"), Profiles.differences(looks)), name), selected);
            }
            for (var listed : Profiles.listed())
                add(new Choice("server:" + listed.name(), Component.literal(listed.name()), Texts.text("profiles.listed.detail"), null), selected);
        }

        private void add(Choice choice, @Nullable String selected) {
            addEntry(choice);
            if (choice.id.equals(selected)) setSelected(choice);
        }

        @Override
        public void setSelected(@Nullable Choice choice) {
            super.setSelected(choice);
            if (use != null) updateButtons();
        }

        @Override
        public int getRowWidth() { return 300; }
    }

    private final class Choice extends ObjectSelectionList.Entry<Choice> {

        final String id;
        final Component name, detail, source;
        final Base base;
        final @Nullable String saved;

        Choice(String id, Component name, Component detail, @Nullable String saved) {
            this.id = id;
            this.name = name;
            this.detail = detail;
            this.base = Objects.requireNonNull(Base.decode(id));
            this.source = Texts.source(base.kind());
            this.saved = saved;
        }

        // the base, with nothing changed
        boolean inUse() { return base.equals(Profiles.base()) && Profiles.changes() == 0; }

        //? if >=26.4 {
        @Override
        public void extractContent(GuiGraphicsExtractor graphics, boolean hovered) {
        //?} else if >=26.1 {
        /*@Override
        public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float delta) {
        *///?} else {
        /*@Override
        public void renderContent(GuiGraphics graphics, int mouseX, int mouseY, boolean hovered, float delta) {
        *///?}
            int x = getContentX() + 4, y = getContentY() + 2;
            Component inUse = Texts.text("profiles.in_use").copy().withStyle(ChatFormatting.GREEN);
            boolean current = inUse();
            //? if >=26.1 {
            graphics.text(font, name, x, y, 0xFFFFFFFF);
            graphics.text(font, detail, x, y + 11, 0xFF9A9A9A);
            graphics.text(font, source, getContentRight() - 4 - font.width(source), y + 11, 0xFFFFFFFF);
            if (current) graphics.text(font, inUse, getContentRight() - 4 - font.width(inUse), y, 0xFFFFFFFF);
            //?} else {
            /*graphics.drawString(font, name, x, y, 0xFFFFFFFF);
            graphics.drawString(font, detail, x, y + 11, 0xFF9A9A9A);
            graphics.drawString(font, source, getContentRight() - 4 - font.width(source), y + 11, 0xFFFFFFFF);
            if (current) graphics.drawString(font, inUse, getContentRight() - 4 - font.width(inUse), y, 0xFFFFFFFF);
            *///?}
        }

        @Override
        public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
            list.setSelected(this);
            if (doubled && !inUse()) {
                Profiles.use(base);
                refresh();
            }
            return true;
        }

        @Override
        public Component getNarration() { return Component.translatable("narrator.select", name); }
    }
}
