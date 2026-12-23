package io.github.term4.cuttlefish.profile;

import io.github.term4.cuttlefish.Cuttlefish;
import io.github.term4.cuttlefish.Setting;
import io.github.term4.cuttlefish.rule.Rule;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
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
    void resetsGoToTheBase() {
        Profiles.use(Base.era("1.7"));
        Setting.FOG.set("modern");
        Setting.GLINT.set("modern");
        assertEquals(2, Profiles.changes());
        Profiles.reset(Setting.FOG);
        assertEquals("1.7", Setting.FOG.value());
        assertEquals(1, Profiles.changes());
        Profiles.revert();
        assertEquals(0, Profiles.changes());
        assertEquals("1.7", Setting.GLINT.value());

        Profiles.factoryReset();
        assertEquals(Base.era("modern"), Profiles.base());
        for (Setting setting : Setting.values()) if (setting.look()) assertEquals(setting.initial(), setting.value(), setting.id());
    }

    @Test
    void savingChangesTheBase() {
        Profiles.use(Base.era("1.8"));
        Setting.FOG.set("1.7");
        assertFalse(Profiles.saveChanges(), "a built-in never changes");
        assertTrue(Profiles.saveAs("Mine"));
        assertEquals(Base.saved("Mine"), Profiles.base());
        assertEquals(0, Profiles.changes());

        Setting.GLINT.set("1.7");
        assertEquals(1, Profiles.changes());
        assertTrue(Profiles.saveChanges());
        assertEquals(0, Profiles.changes());
        assertEquals("1.7", Profiles.load("Mine").get("glint"));

        Profiles.delete("Mine");
        assertEquals(Base.Kind.ERA, Profiles.base().kind(), "a deleted base falls back");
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
        Setting.GLINT.set("1.7");
        Profiles.keep();
        assertEquals(Base.saved("Test Network"), Profiles.base());
        assertEquals(Map.of("fog", "1.7"), Profiles.load("Test Network"), "the server's, not the visit's changes");
        assertEquals(1, Profiles.changes());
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
            assertTrue(Setting.ESCAPE.on());
        });
        assertEquals("modern", Setting.FOG.value());
        assertFalse(Setting.ESCAPE.on());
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
}
