package io.github.term4.cuttlefish.check;

import io.github.term4.cuttlefish.Setting;
import io.github.term4.cuttlefish.profile.Base;
import io.github.term4.cuttlefish.profile.Bindings;
import io.github.term4.cuttlefish.profile.Profiles;
import io.github.term4.cuttlefish.rule.Rule;
import io.github.term4.cuttlefish.screen.RulesEntry;
import io.github.term4.cuttlefish.screen.RulesScreen;
import io.github.term4.cuttlefish.screen.SettingsScreen;
import io.github.term4.cuttlefish.screen.SwitchToasts;
import io.github.term4.cuttlefish.screen.ui.LooksPage;
import io.github.term4.cuttlefish.screen.ui.GamesPage;
import io.github.term4.cuttlefish.screen.ui.OverviewPage;
import io.github.term4.cuttlefish.screen.ui.ProfilesPage;
import io.github.term4.cuttlefish.screen.ui.RulesPage;
import io.github.term4.cuttlefish.screen.ui.Toast;
import net.minecraft.network.chat.Component;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractScrollArea;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.debug.DebugScreenEntryStatus;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.screens.Screen;
//? if >=26.4 {
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.resources.ResourceKey;
//?}

import com.mojang.blaze3d.platform.InputConstants;

import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;

import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Stream;

/** The player's side: the settings screen and the F3 entry. */
public final class ScreenChecks extends Checks {

    @Override
    protected void run() {
        String before = Setting.base();
        List<String> had = Profiles.saved();
        context.runOnClient(client -> Setting.MENU_STYLE.set("vanilla"));
        context.runOnClient(client -> client.player.connection.sendCommand("cuttlefish settings"));
        context.waitTicks(5);
        equal("the command opens Customize", true, context.computeOnClient(client -> screen(client) instanceof SettingsScreen));
        for (Setting.Group group : Setting.Group.values()) {
            page(group);
            context.takeScreenshot("customize-" + group.id());
            equal(group + " page", plain(group), context.computeOnClient(client -> ((SettingsScreen) screen(client)).listed()));
        }

        page(Setting.Group.HANDS);
        click(b -> b.getMessage().getString().startsWith("Advanced"), "the Advanced switch");
        equal("Advanced shows the fine tuning", Setting.Group.HANDS.settings(), context.computeOnClient(client -> ((SettingsScreen) screen(client)).listed()));
        context.takeScreenshot("customize-advanced");
        click(b -> b.getMessage().getString().startsWith("Advanced"), "the Advanced switch");

        page(Setting.Group.CAMERA);
        String was = Setting.SNEAK_CAMERA.value();
        click(b -> b.getMessage().getString().equals("Modern"), "the sneak camera's Modern");
        equal("a click on a segment", "modern", Setting.SNEAK_CAMERA.value());
        context.takeScreenshot("customize-edited");
        click(b -> b.getMessage().getString().equals("\u21BA"), "the reset arrow");
        equal("the reset arrow", was, Setting.SNEAK_CAMERA.value());
        save(before, had);

        context.setScreen(() -> new RulesScreen(null));
        context.waitForScreen(RulesScreen.class);
        context.takeScreenshot("rules-none");
        rules(Rule.ids().toArray(String[]::new));
        context.waitTicks(3);
        equal("the rules page follows the rules", true, context.computeOnClient(client -> screen(client) instanceof RulesScreen));
        int paged = (int) Stream.of(Rule.values()).filter(rule -> rule.page(io.github.term4.cuttlefish.rule.Picks.ON) != null || rule.look() != null).count();
        atLeast("every rule but those on a Customize page or the player's look, grayed out", Rule.values().length - paged, context.computeOnClient(client -> (int) locked(screen(client)).count()));
        context.takeScreenshot("rules-all");
        scrollDown(context);
        click(b -> b.getMessage().getString().startsWith("1.8 Critical Hits"), "the crits rule");
        equal("a visual rule opens its look's page", Setting.CRIT_PARTICLES.group(),
                context.computeOnClient(client -> screen(client) instanceof SettingsScreen s ? s.page() : null));

        cuttlefishStyle();

        context.setScreen(() -> null);
        context.runOnClient(client -> client.debugEntries.setStatus(entry(), DebugScreenEntryStatus.ALWAYS_ON));
        context.waitTicks(3);
        context.takeScreenshot("rules-entry");
        context.runOnClient(client -> client.debugEntries.setStatus(entry(), DebugScreenEntryStatus.NEVER));
    }

