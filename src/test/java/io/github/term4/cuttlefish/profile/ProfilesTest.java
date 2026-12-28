package io.github.term4.cuttlefish.profile;

import io.github.term4.cuttlefish.Cuttlefish;
import io.github.term4.cuttlefish.Setting;
import io.github.term4.cuttlefish.api.CuttlefishApi;
import io.github.term4.cuttlefish.link.Why;
import io.github.term4.cuttlefish.protocol.GameContext;
import io.github.term4.cuttlefish.protocol.ServerProfiles;
import io.github.term4.cuttlefish.rule.Rule;
import io.github.term4.cuttlefish.screen.Texts;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProfilesTest {

    @TempDir
    Path dir;

    @BeforeEach
    void fresh() {
        Cuttlefish.config(dir);
        Bindings.load(dir.resolve("bindings.properties"));
        Bindings.unpin();
        Profiles.list(List.of());
        Setting.apply(Profiles.era("modern"));
        Setting.base("");
    }

    @AfterEach
    void clean() {
        Profiles.giveBack();
        Setting.apply(Profiles.era("modern"));
        Setting.base("");
        Cuttlefish.config(null);
    }

    @Test
    void oldFileFindsItsBase() {
        Setting.apply(Profiles.era("1.8"));
        assertEquals(Base.era("1.8"), Profiles.base());
        assertEquals("era:1.8", Setting.base(), "kept once found");
        assertEquals(0, Profiles.changes());

        Setting.base("");
        Setting.FOG.set("1.7");
        assertEquals(Base.era("1.8"), Profiles.base(), "no match: the nearest era");
        assertTrue(Profiles.modified(Setting.FOG));
        assertEquals("1.8", Profiles.baseValue(Setting.FOG));
        assertEquals(1, Profiles.changes());
    }

    @Test
    void editsSaveThemselves() {
        Profiles.use(Base.era("1.8"));
        Profiles.edit(Setting.FOG, "1.7");
        assertEquals(Base.saved("Custom 1.8"), Profiles.base(), "a preset is copied first");
        assertEquals("1.7", Profiles.load("Custom 1.8").get("fog"));
        assertEquals(0, Profiles.changes());

        Profiles.edit(Setting.GLINT, "1.7");
        assertEquals("1.7", Profiles.load("Custom 1.8").get("glint"));

        Profiles.use(Base.era("1.8"));
        Profiles.edit(Setting.FOG, "modern");
        assertEquals(Base.saved("Custom 1.8 2"), Profiles.base(), "an earlier copy is never written over");

        Profiles.delete("Custom 1.8 2");
        assertEquals(Base.Kind.ERA, Profiles.base().kind(), "a deleted base falls back");
    }

    @Test
    void newProfileCopiesItsSource() {
        assertTrue(Profiles.create("Mine", Base.era("1.8")));
        assertEquals(Base.saved("Mine"), Profiles.base());
        assertEquals(Profiles.era("1.8").get("fog"), Setting.FOG.value());
        assertFalse(Profiles.create("MINE", Base.era("modern")), "a taken name, in any case");
        assertFalse(Profiles.create(".hidden", Base.era("modern")));
    }

    @Test
    void whyNamesTheSource() {
        assertNull(Why.look(Setting.FOG), "the player's own");
        Profiles.follow(Base.era("1.8"), "Bridge");
        assertEquals(new Why.Reason("bound", List.of(Texts.base(Base.era("1.8")), "Bridge")), Why.look(Setting.FOG));
        Profiles.follow(null, "");
        assertNull(Why.look(Setting.FOG));
        Profiles.lend("Test Network", Map.of("fog", "1.7"));
        assertEquals(new Why.Reason("lent", List.of()), Why.look(Setting.FOG));
    }

    @Test
    void knownGamesKept() {
        Bindings.know("net", "Net", List.of(new GameContext("sumo", "Sumo", "1.8"), new GameContext("cts", "Combat Test", "custom", "CTS")));
        assertEquals(List.of(new GameContext("cts", "Combat Test", "custom", "CTS"), new GameContext("sumo", "Sumo", "1.8")), Bindings.known("net"));
        assertEquals(List.of("net"), Bindings.knownServers());
        assertEquals("Net", Bindings.label("net"));

        Bindings.know("net", "Net", List.of(new GameContext("sumo", "Sumo", "1.8")));
        assertEquals(List.of(new GameContext("sumo", "Sumo", "1.8")), Bindings.known("net"), "a game the server dropped goes");
        Bindings.load(dir.resolve("bindings.properties"));
        assertEquals(List.of(new GameContext("sumo", "Sumo", "1.8")), Bindings.known("net"), "saved");
    }

    @Test
    void apiReadsTheProfile() {
        Profiles.use(Base.era("1.8"));
        CuttlefishApi.State state = CuttlefishApi.state();
        assertEquals(new CuttlefishApi.Profile("1.8", CuttlefishApi.Source.BUILT_IN, Optional.empty()), state.profile());
        assertEquals(Optional.of(Setting.FOG.value()), CuttlefishApi.look("fog"));
        assertEquals(Setting.FOG.value(), state.looks().get("fog"));
        assertEquals(Optional.empty(), CuttlefishApi.look("server_rules"), "a switch, not a look");
        assertFalse(state.looks().containsKey("server_rules"));
        assertEquals(Optional.empty(), state.game());
    }

    @Test
    void familyBelowItsModes() {
        GameContext solo = new GameContext("bw_solo", "Bed Wars Solo", "1.8", null, new GameContext.Family("bed_wars", "Bed Wars"));
        Bindings.know("net", "Net", List.of(solo));
        assertEquals(List.of(solo), Bindings.known("net"));
        GameContext playing = new GameContext("bw_solo", "Bed Wars Solo", "1.8");
        Bindings.set(Bindings.family("net", "bed_wars"), Base.era("1.7"));
        assertEquals(Base.era("1.7"), Bindings.resolve("net", playing), "the family, looked up from the list");
        Bindings.set(Bindings.game("net", "bw_solo"), Base.era("modern"));
        assertEquals(Base.era("modern"), Bindings.resolve("net", playing), "the mode's own pick first");
    }

    @Test
    void renameCarriesBaseAndBindings() {
        Profiles.use(Base.era("1.8"));
        Profiles.edit(Setting.FOG, "1.7");
        Bindings.set(Bindings.everywhere("1.8"), Base.saved("Custom 1.8"));
        Profiles.save("Other", Map.of());

        assertFalse(Profiles.rename("Custom 1.8", "other"), "another profile's name, in any case");
        assertTrue(Profiles.rename("Custom 1.8", "Bridge"));
        assertEquals(List.of("Bridge", "Other"), Profiles.saved());
        assertEquals(Base.saved("Bridge"), Profiles.base());
        assertEquals(Base.saved("Bridge"), Bindings.get(Bindings.everywhere("1.8")));
        assertEquals("1.7", Profiles.load("Bridge").get("fog"));

        assertTrue(Profiles.rename("Bridge", "BRIDGE"), "case only");
        assertEquals(List.of("BRIDGE", "Other"), Profiles.saved());
    }

    @Test
    void renameWhileBorrowed() {
        Profiles.save("Mine", Map.of("fog", "1.7"));
        Profiles.save("Alike", Map.of("fog", "1.7")); // the fallback for a lost base would find this first
        Profiles.use(Base.saved("Mine"));
        Profiles.lend("server", Map.of());
        assertTrue(Profiles.rename("Mine", "Kept"));
        Profiles.giveBack();
        assertEquals(Base.saved("Kept"), Profiles.base());
    }

    @Test
    void revertUndoesSinceTheMark() {
        Profiles.use(Base.era("1.7"));
        Profiles.Mark opened = Profiles.mark();
        Profiles.edit(Setting.FOG, "modern");
        Profiles.edit(Setting.GLINT, "modern");
        assertEquals(2, opened.changes());
        assertTrue(opened.holds(), "the copy it made is still the same profile");
        Profiles.edit(Setting.FOG, opened.value(Setting.FOG));
        assertEquals(1, opened.changes());
        Profiles.undo(opened);
        assertEquals(0, opened.changes());
        assertEquals(Base.era("1.7"), Profiles.base());
        assertFalse(Profiles.saved().contains("Custom 1.7"), "the copy goes too");

        assertTrue(Profiles.saveAs("Mine"));
        opened = Profiles.mark();
        Profiles.edit(Setting.FOG, "modern");
        Profiles.undo(opened);
        assertEquals("1.7", Setting.FOG.value());
        assertEquals("1.7", Profiles.load("Mine").get("fog"), "written back");
        assertTrue(Profiles.saved().contains("Mine"), "only copies are deleted");

        Profiles.use(Base.era("modern"));
        assertFalse(opened.holds(), "another profile");

        Profiles.factoryReset();
        assertEquals(Base.era("modern"), Profiles.base());
        for (Setting setting : Setting.values()) if (setting.look()) assertEquals(setting.initial(), setting.value(), setting.id());
    }

    @Test
    void settleSavesWhatAnOldFileLeft() {
        Profiles.use(Base.era("1.8"));
        assertTrue(Profiles.saveAs("Mine"));
        Setting.GLINT.set("modern");
        assertEquals(1, Profiles.changes());
        Profiles.settle();
        assertEquals(0, Profiles.changes());
        assertEquals("modern", Profiles.load("Mine").getOrDefault("glint", "modern"));
    }

    @Test
    void aLentLookComesBack() throws IOException {
        Profiles.use(Base.era("1.8"));
        Profiles.lend("Test Network", Map.of("fog", "1.7"));
        assertEquals(Base.lent("Test Network"), Profiles.base());
        assertEquals("1.7", Setting.FOG.value());
        assertTrue(Files.readString(dir.resolve("cuttlefish.properties")).contains("base=era\\:1.8"), "the file keeps the player's own");
        Profiles.giveBack();
        assertEquals(Base.era("1.8"), Profiles.base());
        assertEquals("1.8", Setting.FOG.value());

        Profiles.lend("Test Network", Map.of("fog", "1.7"));
        Profiles.edit(Setting.GLINT, "1.7");
        assertFalse(Files.readString(dir.resolve("cuttlefish.properties")).contains("glint=1.7"), "a visit's edit stays the visit's");
        Profiles.keep();
        assertEquals(Base.saved("Test Network"), Profiles.base());
        assertEquals(Map.of("fog", "1.7", "glint", "1.7"), Profiles.load("Test Network"), "what the player sees");
        assertEquals(0, Profiles.changes());
    }

    @Test
    void importsAreNamed() {
        Profiles.use(Base.era("1.8"));
        assertEquals("PvP", Profiles.importCode(ProfileCode.encode("PvP", Map.of("fog", "1.7"))));
        assertEquals(Base.saved("PvP"), Profiles.base());
        assertEquals("1.7", Setting.FOG.value());
        assertEquals("PvP 2", Profiles.importCode(ProfileCode.encode("PvP", Map.of())));
        assertEquals("Imported", Profiles.importCode(ProfileCode.encode(Map.of("glint", "1.8"))), "a code from before");
        assertNull(Profiles.importCode("hello"));

        ProfileCode.Shared shared = ProfileCode.decode(Profiles.code());
        assertEquals("Imported", shared.name());
        assertEquals("1.8", shared.looks().get("glint"));
    }

    @Test
    void previewSetsNothing() throws IOException {
        Path file = dir.resolve("cuttlefish.properties");
        String before = Files.exists(file) ? Files.readString(file) : "";
        AtomicInteger told = new AtomicInteger();
        Setting.watch(setting -> told.incrementAndGet());
        Setting.preview(Profiles.era("1.7"), () -> {
            assertEquals("1.7", Setting.FOG.value());
            assertFalse(Setting.COOLDOWN_DIP.on());
        });
        assertEquals("modern", Setting.FOG.value());
        assertTrue(Setting.COOLDOWN_DIP.on());
        assertEquals(0, told.get());
        assertEquals(before, Files.exists(file) ? Files.readString(file) : "", "nothing saved");
    }

    @Test
    void serverOrOwnLook() {
        Rule.set(Map.of());
        assertEquals("server", Setting.CRIT_PARTICLES.value());
        assertFalse(Rule.LEGACY_CRITS.shown());
        Rule.set(Map.of("legacy_crits", Map.of()));
        assertTrue(Rule.LEGACY_CRITS.shown(), "the server's");
        Setting.CRIT_PARTICLES.set("modern");
        assertFalse(Rule.LEGACY_CRITS.shown(), "the player's own, over the server's");
        Rule.set(Map.of());
        Setting.CRIT_PARTICLES.set("1.8");
        assertTrue(Rule.LEGACY_CRITS.shown(), "the player's own, with no server");
        Setting.CRIT_PARTICLES.set("server");
        assertFalse(Setting.SERVER_LOOKS.look(), "not in profiles");
    }

    @Test
    void baseText() {
        for (Base base : new Base[]{Base.era("1.7"), Base.saved("a: b"), Base.lent("play.example.net")})
            assertEquals(base, Base.decode(base.encode()));
        assertNull(Base.decode("era:1.6"));
        assertNull(Base.decode("nonsense"));
        assertNull(Base.decode("saved:"));
    }

    private static final GameContext BRIDGE = new GameContext("bridge", "Bridge", "1.8");

    @Test
    void mostSpecificWins() {
        assertNull(Bindings.resolve("net", BRIDGE));
        Bindings.set(Bindings.everywhere("1.8"), Base.era("1.7"));
        assertEquals(Base.era("1.7"), Bindings.resolve("net", BRIDGE));
        Bindings.set(Bindings.onServer("net", "1.8"), Base.era("modern"));
        assertEquals(Base.era("modern"), Bindings.resolve("net", BRIDGE));
        Bindings.set(Bindings.game("net", "bridge"), Base.saved("Gone"));
        assertEquals(Base.era("modern"), Bindings.resolve("net", BRIDGE), "a deleted profile is skipped");

        Profiles.list(List.of(new ServerProfiles.Listed("Net 1.8", "1.8", Map.of("fog", "1.7"))));
        Bindings.set(Bindings.game("net", "bridge"), Base.server("Net 1.8"));
        assertEquals(Base.server("Net 1.8"), Bindings.resolve("net", BRIDGE));
        Map<String, String> listed = Profiles.looks(Base.server("Net 1.8"));
        assertEquals("1.7", listed.get("fog"));
        assertEquals(Profiles.era("1.8").get("glint"), listed.get("glint"), "the rest is the era's");

        assertEquals(Base.era("1.7"), Bindings.resolve("other", BRIDGE));
        assertNull(Bindings.resolve("net", null));
    }

    @Test
    void serversPick() {
        GameContext cts = new GameContext("cts", "Combat Test", "custom", "CTS");
        Profiles.list(List.of(new ServerProfiles.Listed("CTS", "custom", Map.of("fog", "1.7"))));
        Bindings.set(Bindings.everywhere("1.8"), Base.era("1.8"));
        assertNull(Bindings.resolve("net", cts), "not followed until the player says so");

        Bindings.followServer("net", true);
        assertEquals(Base.server("CTS"), Bindings.resolve("net", cts));
        assertNull(Bindings.resolve("other", cts), "per server");
        assertEquals(Base.era("1.8"), Bindings.resolve("net", BRIDGE), "a game naming none keeps its era's");

        Bindings.set(Bindings.game("net", "cts"), Base.era("modern"));
        assertEquals(Base.era("modern"), Bindings.resolve("net", cts), "the player's pick for the game wins");
        Bindings.set(Bindings.game("net", "cts"), null);

        Profiles.list(List.of());
        assertNull(Bindings.resolve("net", cts), "a profile the server stopped listing");
    }

    @Test
    void bindingFollowsTheGame() {
        Bindings.set(Bindings.everywhere("1.8"), Base.era("1.8"));
        Profiles.follow(Bindings.resolve("net", BRIDGE), "Bridge");
        assertEquals(Profiles.era("1.8").get("glint"), Setting.GLINT.value());
        assertEquals("Bridge", Profiles.boundFor());

        Profiles.edit(Setting.FOG, "1.7");
        assertEquals(Base.saved("Custom 1.8"), Profiles.base());
        assertEquals(Base.saved("Custom 1.8"), Bindings.get(Bindings.everywhere("1.8")), "the binding follows the copy");

        Profiles.follow(null, "");
        assertEquals("modern", Setting.FOG.value(), "the player's own come back");
        assertEquals("", Profiles.boundFor());
        assertEquals("1.7", Profiles.load("Custom 1.8").get("fog"));

        Profiles.follow(Bindings.resolve("net", BRIDGE), "Bridge");
        assertEquals("1.7", Setting.FOG.value());
    }

    @Test
    void aPinHolds() {
        Bindings.set(Bindings.everywhere("1.8"), Base.era("1.8"));
        Profiles.follow(Bindings.resolve("net", BRIDGE), "Bridge");
        Profiles.giveBack();
        assertEquals("modern", Setting.FOG.value());
        Profiles.follow(Bindings.resolve("net", BRIDGE), "Bridge");
        assertEquals("modern", Setting.FOG.value(), "picked by hand this visit");
        Bindings.unpin();
        Profiles.follow(Bindings.resolve("net", BRIDGE), "Bridge");
        assertEquals(Profiles.era("1.8").get("fog"), Setting.FOG.value());
    }
}
