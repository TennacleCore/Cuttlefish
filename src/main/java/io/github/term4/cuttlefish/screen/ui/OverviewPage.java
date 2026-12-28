package io.github.term4.cuttlefish.screen.ui;

import io.github.term4.cuttlefish.Setting;
import io.github.term4.cuttlefish.profile.Profiles;
import io.github.term4.cuttlefish.screen.Texts;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/** A card per looks page: its version at a click, or the page itself. */
public final class OverviewPage extends Frame {

    public static final String KEY = "overview";
    private static final int TALL = 46;

    private Widget.Pill undo;

    public OverviewPage(@Nullable Screen before) {
        super(before, Texts.text("ui.looks"));
        landing = KEY;
    }

    @Override
    Object page() { return KEY; }

    @Override
    @Nullable Component headingTag() { return Component.translatable(Texts.key("ui.in_profile"), Texts.base(Profiles.base())); }

    @Override
    @Nullable Component hint() { return Texts.text("ui.overview.hint"); }

    @Override
    void header() { undo = addHead(new Widget.Pill(Texts.text("customize.revert"), Widget.Pill.Kind.PLAIN, () -> Profiles.undo(session))); }

    @Override
    void build() {
        List<Tile> tiles = new ArrayList<>();
        for (Setting.Group group : Setting.Group.values()) if (inProfiles(group)) tiles.add(new Tile(group));
        for (int i = 0; i < tiles.size(); i += 2) add(new Pair(tiles.subList(i, Math.min(tiles.size(), i + 2))));
    }

    @Override
    public void tick() {
        super.tick();
        if (!session.holds()) session = Profiles.mark();
        if (undo != null) undo.active = session.changes() > 0;
    }

    /** The middle of a page's card, or of one of its versions. */
    public int @Nullable [] spot(Setting.Group group, @Nullable String era) {
        for (Row row : rows) {
            if (!(row instanceof Pair pair)) continue;
            for (Tile tile : pair.tiles) {
                if (tile.group != group) continue;
                if (era == null) return new int[] {tile.body.getX() + tile.body.getWidth() / 2, tile.body.getY() + 10};
                int i = tile.eras.indexOf(era);
                return i < 0 ? null : tile.choices.middle(i);
            }
        }
        return null;
    }

    private final class Tile {

        final Setting.Group group;
        final List<String> eras;
        final Controls.Choices choices;
        final Widget body;
        final Motion hover = new Motion();

        Tile(Setting.Group group) {
            this.group = group;
            eras = Eras.of(group);
            choices = new Controls.Choices(eras.stream().map(era -> Eras.name(group, era)).toList(),
                    () -> eras.indexOf(Eras.current(group)), i -> Eras.use(group, eras.get(i))).kept("overview." + group);
            choices.fills = Theme.fills(eras);
            body = new Widget(0, TALL, Texts.group(group)) {
                @Override
                void draw(Ui ui, boolean hovered) {}

                @Override
                void click(double mouseX, double mouseY) { go(new LooksPage(before, group)); }
            };
        }

        void place(int x, int y, int w) {
            body.setWidth(w);
            body.setPosition(x, y);
            choices.setWidth(w - 12);
            choices.setPosition(x + 6, y + TALL - 18);
        }

        void draw(Ui ui) {
            int x = body.getX(), y = body.getY(), w = body.getWidth();
            boolean over = body.isMouseOver(ui.mouseX, ui.mouseY) && !choices.isMouseOver(ui.mouseX, ui.mouseY);
            ui.box(x, y, w, TALL, Ui.mix(Theme.row(), Theme.rowHover(), hover.to(over ? 1 : 0)));
            int color = over ? Theme.TEXT : Theme.MUTED;
            ui.icon(Frame.icon(group), x + 7, y + 7, Theme.TEXT, 1);
            ui.text(ui.fit(Texts.group(group), w - 36), x + 19, y + 7, Theme.TEXT);
            ui.icon(Ui.Icon.RIGHT, x + w - 14, y + 7, color, 1);
            ui.text(ui.fit(Eras.state(group), w - 14), x + 7, y + 18, Theme.MUTED);
        }

        Component hint(Ui ui) {
            if (choices.isMouseOver(ui.mouseX, ui.mouseY)) return Texts.text("ui.era.hint");
            return Component.literal(Eras.looks(group).stream().map(s -> Texts.name(s).getString()).collect(Collectors.joining(", ")));
        }
    }

    /** Two cards side by side. */
    private static final class Pair extends Row {

        final List<Tile> tiles;

        Pair(List<Tile> tiles) { this.tiles = tiles; }

        @Override
        int height() { return TALL; }

        @Override
        boolean card() { return false; }

        @Override
        List<? extends AbstractWidget> widgets() {
            // the choices first, so a click on them isn't the card's
            List<AbstractWidget> all = new ArrayList<>();
            for (Tile tile : tiles) all.add(tile.choices);
            for (Tile tile : tiles) all.add(tile.body);
            return all;
        }

        @Override
        void place() {
            int each = (w - GAP) / 2;
            for (int i = 0; i < tiles.size(); i++) tiles.get(i).place(x + i * (each + GAP), y, each);
        }

        @Override
        void draw(Ui ui, boolean hovered) { for (Tile tile : tiles) tile.draw(ui); }

        @Override
        @Nullable Component hint(Ui ui) {
            for (Tile tile : tiles) if (tile.body.isMouseOver(ui.mouseX, ui.mouseY)) return tile.hint(ui);
            return null;
        }
    }
}
