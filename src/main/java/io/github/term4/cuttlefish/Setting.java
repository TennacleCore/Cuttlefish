package io.github.term4.cuttlefish;

import io.github.term4.cuttlefish.link.Link;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Properties;

/** The player's own choices, on every server. Looks, but for the first. */
public enum Setting {

    /** Off plays as vanilla, and a server may keep the player out of a game that needs its rules. */
    SERVER_RULES("true", "false"),
    /** A particle's picture follows the frame, not the tick. */
    SMOOTH_PARTICLES("true", "false"),
    /** How the camera sneaks. The aim is the server's alone. */
    SNEAK_CAMERA("server", "modern", "1.8", "1.7");

    /** The first is the default. */
    private final List<String> options;
    private volatile String value;

    Setting(String... options) {
        this.options = List.of(options);
        this.value = options[0];
    }

    public String id() { return name().toLowerCase(Locale.ROOT); }

    public List<String> options() { return options; }

    public String value() { return value; }

    public boolean on() { return value.equals("true"); }

    public void set(String value) {
        if (!options.contains(value)) throw new IllegalArgumentException(id() + " has no " + value);
        if (value.equals(this.value)) return;
        this.value = value;
        save(file());
        if (this == SERVER_RULES) Link.refusalChanged();
    }

    static void load() { load(file()); }

    static void load(Path file) {
        Properties saved = new Properties();
        if (Files.exists(file)) {
            try (Reader in = Files.newBufferedReader(file)) {
                saved.load(in);
            } catch (IOException | IllegalArgumentException e) {
                Cuttlefish.LOGGER.warn("Could not read {}", file, e);
            }
        }
        for (Setting setting : values()) {
            String was = saved.getProperty(setting.id(), "");
            setting.value = setting.options.contains(was) ? was : setting.options.getFirst();
        }
    }

    static void save(Path file) {
        Properties all = new Properties();
        for (Setting setting : values()) all.setProperty(setting.id(), setting.value);
        try (Writer out = Files.newBufferedWriter(file)) {
            all.store(out, null);
        } catch (IOException e) {
            Cuttlefish.LOGGER.warn("Could not save {}", file, e);
        }
    }

    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve(Cuttlefish.ID + ".properties"); }
}