    // an edit saves itself, copying a preset first; Undo undoes both
    private void save(String before, List<String> had) {
        context.runOnClient(client -> Profiles.use(Base.era("1.8")));
        List<String> plain = Profiles.saved();
        page(Setting.Group.CAMERA);
        click(b -> b.getMessage().getString().equals("Modern"), "the sneak camera's Modern");
        Base copy = Profiles.base();
        equal("a preset is copied", Base.Kind.SAVED, copy.kind());
        equal("with the edit in it", "modern", Profiles.load(copy.name()).get("sneak_camera"));
        click(b -> b.getMessage().getString().equals("1.7"), "the sneak camera's 1.7");
        equal("each edit saved", "1.7", Profiles.load(copy.name()).get("sneak_camera"));
        click(b -> b.getMessage().getString().equals("Undo"), "Undo");
        equal("Undo goes back to the preset", Base.era("1.8"), Profiles.base());
        equal("and drops the copy", plain, Profiles.saved());

        Base was = Base.decode(before);
        context.runOnClient(client -> {
            Profiles.use(was == null ? Base.era("modern") : was);
            for (String name : Profiles.saved()) if (!had.contains(name)) Profiles.delete(name);
        });
    }

    // the rules are still all on from the vanilla checks
    private void cuttlefishStyle() {
        context.runOnClient(client -> Setting.MENU_STYLE.set("cuttlefish"));
        context.runOnClient(client -> client.player.connection.sendCommand("cuttlefish settings"));
        context.waitTicks(5);
        equal("the command opens the Cuttlefish style", true, context.computeOnClient(client -> screen(client) instanceof io.github.term4.cuttlefish.screen.ui.Frame));
        overview();
        looks(Setting.Group.WORLD);
        equal("a page starts open", true, context.computeOnClient(client -> ((LooksPage) screen(client)).eachShown()));
        press(screen -> ((LooksPage) screen).eachFold(), "the Customize fold");
        equal("which folds", false, context.computeOnClient(client -> ((LooksPage) screen(client)).eachShown()));
        context.takeScreenshot("ui-folded");
        press(screen -> ((LooksPage) screen).eachFold(), "the Customize fold again");
        for (Setting.Group group : Setting.Group.values()) {
            if (group == Setting.Group.MECHANICS) continue;
            looks(group);
            context.takeScreenshot("ui-" + group.id());
            equal(group + " page in the Cuttlefish style", plain(group), context.computeOnClient(client -> ((LooksPage) screen(client)).listed()));
        }

        looks(Setting.Group.CAMERA);
        String was = Setting.SNEAK_CAMERA.value();
        press(Setting.SNEAK_CAMERA, "1.7");
        equal("a click on a choice", "1.7", Setting.SNEAK_CAMERA.value());
        context.takeScreenshot("ui-edited");
        press(Setting.SNEAK_CAMERA, null);
        equal("the reset arrow in the Cuttlefish style", was, Setting.SNEAK_CAMERA.value());

        search(context, "fog");
        equal("a search finds by name", true, context.computeOnClient(client -> ((LooksPage) screen(client)).listed().contains(Setting.FOG)));
        context.takeScreenshot("ui-search");
        search(context, "");

        context.setScreen(() -> new RulesPage(null));
        context.waitTicks(3);
        context.takeScreenshot("ui-rules");
        equal("rules under their topics", true, context.computeOnClient(client -> ((RulesPage) screen(client)).listed().containsAll(List.of("COMBAT", "MOVEMENT", "honey_off"))));
        search(context, "honey");
        equal("a rule search", List.of("MOVEMENT", "honey_off"), context.computeOnClient(client -> ((RulesPage) screen(client)).listed()));
        context.takeScreenshot("ui-rules-search");
        if (io.github.term4.cuttlefish.Build.DEBUG) {
            search(context, "test");
            context.takeScreenshot("ui-rules-test");
        }
        search(context, "");
        context.setScreen(() -> new ProfilesPage(null));
        context.waitTicks(3);
        context.takeScreenshot("ui-profiles");
        press(screen -> ((io.github.term4.cuttlefish.screen.ui.Frame) screen).chip(), "the profile chip");
        equal("the profile chip opens its list", true, context.computeOnClient(client -> ((io.github.term4.cuttlefish.screen.ui.Frame) screen(client)).dropdownOpen()));
        context.takeScreenshot("ui-dropdown");
        press(screen -> ((io.github.term4.cuttlefish.screen.ui.Frame) screen).chip(), "the profile chip again");
        equal("and closes it", false, context.computeOnClient(client -> ((io.github.term4.cuttlefish.screen.ui.Frame) screen(client)).dropdownOpen()));
        games();

        context.runOnClient(client -> {
            Setting.GLASS.set("true");
            Setting.ACCENT.set("purple");
        });
        looks(Setting.Group.HANDS);
        context.takeScreenshot("ui-glass");
        context.runOnClient(client -> {
            Setting.GLASS.set(Setting.GLASS.initial());
            Setting.ACCENT.set(Setting.ACCENT.initial());
        });

        looks(Setting.Group.INTERFACE);
        press(Setting.ACCENT, "custom");
        equal("the color well opens the picker", true, context.computeOnClient(client -> ((LooksPage) screen(client)).pickerOpen()));
        press(screen -> ((LooksPage) screen).savedSpot(2), "the picker's purple");
        equal("a saved color", "purple", context.computeOnClient(client -> Setting.ACCENT.value()));
        context.runOnClient(client -> Setting.ACCENT.set("#e0457b"));
        context.waitTicks(2);
        context.takeScreenshot("ui-picker");
        context.runOnClient(client -> {
            Setting.ACCENT.set(Setting.ACCENT.initial());
            Setting.BACKGROUND.set("navy");
        });
        press(screen -> new int[] {2, 2}, "outside the picker");
        equal("a click outside closes it", false, context.computeOnClient(client -> ((LooksPage) screen(client)).pickerOpen()));
        context.runOnClient(client -> Setting.BACKGROUND.set("#0c1222"));
        looks(Setting.Group.INTERFACE);
        context.takeScreenshot("ui-custom-background");
        context.runOnClient(client -> Setting.BACKGROUND.set("navy"));
        looks(Setting.Group.HANDS);
        context.runOnClient(client -> screen(client).mouseScrolled(screen(client).width / 2.0, screen(client).height / 2.0, 0, -40));
        context.waitTicks(10);
        press(screen -> ((LooksPage) screen).fold(), "the Advanced fold");
        equal("the fold shows the fine tuning", Setting.Group.HANDS.settings(), context.computeOnClient(client -> ((LooksPage) screen(client)).listed()));
        context.takeScreenshot("ui-advanced");
        press(screen -> ((LooksPage) screen).fold(), "the Advanced fold again");
        looks(Setting.Group.INTERFACE);
        context.runOnClient(client -> screen(client).mouseScrolled(screen(client).width / 2.0, screen(client).height / 2.0, 0, -40));
        context.waitTicks(10);
        press(screen -> ((LooksPage) screen).fold(), "the Interface's Advanced fold");
        context.runOnClient(client -> screen(client).mouseScrolled(screen(client).width / 2.0, screen(client).height / 2.0, 0, -40));
        context.waitTicks(10);
        context.takeScreenshot("ui-version-colors");
        press(screen -> ((LooksPage) screen).fold(), "the Interface's Advanced fold again");
        context.runOnClient(client -> Setting.BACKGROUND.set(Setting.BACKGROUND.initial()));

        context.setScreen(() -> null);
        context.runOnClient(client -> Toast.show(SwitchToasts.toasts(), new Object(), Component.literal("Profile: My 1.8"), Component.literal("While playing Bed Wars")));
        context.waitTicks(20);
        context.takeScreenshot("ui-toast");
    }

