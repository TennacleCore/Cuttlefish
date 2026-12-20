package io.github.term4.cuttlefish;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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
    void nonsenseIsTheDefault() throws IOException {
        Path file = Files.writeString(dir.resolve("bad"), "smooth_particles=maybe\nsneak_camera=1.6");
        Setting.load(file);
        assertTrue(Setting.SMOOTH_PARTICLES.on());
        assertEquals("server", Setting.SNEAK_CAMERA.value());
    }
}
