package io.github.term4.cuttlefish.link;

import com.mojang.authlib.GameProfile;
import io.github.term4.cuttlefish.protocol.GameContext;
import io.github.term4.cuttlefish.protocol.ServerProfiles;
import io.github.term4.cuttlefish.Setting;
import io.github.term4.cuttlefish.check.Checks;
import io.github.term4.cuttlefish.check.ScreenChecks;
import io.github.term4.cuttlefish.api.CuttlefishApi;
import io.github.term4.cuttlefish.profile.Base;
import io.github.term4.cuttlefish.profile.Bindings;
import io.github.term4.cuttlefish.profile.Profiles;
import io.github.term4.cuttlefish.screen.BindingsScreen;
import io.github.term4.cuttlefish.screen.SwitchToasts;
import io.github.term4.cuttlefish.screen.RulesScreen;
import io.github.term4.cuttlefish.screen.SettingsScreen;
import io.github.term4.cuttlefish.rule.Rule;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.AttackIndicatorStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Interaction;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

/** Each rule off, then on, in a running client. */
public final class RulesGameTest extends Checks implements FabricClientGameTest {

    private final List<String> sent = new CopyOnWriteArrayList<>();

    @Override
    public void runTest(ClientGameTestContext context) {
        this.context = context;
        if (!Checks.runs("Rules")) return;
        // these steps drive the vanilla screens; a run that stopped early can leave the toasts off
        context.runOnClient(client -> {
            Setting.MENU_STYLE.set("vanilla");
            Setting.SWITCH_TOASTS.set("true");
            Setting.SERVER_LOOKS.set("true");
        });
        TestServer.listen();
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            this.world = world;
            context.waitFor(client -> !TestServer.offered.isEmpty(), 400);
            ownRules();
            connects();
            refuses();
            sneakHeight();
            picks();
            sprint();
            aim();
            attackOrder();
            knockbackSword();
            fireballHit();
            crits();
            velocity();
            explosionPush();
            fireCharge();
            indicator();
            placeSound();
            looksPrompt();
            bindings();
            offer();
            rules(Rule.ids().toArray(String[]::new));
        }
        context.waitTicks(5);
        equal("rules after leaving", List.of(), Rule.active());
        finish();
    }

    private void connects() {
        context.waitTicks(20);
        equal("hellos", 1, TestServer.hellos);
        equal("offers", Rule.ids(), TestServer.offered);
        equal("on unasked", List.of(), Rule.active());
        rules("sprint_off", "from_the_future");
        equal("acked", List.of("sprint_off"), TestServer.acked);
        rules();
    }

    private void refuses() {
        want(List.of("sprint_off"), "sprint_off", "pick_margin");
        equal("on", List.of("pick_margin", "sprint_off"), Rule.active());
        equal("why required", "required.any", context.computeOnClient(client -> Why.rule(Rule.SPRINT_OFF).key()));
        equal("why the server's", "server", context.computeOnClient(client -> Why.rule(Rule.PICK_MARGIN).key()));
        choose("false");
        equal("refused, but required", List.of("sprint_off"), Rule.active());
        equal("why held", "held.any", context.computeOnClient(client -> Why.rule(Rule.SPRINT_OFF).key()));
        equal("why off", "switched_off", context.computeOnClient(client -> Why.rule(Rule.PICK_MARGIN).key()));
        equal("the server is told", List.of("sprint_off"), TestServer.acked);
        equal("of the refusal", true, TestServer.refused);
        want(List.of("sprint_off"), "sprint_off", "pick_margin");
        equal("still held", List.of("sprint_off"), Rule.active());
        want(List.of());
        want(List.of("sprint_off"), "sprint_off", "pick_margin");
        equal("refusing turns none on", List.of(), Rule.active());
        choose("true");
        equal("back on at once", List.of("pick_margin", "sprint_off"), TestServer.acked);
        equal("and told", false, TestServer.refused);
        rules();
    }

    private void choose(String value) {
        context.runOnClient(client -> Setting.SERVER_RULES.set(value));
        context.waitTicks(5);
    }

    private void want(List<String> required, String... ids) {
        int seq = world.getServer().computeOnServer(server -> TestServer.want(server, required, ids));
        context.waitFor(client -> TestServer.ackSeq == seq, 100);
    }

    private void sneakHeight() {
        context.getInput().holdKey(o -> o.keyShift);
        context.waitTicks(5);
        near("modern sneaking eye", 1.27, player(p -> (double) p.getEyeHeight()));
        near("modern sneaking box", 1.5, player(p -> p.getBoundingBox().getYsize()));
        rules("legacy_sneak_height");
        near("1.8 sneaking eye", 1.54, player(p -> (double) p.getEyeHeight()));
        near("1.8 sneaking box", 1.8, player(p -> p.getBoundingBox().getYsize()));
        near("1.8 sneaking eye position", 1.54, player(p -> p.getEyePosition(1).y - p.getY()));
        rules();
        near("back to modern", 1.27, player(p -> (double) p.getEyeHeight()));
        context.getInput().releaseKey(o -> o.keyShift);
        context.waitTicks(5);
        rules("legacy_sneak_height");
        near("standing eye", 1.62, player(p -> (double) p.getEyeHeight()));
        rules(Map.of("player_box", Map.of("width", 0.5, "height", 2.0, "eye", 1.75), "legacy_sneak_height", Map.of()));
        near("player_box eye", 1.75, player(p -> (double) p.getEyeHeight()));
        near("player_box eye position", 1.75, player(p -> p.getEyePosition(1).y - p.getY()));
        near("player_box height", 2.0, player(p -> p.getBoundingBox().getYsize()));
        near("player_box width", 0.5, player(p -> p.getBoundingBox().getXsize()));
        context.getInput().holdKey(o -> o.keyShift);
        context.waitTicks(5);
        near("player_box sneaking width", 0.5, player(p -> p.getBoundingBox().getXsize()));
        near("player_box sneaking eye", 1.54, player(p -> (double) p.getEyeHeight()));
        context.getInput().releaseKey(o -> o.keyShift);
        context.waitTicks(5);
        rules();
        near("back to the standard box", 0.6, player(p -> p.getBoundingBox().getXsize()));
    }

    private void fireCharge() {
        server("fill 30 99 30 32 99 32 stone");
        server("tp @a 31.5 100 33.5 180 60");
        server("item replace entity @a weapon.mainhand with fire_charge 8");
        context.waitTicks(20);
        equal("modern fire charge", true, placesFire());
        rules("legacy_fire_charge");
        equal("legacy_fire_charge", false, placesFire());
        rules();
        server("clear @a");
    }

    /** On the client alone, so nothing from the server can answer first. */
    private boolean placesFire() {
        return context.computeOnClient(client -> {
            BlockPos floor = new BlockPos(31, 99, 31);
            BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(floor).add(0, 0.5, 0), Direction.UP, floor, false);
            client.player.getMainHandItem().useOn(new UseOnContext(client.player, InteractionHand.MAIN_HAND, hit));
            boolean fire = client.level.getBlockState(floor.above()).is(Blocks.FIRE);
            client.level.removeBlock(floor.above(), false);
            return fire;
        });
    }

    private void ownRules() {
        equal("singleplayer rules are the player's", true, context.computeOnClient(client -> Link.local()));
        pick("sprint_off", "on", 1.0);
        pick("legacy_sneak_height", "on", 1.0);
        pick("legacy_sneak_height", "ease", 0.4);
        equal("set in singleplayer", List.of("legacy_sneak_height", "sprint_off"), Rule.active());
        near("singleplayer ease", 0.4, Rule.LEGACY_SNEAK_HEIGHT.get("ease"));
        context.setScreen(() -> new RulesScreen(null));
        context.waitForScreen(RulesScreen.class);
        context.waitTicks(2);
        equal("a button per rule but hud_bars_off, on the HUD page, and the player's own",
                java.util.Arrays.stream(Rule.values()).filter(rule -> !rule.own()).count() - 1,
                context.computeOnClient(client -> ScreenChecks.buttons(ScreenChecks.screen(client)).count()));
        context.takeScreenshot("rules-singleplayer");
        context.setScreen(() -> null);
        pick("sprint_off", "on", 0.0);
        pick("legacy_sneak_height", "on", 0.0);
        pick("legacy_sneak_height", "ease", 0.0);
        equal("all off again", List.of(), Rule.active());
    }

    private void bindings() {
        context.runOnClient(client -> {
            Bindings.set("local/seen", null);
            for (String era : Profiles.ERAS) {
                Bindings.set(Bindings.everywhere(era), null);
                Bindings.set(Bindings.onServer("local", era), null);
            }
            Bindings.set(Bindings.game("local", "bridge"), null);
            Setting.apply(Profiles.era("modern"));
        });
        world.getServer().runOnServer(server -> TestServer.profiles(server, NET));
        context.waitTicks(10);
        equal("named in chat, no screen", true, context.computeOnClient(client -> ScreenChecks.screen(client) == null));
        context.takeScreenshot("bindings-chat");
        context.setScreen(() -> new BindingsScreen(null));
        context.waitForScreen(BindingsScreen.class);
        context.takeScreenshot("bindings");
        ScreenChecks.click(context, b -> b.getMessage().getString().equals("1.8 Based: No Change"), "the 1.8 row");
        context.takeScreenshot("bindings-pick");
        ScreenChecks.click(context, b -> b.getMessage().getString().equals("Modern"), "modern");
        context.waitForScreen(BindingsScreen.class);
        equal("picked everywhere", Base.era("modern"), context.computeOnClient(client -> Bindings.get(Bindings.everywhere("1.8"))));
        ScreenChecks.click(context, b -> b.getMessage().getString().equals("1.8 Based: Use Modern"), "the 1.8 row again");
        ScreenChecks.click(context, b -> b.getMessage().getString().equals("Net 1.8"), "the server's");
        equal("the server's kept for it", Base.server("Net 1.8"), context.computeOnClient(client -> Bindings.get(Bindings.onServer("local", "1.8"))));
        equal("everywhere untouched", Base.era("modern"), context.computeOnClient(client -> Bindings.get(Bindings.everywhere("1.8"))));
        context.setScreen(() -> null);

        context.runOnClient(client -> Bindings.set(Bindings.onServer("local", "1.8"), Base.server("Net 1.8")));
        world.getServer().runOnServer(server -> TestServer.wantIn(server, "bridge", "Bridge", "1.8"));
        context.waitFor(client -> Setting.FOG.value().equals("1.7"), 100);
        equal("the server's own over its era", Profiles.era("1.8").get("glint"), Setting.GLINT.value());
        equal("bound for", "Bridge", Profiles.boundFor());
        equal("the game", "Bridge", context.computeOnClient(client -> Link.context().name()));
        context.setScreen(() -> new io.github.term4.cuttlefish.screen.ProfilesScreen(null));
        context.waitForScreen(io.github.term4.cuttlefish.screen.ProfilesScreen.class);
        context.takeScreenshot("profiles-bound");
        ScreenChecks.click(context, b -> b.getMessage().getString().equals("Import / Export..."), "code");
        context.takeScreenshot("profiles-code");
        context.setScreen(() -> null);

        world.getServer().runOnServer(server -> TestServer.wantIn(server, "lobby", "Lobby", "custom"));
        context.waitFor(client -> Setting.FOG.value().equals("modern"), 100);
        equal("own looks back", "", Profiles.boundFor());

        serversPick();
        context.runOnClient(client -> {
            Bindings.set(Bindings.onServer("local", "1.8"), null);
            Bindings.set(Bindings.everywhere("1.8"), null);
        });
    }

    private static final ServerProfiles.Listed NET = new ServerProfiles.Listed("Net 1.8", "1.8", Map.of("fog", "1.7"));

    /** A game outside the eras, on a profile the server names for it. */
    private void serversPick() {
        context.runOnClient(client -> {
            Bindings.followServer("local", false);
            Bindings.set(Bindings.game("local", "cts"), null);
        });
        world.getServer().runOnServer(server -> {
            TestServer.profiles(server, NET, new ServerProfiles.Listed("CTS", "custom", Map.of("fog", "1.8")));
            TestServer.wantIn(server, "cts", "Combat Test", "custom", "CTS");
            GameContext.Family bedWars = new GameContext.Family("bed_wars", "Bed Wars");
            TestServer.games(server, new GameContext("cts", "Combat Test", "custom", "CTS"), new GameContext("sumo", "Sumo", "1.8"),
                    new GameContext("bw_solo", "Bed Wars Solo", "1.8", null, bedWars), new GameContext("bw_duos", "Bed Wars Doubles", "1.8", null, bedWars));
        });
        context.waitFor(client -> "cts".equals(Link.context() == null ? null : Link.context().id()), 100);
        context.waitTicks(5);
        equal("not followed unasked", "modern", Setting.FOG.value());

        context.setScreen(() -> new BindingsScreen(null));
        context.waitForScreen(BindingsScreen.class);
        context.takeScreenshot("bindings-game");
        equal("only the game in progress", false, context.computeOnClient(client -> shows(client, "Sumo")));
        ScreenChecks.click(context, b -> b.getMessage().getString().equals("All Games..."), "all games");
        equal("a listed game not yet played", true, context.computeOnClient(client -> shows(client, "Sumo: Use 1.8 Based")));
        equal("modes under their family", List.of(true, false), context.computeOnClient(client -> List.of(shows(client, "Bed Wars: Use 1.8 Based"), shows(client, "Solo"))));
        context.takeScreenshot("bindings-all");
        ScreenChecks.search(context, "sum");
        equal("searched", List.of(true, false), context.computeOnClient(client -> List.of(shows(client, "Sumo"), shows(client, "Bed Wars"))));
        ScreenChecks.search(context, "solo");
        equal("a mode finds its family", true, context.computeOnClient(client -> shows(client, "Bed Wars: ")));
        ScreenChecks.search(context, "");
        ScreenChecks.cycle(context, "All Bases");
        equal("filtered to 1.8", List.of(true, false), context.computeOnClient(client -> List.of(shows(client, "Sumo"), shows(client, "Combat Test"))));
        context.takeScreenshot("bindings-filtered");
        ScreenChecks.click(context, b -> b.getMessage().getString().equals("Bed Wars: Use 1.8 Based"), "the family");
        equal("its modes", List.of(true, true), context.computeOnClient(client -> List.of(shows(client, "Solo: Use 1.8 Based"), shows(client, "Doubles: Use 1.8 Based"))));
        ScreenChecks.click(context, b -> b.getMessage().getString().equals("Every Mode: Use 1.8 Based"), "every mode");
        ScreenChecks.click(context, b -> b.getMessage().getString().equals("1.7"), "1.7");
        equal("every mode follows", true, context.computeOnClient(client -> shows(client, "Solo: Use 1.7")));
        context.takeScreenshot("bindings-family");
        context.runOnClient(client -> Setting.MENU_STYLE.set("cuttlefish"));
        context.setScreen(() -> io.github.term4.cuttlefish.screen.ui.GamesPage.all(null));
        context.waitTicks(3);
        equal("tagged and grouped", true, context.computeOnClient(client -> ((io.github.term4.cuttlefish.screen.ui.GamesPage) ScreenChecks.screen(client)).listed().containsAll(List.of("Bed Wars", "Sumo"))));
        context.takeScreenshot("ui-games-all");
        ScreenChecks.press(context, screen -> ((io.github.term4.cuttlefish.screen.ui.GamesPage) screen).fold("Bed Wars"), "the family");
        equal("its modes fold out", true, context.computeOnClient(client -> ((io.github.term4.cuttlefish.screen.ui.GamesPage) ScreenChecks.screen(client)).listed().containsAll(List.of("Solo", "Doubles"))));
        context.takeScreenshot("ui-games-family");
        ScreenChecks.press(context, screen -> ((io.github.term4.cuttlefish.screen.ui.GamesPage) screen).spot("Solo"), "solo");
        equal("a mode drops its choices down", true, context.computeOnClient(client -> ((io.github.term4.cuttlefish.screen.ui.GamesPage) ScreenChecks.screen(client)).menuOpen()));
        context.takeScreenshot("ui-games-mode");
        context.runOnClient(client -> Setting.MENU_STYLE.set(Setting.MENU_STYLE.initial()));
        equal("a mode resolves by its family", Base.era("1.7"), context.computeOnClient(client -> Bindings.resolve("local", new GameContext("bw_solo", "Bed Wars Solo", "1.8"))));
        context.runOnClient(client -> Bindings.set(Bindings.family("local", "bed_wars"), null));
        context.setScreen(() -> new BindingsScreen(null));
        context.waitForScreen(BindingsScreen.class);
        ScreenChecks.click(context, b -> b.getMessage().getString().startsWith("1.8 Based: "), "the 1.8 row");
        equal("the server's 1.8 under 1.8", true, context.computeOnClient(client -> shows(client, "Net 1.8")));
        equal("only 1.8 profiles under 1.8", false, context.computeOnClient(client -> shows(client, "CTS")));
        context.setScreen(() -> new BindingsScreen(null));
        context.waitForScreen(BindingsScreen.class);
        List<CuttlefishApi.State> changes = new CopyOnWriteArrayList<>();
        context.runOnClient(client -> CuttlefishApi.CHANGED.register((before, now) -> changes.add(now)));
        ScreenChecks.click(context, b -> b.getMessage().getString().equals("Server Choices: Off"), "the server's picks");
        context.waitFor(client -> Setting.FOG.value().equals("1.8"), 100);
        context.waitTicks(2);
        equal("the API heard the switch", new CuttlefishApi.Profile("CTS", CuttlefishApi.Source.SERVER, java.util.Optional.of("Combat Test")),
                changes.isEmpty() ? null : changes.getLast().profile());
        equal("and the game", "cts", context.computeOnClient(client -> CuttlefishApi.state().game().map(CuttlefishApi.Game::id).orElse(null)));
        equal("following", true, context.computeOnClient(client -> Bindings.followsServer("local")));
        equal("bound for", "Combat Test", Profiles.boundFor());
        equal("why", "Fog: 1.8\nFrom CTS (Server) while playing Combat Test", context.computeOnClient(client -> Why.line(Setting.FOG).getString()));
        context.takeScreenshot("bindings-followed");

        ScreenChecks.click(context, b -> b.getMessage().getString().equals("Combat Test: Use CTS (Server)"), "the game row");
        context.takeScreenshot("bindings-game-pick");
        ScreenChecks.click(context, b -> b.getMessage().getString().equals("1.7"), "1.7");
        context.waitFor(client -> Setting.FOG.value().equals(Profiles.era("1.7").get("fog")), 100);
        equal("the game's own pick wins", Base.era("1.7"), context.computeOnClient(client -> Bindings.get(Bindings.game("local", "cts"))));
        context.setScreen(() -> null);

        context.runOnClient(client -> {
            Bindings.followServer("local", false);
            Bindings.set(Bindings.game("local", "cts"), null);
        });
        world.getServer().runOnServer(server -> {
            TestServer.wantIn(server, "lobby", "Lobby", "custom");
            TestServer.profiles(server, NET);
        });
        context.waitFor(client -> Setting.FOG.value().equals("modern"), 100);
        context.waitTicks(2);
        equal("a toast says it switched back", true, context.computeOnClient(client -> SwitchToasts.shown()));
        context.takeScreenshot("toast-switched");

        context.runOnClient(client -> {
            Setting.SWITCH_TOASTS.set("false");
            clearToasts();
            Bindings.set(Bindings.game("local", "cts"), Base.era("1.7"));
        });
        world.getServer().runOnServer(server -> TestServer.wantIn(server, "cts", "Combat Test", "custom", "CTS"));
        context.waitFor(client -> Setting.FOG.value().equals(Profiles.era("1.7").get("fog")), 100);
        context.waitTicks(2);
        equal("no toast when they're off", false, context.computeOnClient(client -> SwitchToasts.shown()));
        context.runOnClient(client -> {
            Setting.SWITCH_TOASTS.set("true");
            Bindings.set(Bindings.game("local", "cts"), null);
        });
        world.getServer().runOnServer(server -> TestServer.wantIn(server, "lobby", "Lobby", "custom"));
        context.waitFor(client -> Setting.FOG.value().equals("modern"), 100);
        context.waitTicks(10);
    }

    private static void clearToasts() {
        //? if >=26.2 {
        net.minecraft.client.Minecraft.getInstance().gui.toastManager().clear();
        //?} else {
        /*net.minecraft.client.Minecraft.getInstance().getToastManager().clear();
        *///?}
    }

    private static boolean shows(net.minecraft.client.Minecraft client, String label) {
        return ScreenChecks.labels(client).stream().anyMatch(shown -> shown.contains(label));
    }

    private void offer() {
        context.runOnClient(client -> Setting.apply(Profiles.era("modern")));
        world.getServer().runOnServer(server -> TestServer.profile(server, "Test Network", Map.of("fog", "1.7", "glint", "1.8")));
        context.waitForScreen(io.github.term4.cuttlefish.screen.OfferScreen.class);
        context.takeScreenshot("profile-offer");
        context.runOnClient(client -> Profiles.lend("Test Network", Map.of("fog", "1.7", "glint", "1.8")));
        equal("borrowed fog", "1.7", Setting.FOG.value());
        equal("the lender", "Test Network", Profiles.lender());
        context.runOnClient(client -> Profiles.save("Mine", Map.of("fog", "1.7")));
        context.setScreen(() -> new io.github.term4.cuttlefish.screen.ProfilesScreen(null));
        context.waitForScreen(io.github.term4.cuttlefish.screen.ProfilesScreen.class);
        context.takeScreenshot("profiles");
        rename("Mine", " 2");
        equal("renamed", true, context.computeOnClient(client -> Profiles.saved().contains("Mine 2") && !Profiles.saved().contains("Mine")));
        context.runOnClient(client -> Profiles.delete("Mine 2"));
        context.setScreen(() -> null);
        context.runOnClient(client -> Setting.giveBack());
        equal("given back", "modern", Setting.FOG.value());
        context.runOnClient(client -> Setting.apply(Profiles.era("1.8")));
        equal("pure 1.8 tooltips", "1.8", Setting.TOOLTIPS.value());
        context.runOnClient(client -> Setting.apply(Profiles.era("modern")));
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private void rename(String name, String typed) {
        context.runOnClient(client -> {
            var list = (ObjectSelectionList) ScreenChecks.screen(client).children().stream().filter(ObjectSelectionList.class::isInstance).findFirst().orElseThrow();
            for (Object row : list.children())
                if (((ObjectSelectionList.Entry) row).getNarration().getString().contains(name)) list.setSelected((ObjectSelectionList.Entry) row);
        });
        ScreenChecks.click(context, b -> b.getMessage().getString().equals("Rename"), "rename");
        context.waitFor(client -> ScreenChecks.screen(client) != null && ScreenChecks.screen(client).getTitle().getString().equals("Rename Profile"), 40);
        context.getInput().typeChars(typed);
        context.waitTicks(2);
        context.takeScreenshot("profile-rename");
        ScreenChecks.click(context, b -> b.getMessage().getString().equals("Save"), "save");
        context.waitForScreen(io.github.term4.cuttlefish.screen.ProfilesScreen.class);
    }

    private void indicator() {
        context.runOnClient(client -> Setting.ATTACK_INDICATOR.set("server"));
        context.runOnClient(client -> client.options.attackIndicator().set(AttackIndicatorStatus.CROSSHAIR));
        java.awt.image.BufferedImage shown = indicatorShot("shown");
        context.runOnClient(client -> Setting.SERVER_LOOKS.set("false"));
        rules("attack_indicator_off");
        java.awt.image.BufferedImage refused = indicatorShot("refused");
        context.runOnClient(client -> client.player.connection.sendCommand("cf set server_looks true"));
        context.waitTicks(5);
        java.awt.image.BufferedImage hidden = indicatorShot("hidden");
        rules();
        atMost("server looks not allowed", 7, changed(shown, refused));
        atLeast("attack_indicator_off hides it", 8, changed(shown, hidden));
    }

    private void looksPrompt() {
        context.runOnClient(client -> client.player.connection.sendCommand("cf set server_looks ask"));
        context.waitForScreen(net.minecraft.client.gui.screens.ConfirmScreen.class);
        context.takeScreenshot("server-looks-prompt");
        ScreenChecks.click(context, b -> b.getMessage().getString().equals("Yes"), "Yes");
        context.waitTicks(3);
        equal("allowed from the prompt", true, context.computeOnClient(client -> Link.looksAllowed()));
        equal("the prompt closes", true, context.computeOnClient(client -> ScreenChecks.screen(client) == null));
        rules();
    }

    private void placeSound() {
        context.runOnClient(client -> Setting.PLACE_SOUND.set("modern"));
        rules("server_place_sound");
        equal("offered, not taken", List.of(), TestServer.acked);
        context.runOnClient(client -> Setting.PLACE_SOUND.set("1.8"));
        context.waitTicks(5);
        equal("taken by the look", List.of("server_place_sound"), TestServer.acked);
        choose("false");
        equal("refusing rules keeps it", List.of("server_place_sound"), TestServer.acked);
        equal("nothing held", false, context.computeOnClient(client -> Link.held()));
        choose("true");
        rules();
        equal("not offered, not taken", false, Rule.SERVER_PLACE_SOUND.on());
        context.runOnClient(client -> Setting.PLACE_SOUND.set("modern"));
    }

    private java.awt.image.BufferedImage indicatorShot(String name) {
        context.runOnClient(client -> client.player.resetAttackStrengthTicker());
        context.waitTicks(1);
        java.awt.image.BufferedImage all = shot("indicator", name);
        return all.getSubimage(all.getWidth() / 2 - 24, all.getHeight() / 2, 48, 40);
    }

    private void picks() {
        Map<String, Map<String, Double>> rules = Map.of("legacy_sneak_height", Map.of(), "sprint_off", Map.of());
        offer(rules, Map.of("legacy_sneak_height", Map.of("ease", List.of(0.0, 0.4)), "sprint_off", Map.of("on", List.of(1.0, 0.0))));
        pick("legacy_sneak_height", "ease", 0.4);
        pick("sprint_off", "on", 0.0);
        near("picked 1.7", 0.4, Rule.LEGACY_SNEAK_HEIGHT.get("ease"));
        equal("picked off", List.of("legacy_sneak_height"), Rule.active());
        equal("the server is told", List.of("legacy_sneak_height"), TestServer.acked);
        equal("with the pick", 0.4, TestServer.running.get("legacy_sneak_height").get("ease"));

        context.setScreen(() -> new RulesScreen(null));
        context.waitForScreen(RulesScreen.class);
        context.waitTicks(2);
        equal("a button per pick but the ease, on the Camera page", 1L, context.computeOnClient(client -> ScreenChecks.buttons(ScreenChecks.screen(client)).count()));
        context.takeScreenshot("rules-picks");
        context.setScreen(() -> new SettingsScreen(null, Setting.Group.CAMERA));
        context.waitForScreen(SettingsScreen.class);
        context.waitTicks(2);
        // the sneak camera row has the only other 1.8
        equal("the eye drop only under Advanced", 1L, context.computeOnClient(client -> ScreenChecks.labels(client).stream().filter("1.8"::equals).count()));
        ScreenChecks.click(context, b -> b.getMessage().getString().startsWith("Advanced"), "the Advanced switch");
        ScreenChecks.scrollDown(context);
        equal("then shown", 2L, context.computeOnClient(client -> ScreenChecks.labels(client).stream().filter("1.8"::equals).count()));
        context.takeScreenshot("customize-camera-picks");
        // the sneak camera row above has a 1.8 too
        ScreenChecks.click(context, b -> b.getMessage().getString().equals("1.8"), "the offered 1.8 eye drop", true);
        near("picked on the Camera page", 0.0, Rule.LEGACY_SNEAK_HEIGHT.get("ease"));
        ScreenChecks.click(context, b -> b.getMessage().getString().equals("1.7"), "the offered 1.7 eye drop", true);
        near("picked back", 0.4, Rule.LEGACY_SNEAK_HEIGHT.get("ease"));
        ScreenChecks.click(context, b -> b.getMessage().getString().startsWith("Advanced"), "the Advanced switch");
        context.setScreen(() -> null);

        offer(rules, Map.of("legacy_sneak_height", Map.of("ease", List.of(0.0))));
        near("no longer offered", 0.0, Rule.LEGACY_SNEAK_HEIGHT.get("ease"));
        equal("not offered off", List.of("legacy_sneak_height", "sprint_off"), Rule.active());
        offer(rules, Map.of("legacy_sneak_height", Map.of("ease", List.of(0.0, 0.4))));
        near("kept for this server", 0.4, Rule.LEGACY_SNEAK_HEIGHT.get("ease"));
        pick("legacy_sneak_height", "ease", 0.0);
        pick("sprint_off", "on", 1.0);
        rules();
    }

    private void offer(Map<String, Map<String, Double>> rules, Map<String, Map<String, List<Double>>> choices) {
        int seq = world.getServer().computeOnServer(server -> TestServer.want(server, rules, choices));
        context.waitFor(client -> TestServer.ackSeq == seq, 100);
        context.waitTicks(2);
    }

    private void pick(String rule, String key, double value) {
        context.runOnClient(client -> Link.pick(rule, key, value));
        context.waitTicks(5);
    }

    private void sprint() {
        server("gamemode survival @a");
        server("give @a bow");
        server("give @a arrow 64");
        context.waitTicks(5);
        sprints("modern", true, () -> {});
        rules("sprint_off");
        sprints("sprint_off", false, () -> {});

        rules();
        sprints("modern sneak", true, () -> context.getInput().holdKey(o -> o.keyShift));
        rules("sprint_sneak");
        sprints("sprint_sneak standing", true, () -> {});
        sprints("sprint_sneak", false, () -> context.getInput().holdKey(o -> o.keyShift));

        rules();
        sprints("modern item use", true, this::drawBow);
        rules("sprint_item_use");
        sprints("sprint_item_use idle", true, () -> {});
        sprints("sprint_item_use", false, this::drawBow);
        rules();
        server("gamemode creative @a");
    }

    private void drawBow() {
        context.getInput().holdKey(o -> o.keyUse);
        context.waitTicks(2);
        equal("drawing the bow", true, player(LocalPlayer::isUsingItem));
    }

    private void sprints(String what, boolean expected, Runnable during) {
        server("tp @a 0.5 ~ 0.5 0 0");
        context.waitTicks(3);
        context.getInput().holdKey(o -> o.keyUp);
        context.getInput().holdKey(o -> o.keySprint);
        context.waitTicks(4);
        during.run();
        context.waitTicks(4);
        equal(what, expected, player(LocalPlayer::isSprinting));
        context.getInput().releaseKey(o -> o.keyUse);
        context.getInput().releaseKey(o -> o.keyShift);
        context.getInput().releaseKey(o -> o.keySprint);
        context.getInput().releaseKey(o -> o.keyUp);
        context.waitTicks(10);
    }

    // a box whose edge is 0.05 beside the crosshair
    private void aim() {
        server("tp @a 0.5 ~ 0.5 0 0");
        server("execute at @p run summon interaction 1.05 ~ 2.5 {width:1f,height:2f}");
        context.waitTicks(5);
        equal("modern aim", false, aimsAtEntity());
        rules("pick_margin");
        equal("pick_margin aim", true, aimsAtEntity());
    }

    private void attackOrder() {
        listen(packet -> {
            String name = packet.getClass().getSimpleName();
            if (name.contains("Swing") || name.contains("Punch")) sent.add("swing");
            if (name.contains("Attack") || name.contains("Interact")) sent.add("attack");
        });
        equal("modern attack", List.of("attack", "swing"), click());
        rules("pick_margin", "legacy_attack");
        equal("legacy_attack", List.of("swing", "attack"), click());
        server("kill @e[type=interaction]");
        context.waitTicks(5);
        equal("legacy_attack on air", List.of("swing"), click());
        rules();
        equal("modern on air", List.of("swing"), click());
    }

    private List<String> click() {
        context.waitTicks(12);
        sent.clear();
        context.getInput().pressKey(o -> o.keyAttack);
        context.waitTicks(3);
        return List.copyOf(sent);
    }

    private void knockbackSword() {
        server("item replace entity @a weapon.mainhand with diamond_sword[enchantments={knockback:2}]");
        context.waitTicks(5);
        near("modern Knockback sword", 0.5, speedAfterHit());
        rules("legacy_attack");
        near("1.8 Knockback sword", 0.3, speedAfterHit());
        server("item replace entity @a weapon.mainhand with diamond_sword");
        context.waitTicks(5);
        near("1.8 plain sword", 0.5, speedAfterHit());
        rules();
    }

    private void fireballHit() {
        equal("modern fireball hit keeps the sprint", List.of(0.5, 1.0), fireballHitLeaves());
        rules("legacy_attack");
        equal("1.8 fireball hit slows as a knockback hit", List.of(0.3, 0.0), fireballHitLeaves());
        rules();
    }

    /** The run left after a sprinting hit on a fireball, and 1 while still sprinting. */
    private List<Double> fireballHitLeaves() {
        return context.computeOnClient(client -> {
            //? if >=26.2 {
            var fireball = net.minecraft.world.entity.EntityTypes.FIREBALL.create(client.level, net.minecraft.world.entity.EntitySpawnReason.LOAD);
            //?} else {
            /*var fireball = net.minecraft.world.entity.EntityType.FIREBALL.create(client.level, net.minecraft.world.entity.EntitySpawnReason.LOAD);
            *///?}
            LocalPlayer self = client.player;
            Vec3 before = self.getDeltaMovement();
            self.setSprinting(true);
            self.setDeltaMovement(0.5, 0, 0);
            self.attack(fireball);
            List<Double> left = List.of(Math.round(self.getDeltaMovement().x * 1000) / 1000.0, self.isSprinting() ? 1.0 : 0.0);
            self.setSprinting(false);
            self.setDeltaMovement(before);
            return left;
        });
    }

    private double speedAfterHit() {
        return context.computeOnClient(client -> {
            RemotePlayer target = new RemotePlayer(client.level, new GameProfile(UUID.randomUUID(), "Target"));
            Vec3 before = client.player.getDeltaMovement();
            client.player.setDeltaMovement(0.5, 0, 0);
            client.player.attack(target);
            double after = client.player.getDeltaMovement().x;
            client.player.setDeltaMovement(before);
            return after;
        });
    }

    private void crits() {
        context.runOnClient(client -> Setting.CRIT_PARTICLES.set("server"));
        equal("modern crit", List.of(1, 0), emitters(false, "diamond_sword"));
        equal("modern crit on a sprint", List.of(0, 0), emitters(true, "diamond_sword"));
        equal("modern Sharpness", List.of(1, 0), emitters(false, "diamond_sword[enchantments={sharpness:1}]"));
        rules("legacy_crits");
        equal("legacy_crits", List.of(1, 0), emitters(false, "diamond_sword"));
        equal("legacy_crits on a sprint", List.of(1, 0), emitters(true, "diamond_sword"));
        equal("legacy_crits with Sharpness", List.of(2, 1), emitters(true, "diamond_sword[enchantments={sharpness:1}]"));
        context.runOnClient(client -> Setting.CRIT_PARTICLES.set("modern"));
        equal("the player's Modern over legacy_crits", List.of(0, 0), emitters(true, "diamond_sword"));
        context.runOnClient(client -> Setting.CRIT_PARTICLES.set("server"));
        rules();
        context.runOnClient(client -> Setting.ALWAYS_SHARP.set("true"));
        equal("always sharp", List.of(2, 1), emitters(false, "diamond_sword"));
        server("clear @a");
        equal("always sharp with a fist", List.of(2, 1), emitters(false, "air"));
        //? if >=26.2 {
        equal("always sharp on a mob", 1, sparkles(net.minecraft.world.entity.EntityTypes.COW));
        equal("always sharp on a boat", 1, sparkles(net.minecraft.world.entity.EntityTypes.OAK_BOAT));
        //?} else {
        /*equal("always sharp on a mob", 1, sparkles(EntityType.COW));
        equal("always sharp on a boat", 1, sparkles(EntityType.OAK_BOAT));
        *///?}
        context.runOnClient(client -> Setting.ALWAYS_SHARP.set("false"));
        server("clear @a");
    }

    /** How many bodies start to sparkle at a hit while falling, then at one on the ground. */
    private List<Integer> emitters(boolean sprint, String sword) {
        server("item replace entity @a weapon.mainhand with " + sword);
        List<Integer> found = new ArrayList<>();
        for (boolean falls : new boolean[]{true, false}) {
            context.waitTicks(20);
            found.add(context.computeOnClient(client -> {
                RemotePlayer target = new RemotePlayer(client.level, new GameProfile(UUID.randomUUID(), "Target"));
                LocalPlayer self = client.player;
                Vec3 motion = self.getDeltaMovement();
                boolean ground = self.onGround();
                int before = emitters(client);
                self.setOnGround(!falls);
                self.fallDistance = falls ? 1 : 0;
                self.setSprinting(sprint);
                self.attack(target);
                self.setSprinting(false);
                self.fallDistance = 0;
                self.setOnGround(ground);
                self.setDeltaMovement(motion);
                return emitters(client) - before;
            }));
        }
        return found;
    }

    private int sparkles(EntityType<?> type) {
        return context.computeOnClient(client -> {
            Entity target = type.create(client.level, EntitySpawnReason.LOAD);
            int before = emitters(client);
            client.player.attack(target);
            return emitters(client) - before;
        });
    }

    private static int emitters(Minecraft client) {
        try {
            var field = ParticleEngine.class.getDeclaredField("trackingEmitters");
            field.setAccessible(true);
            return ((Collection<?>) field.get(client.particleEngine)).size();
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
    }

    private void explosionPush() {
        Vec3 before = player(p -> p.getDeltaMovement());
        world.getServer().runOnServer(server -> TestServer.push(server, 0, 5, 0));
        context.waitTick();
        context.waitTick();
        equal("explosion_push", true, player(p -> p.getDeltaMovement().y > 2));
        context.runOnClient(client -> client.player.setDeltaMovement(before));
    }

    private void velocity() {
        server("execute at @p run summon interaction ~ ~ ~5");
        context.waitTicks(5);
        int id = context.computeOnClient(client -> {
            for (Entity entity : client.level.entitiesForRendering()) if (entity instanceof Interaction) return entity.getId();
            throw new AssertionError("no interaction entity");
        });
        HandlerSaw.motion = null;
        world.getServer().runOnServer(server -> TestServer.velocity(server, id, 2891, -4000, 1));
        context.waitTicks(3);
        Vec3 exact = new Vec3(2891 / 8000.0, -0.5, 1 / 8000.0);
        equal("velocity_shorts", exact, context.computeOnClient(client -> client.level.getEntity(id).getDeltaMovement()));
        equal("velocity_shorts through the native handler", exact, HandlerSaw.motion);
    }

    private boolean aimsAtEntity() {
        context.waitTicks(3);
        return context.computeOnClient(client -> client.hitResult instanceof EntityHitResult);
    }
}