    private void looks(Setting.Group group) {
        context.setScreen(() -> new LooksPage(null, group));
        context.waitForScreen(LooksPage.class);
        // past the page's entrance
        context.waitTicks(5);
    }

    private void overview() {
        Base before = Profiles.base();
        List<String> had = Profiles.saved();
        context.setScreen(() -> new OverviewPage(null));
        context.waitTicks(5);
        context.takeScreenshot("ui-overview");
        press(screen -> ((OverviewPage) screen).spot(Setting.Group.PLAYERS, "1.8"), "the Players card's 1.8");
        equal("a card sets its whole page", true, context.computeOnClient(client -> Setting.Group.PLAYERS.settings().stream()
                .filter(Setting::look).allMatch(s -> s.value().equals(s.era("1.8")))));
        context.waitTicks(5);
        context.takeScreenshot("ui-overview-set");
        press(screen -> ((OverviewPage) screen).spot(Setting.Group.PLAYERS, null), "the Players card");
        equal("and opens its page", Setting.Group.PLAYERS, context.computeOnClient(client -> screen(client) instanceof LooksPage page ? page.group() : null));
        context.waitTicks(5);
        context.takeScreenshot("ui-players-switches");
        context.runOnClient(client -> {
            Profiles.use(before);
            for (String name : Profiles.saved()) if (!had.contains(name)) Profiles.delete(name);
        });
    }

