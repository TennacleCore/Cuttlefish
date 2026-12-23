package io.github.term4.cuttlefish;

import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SettingTest {

    @TempDir
    Path dir;

    @AfterEach
    void initial() { Setting.load(dir.resolve("none")); }

    @Test
    void keepsWhatWasSaved() throws IOException {
        Path file = dir.resolve("cuttlefish.properties");
        Setting.load(file);
        assertTrue(Setting.SMOOTH_PARTICLES.on());

        Files.writeString(file, "smooth_particles=false\nsneak_camera=1.7\nfrom_the_future=true\n");
        Setting.load(file);
        assertFalse(Setting.SMOOTH_PARTICLES.on());

        Path again = dir.resolve("again");
        Setting.save(again);
        Setting.load(dir.resolve("none"));
        assertTrue(Setting.SMOOTH_PARTICLES.on());
        assertEquals("server", Setting.SNEAK_CAMERA.value());
        Setting.load(again);
        assertFalse(Setting.SMOOTH_PARTICLES.on());
        assertEquals("1.7", Setting.SNEAK_CAMERA.value());
    }

    @Test
    void numbersSnapToTheirSteps() throws IOException {
        Path file = Files.writeString(dir.resolve("numbers"), "swing_speed=2.04\nitem_scale=9\nitem_x=-0.3\nitem_y=up\n");
        Setting.load(file);
        assertEquals("2", Setting.SWING_SPEED.value());
        assertEquals("1", Setting.ITEM_SCALE.value());
        assertEquals("-0.3", Setting.ITEM_X.value());
        assertEquals("0", Setting.ITEM_Y.value());
        assertThrows(IllegalArgumentException.class, () -> Setting.ITEM_SCALE.set("3"));
    }

    @Test
    void nonsenseIsTheDefault() throws IOException {
        Path file = Files.writeString(dir.resolve("bad"), "smooth_particles=maybe\nsneak_camera=1.6");
        Setting.load(file);
        assertTrue(Setting.SMOOTH_PARTICLES.on());
        assertEquals("server", Setting.SNEAK_CAMERA.value());
    }

    @Test
    void codeRoundTrips() {
        Map<String, String> looks = new java.util.LinkedHashMap<>();
        for (Setting setting : Setting.values()) if (setting.look()) looks.put(setting.id(), setting.era("1.7"));
        String code = io.github.term4.cuttlefish.profile.ProfileCode.encode(looks);
        assertEquals(looks, io.github.term4.cuttlefish.profile.ProfileCode.decode(code).looks());
        assertEquals(null, io.github.term4.cuttlefish.profile.ProfileCode.decode("hello"));
        assertEquals(null, io.github.term4.cuttlefish.profile.ProfileCode.decode("cf1:!!!"));
    }

    @Test
    void newLooksStartAsTheBaseEra() throws IOException {
        Setting.load(Files.writeString(dir.resolve("old"), "base=era\\:1.8\nfog=modern\n"));
        assertEquals("1.8", Setting.CRIT_PARTICLES.value());
        assertEquals("modern", Setting.FOG.value(), "what the file says stands");
    }

    @Test
    void oldDefaultsFollowTheServer() throws IOException {
        Setting.load(Files.writeString(dir.resolve("before"), "crit_particles=modern\nhide_rod_bobber=false\nimpact_particles=1.8\nhurt_tilt=modern\n"));
        assertEquals("server", Setting.CRIT_PARTICLES.value());
        assertEquals("server", Setting.HIDE_ROD_BOBBER.value());
        assertEquals("1.8", Setting.IMPACT_PARTICLES.value(), "a pick stands");
        Setting.load(Files.writeString(dir.resolve("after"), "format=2\ncrit_particles=modern\n"));
        assertEquals("modern", Setting.CRIT_PARTICLES.value(), "the player's own, once the file knows Server");
    }

    @Test
    void oneGroupEach() {
        List<Setting> grouped = Stream.of(Setting.Group.values()).flatMap(group -> group.settings().stream()).toList();
        assertEquals(Setting.values().length, grouped.size());
        assertEquals(Set.of(Setting.values()), Set.copyOf(grouped));
    }

    @Test
    void eras() {
        assertEquals("1.8", Setting.TOOLTIPS.era("1.7"), "1.7 matches 1.8");
        assertEquals("modern", Setting.HURT_TINT.era("1.8"), "1.8 matches modern");
        assertEquals("false", Setting.COOLDOWN_DIP.era("1.8"));
        assertEquals("1.7", Setting.DEBUG_SCREEN.era("1.7"));
        assertEquals(Setting.SERVER_RULES.initial(), Setting.SERVER_RULES.era("1.7"), "not a look");
    }
}
