package io.github.term4.cuttlefish;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Properties;

/** The player's own choices, on every server: looks, never anything a server could notice. */
public enum Setting {

    /** A particle's picture follows the frame, not the tick. */
    SMOOTH_PARTICLES(true);

    private final boolean initial;
    private volatile boolean on;

    Setting(boolean initial) {
        this.initial = initial;
        this.on = initial;
    }

    public String id() { return name().toLowerCase(Locale.ROOT); }

    public boolean on() { return on; }

    public void set(boolean on) {
        this.on = on;
        save(file());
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
            setting.on = switch (saved.getProperty(setting.id(), "")) {
                case "true" -> true;
                case "false" -> false;
                default -> setting.initial;
            };
        }
    }

    static void save(Path file) {
        Properties all = new Properties();
        for (Setting setting : values()) all.setProperty(setting.id(), String.valueOf(setting.on));
        try (Writer out = Files.newBufferedWriter(file)) {
            all.store(out, null);
        } catch (IOException e) {
            Cuttlefish.LOGGER.warn("Could not save {}", file, e);
        }
    }

    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve(Cuttlefish.ID + ".properties"); }
}