    private void games() {
        equal("the menu key in its own section of Controls", "Cuttlefish", context.computeOnClient(client -> java.util.Arrays.stream(client.options.keyMappings)
                .filter(key -> key.getName().equals("key.cuttlefish.settings")).findFirst().orElseThrow().getCategory().label().getString()));
        context.runOnClient(client -> Bindings.set(Bindings.everywhere("1.8"), null));
        context.runOnClient(client -> client.player.connection.sendCommand("cuttlefish games"));
        context.waitTicks(5);
        equal("the command opens Game Profiles in the Cuttlefish style", true, context.computeOnClient(client -> screen(client) instanceof GamesPage));
        equal("a row per base", true, context.computeOnClient(client -> ((GamesPage) screen(client)).listed().containsAll(List.of("1.8 Based", "1.7 Based", "Modern Based"))));
        context.takeScreenshot("ui-games");
        press(screen -> ((GamesPage) screen).spot("1.8 Based"), "the 1.8 row");
        equal("its choices drop down", true, context.computeOnClient(client -> ((GamesPage) screen(client)).menuOpen()));
        context.takeScreenshot("ui-games-pick");
        press(screen -> ((GamesPage) screen).menuSpot("Modern"), "modern");
        equal("and close on a pick", false, context.computeOnClient(client -> ((GamesPage) screen(client)).menuOpen()));
        equal("picked", Base.era("modern"), context.computeOnClient(client -> Bindings.get(Bindings.everywhere("1.8"))));
        context.runOnClient(client -> Bindings.set(Bindings.everywhere("1.8"), null));

        String server = context.computeOnClient(client -> io.github.term4.cuttlefish.link.Link.server());
        List<io.github.term4.cuttlefish.protocol.GameContext> known = context.computeOnClient(client -> Bindings.known(server));
        context.runOnClient(client -> Bindings.know(server, Bindings.label(server), List.of(
                new io.github.term4.cuttlefish.protocol.GameContext("bridge", "Bridge", "1.8"),
                new io.github.term4.cuttlefish.protocol.GameContext("sumo", "Sumo", "1.7"),
                new io.github.term4.cuttlefish.protocol.GameContext("arena", "Arena", "modern"),
                new io.github.term4.cuttlefish.protocol.GameContext("party", "Party Games", "custom", null, null, 0xE0457B))));
        context.setScreen(() -> GamesPage.all(null));
        context.waitTicks(5);
        context.takeScreenshot("ui-games-tags");
        equal("every listed game", true, context.computeOnClient(client -> ((GamesPage) screen(client)).listed().containsAll(List.of("Bridge", "Sumo", "Arena", "Party Games"))));
        press(screen -> ((GamesPage) screen).filterSpot("1.8"), "the 1.8 tab");
        context.waitTicks(10);
        context.takeScreenshot("ui-games-filter");
        equal("the 1.8 tab", List.of("Bridge"), context.computeOnClient(client -> ((GamesPage) screen(client)).listed()));
        press(screen -> ((GamesPage) screen).filterSpot(""), "the All tab");
        context.runOnClient(client -> Bindings.know(server, Bindings.label(server), known));
    }

    /** A real click on one of a setting's choices, or on its reset arrow for null. */
    private void press(Setting setting, @org.jspecify.annotations.Nullable String option) {
        press(screen -> ((LooksPage) screen).spot(setting, option), setting + " " + option);
    }

    private void press(java.util.function.Function<Screen, int @org.jspecify.annotations.Nullable []> where, String what) { press(context, where, what); }

    /** Clicks a spot a new-style screen gives in GUI units. */
    public static void press(ClientGameTestContext context, java.util.function.Function<Screen, int @org.jspecify.annotations.Nullable []> where, String what) {
        context.waitTicks(1);
        double[] at = context.computeOnClient(client -> {
            int[] spot = where.apply(screen(client));
            if (spot == null) throw new AssertionError("no " + what);
            double scale = (double) client.getWindow().getScreenWidth() / client.getWindow().getGuiScaledWidth();
            return new double[] {spot[0] * scale, spot[1] * scale};
        });
        context.getInput().setCursorPos(at[0], at[1]);
        context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
        context.waitTicks(3);
    }

    //? if >=26.4 {
    private static ResourceKey<DebugScreenEntry> entry() { return ResourceKey.create(ClientRegistries.DEBUG_SCREEN_ENTRY, RulesEntry.ID); }
    //?} else {
    /*private static net.minecraft.resources.Identifier entry() { return RulesEntry.ID; }
    *///?}

    private void page(Setting.Group group) {
        context.setScreen(() -> new SettingsScreen(null, group));
        context.waitForScreen(SettingsScreen.class);
        context.waitTicks(2);
    }

    private static List<Setting> plain(Setting.Group group) { return group.settings().stream().filter(setting -> !setting.advanced()).toList(); }

    private void click(Predicate<Button> which, String what) { click(context, which, what); }

    /** A real click, at the button's middle, on a button drawn this frame. */
    public static void click(ClientGameTestContext context, Predicate<Button> which, String what) { click(context, which, what, false); }

    /** {@code last}: the lowest match on the page, where an earlier row shows the same words. */
    public static void click(ClientGameTestContext context, Predicate<Button> which, String what, boolean last) {
        // a list row takes its place only once drawn, so a scroll is checked again a few ticks on
        double[] at = null;
        for (int tries = 0; at == null; tries++) {
            if (tries == 10) throw new AssertionError(what + " never scrolled into view");
            context.waitTicks(tries == 0 ? 1 : 2);
            at = context.computeOnClient(client -> {
                Button button = find(client, which, what, last);
                if (intoView(button)) return null;
                double scale = (double) client.getWindow().getScreenWidth() / client.getWindow().getGuiScaledWidth();
                return new double[] {(button.getX() + button.getWidth() / 2.0) * scale, (button.getY() + button.getHeight() / 2.0) * scale};
            });
        }
        context.getInput().setCursorPos(at[0], at[1]);
        context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
        context.waitTicks(3);
    }

    /** A real click on a cycle button outside any list, found by the words it shows. */
    public static void cycle(ClientGameTestContext context, String shows) {
        context.waitTicks(1);
        double[] at = context.computeOnClient(client -> {
            CycleButton<?> button = buttons(screen(client)).filter(b -> b.getMessage().getString().equals(shows)).findFirst()
                    .orElseThrow(() -> new AssertionError("no " + shows));
            double scale = (double) client.getWindow().getScreenWidth() / client.getWindow().getGuiScaledWidth();
            return new double[] {(button.getX() + button.getWidth() / 2.0) * scale, (button.getY() + button.getHeight() / 2.0) * scale};
        });
        context.getInput().setCursorPos(at[0], at[1]);
        context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
        context.waitTicks(3);
    }

    /** Every button's words on the screen, drawn or scrolled away. */
    public static List<String> labels(Minecraft client) {
        return widgets(screen(client)).filter(Button.class::isInstance).map(b -> ((Button) b).getMessage().getString()).toList();
    }

    private static Button find(Minecraft client, Predicate<Button> which, String what, boolean last) {
        List<Button> found = widgets(screen(client)).filter(Button.class::isInstance).map(Button.class::cast)
                .filter(b -> visible(b) && b.active && which.test(b)).toList();
        if (found.isEmpty()) throw new AssertionError("no " + what);
        return last ? found.getLast() : found.getFirst();
    }

    /** Scrolls the list holding {@code button} to it; false when it already shows. */
    private static boolean intoView(Button button) {
        Minecraft client = Minecraft.getInstance();
        for (AbstractScrollArea area : widgets(screen(client)).filter(AbstractScrollArea.class::isInstance).map(AbstractScrollArea.class::cast).toList()) {
            if (!(area instanceof AbstractSelectionList<?> list)) continue;
            for (Object row : (List<?>) list.children()) {
                if (!(row instanceof ContainerEventHandler box) || !(row instanceof LayoutElement place) || widgets(box).noneMatch(widget -> widget == button)) continue;
                // the row's place, not the button's: a list moves a row's widgets only when it draws them
                int middle = place.getY() + place.getHeight() / 2;
                if (middle > area.getY() && middle < area.getBottom()) return false;
                area.setScrollAmount(area.scrollAmount() + place.getY() - area.getY() - 4);
                return true;
            }
        }
        return false;
    }

    /** Every list on the screen to its end; a row only takes its place once drawn. */
    public static void scrollDown(ClientGameTestContext context) {
        context.runOnClient(client -> widgets(screen(client)).filter(AbstractScrollArea.class::isInstance).map(AbstractScrollArea.class::cast)
                .forEach(area -> area.setScrollAmount(area.maxScrollAmount())));
        context.waitTicks(2);
    }

    private static boolean visible(Button button) {
        //? if >=26.4 {
        return button.isVisible();
        //?} else {
        /*return button.visible;
        *///?}
    }

    /** Types into the screen's search box. */
    public static void search(ClientGameTestContext context, String text) {
        context.runOnClient(client -> widgets(screen(client)).filter(EditBox.class::isInstance).map(EditBox.class::cast).findFirst().orElseThrow().setValue(text));
        context.waitTicks(2);
    }

    private static Stream<GuiEventListener> widgets(GuiEventListener from) {
        Stream<GuiEventListener> self = Stream.of(from);
        return from instanceof ContainerEventHandler box ? Stream.concat(self, box.children().stream().flatMap(ScreenChecks::widgets)) : self;
    }

    public static Screen screen(Minecraft client) {
        //? if >=26.1 {
        return client.gui.screen();
        //?} else {
        /*return client.screen;
        *///?}
    }

    private static Stream<net.minecraft.client.gui.components.Button> locked(GuiEventListener from) {
        if (from instanceof net.minecraft.client.gui.components.Button button) return button.active ? Stream.empty() : Stream.of(button);
        return from instanceof ContainerEventHandler box ? box.children().stream().flatMap(ScreenChecks::locked) : Stream.empty();
    }

    public static Stream<CycleButton<?>> buttons(GuiEventListener from) {
        if (from instanceof CycleButton<?> button) return Stream.of(button);
        return from instanceof ContainerEventHandler box ? box.children().stream().flatMap(ScreenChecks::buttons) : Stream.empty();
    }
}
