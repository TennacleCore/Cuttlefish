package io.github.term4.cuttlefish.profile;

import io.github.term4.cuttlefish.Cuttlefish;
import io.github.term4.cuttlefish.Setting;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.stream.Stream;

/** Named sets of looks: the three eras built in, and the player's own in config/cuttlefish-profiles. */
public final class Profiles {

    public static final List<String> ERAS = List.of("modern", "1.8", "1.7");

    private Profiles() {}

    public static Map<String, String> era(String era) {
        Map<String, String> looks = new LinkedHashMap<>();
        for (Setting setting : Setting.values()) if (setting.look()) looks.put(setting.id(), setting.era(era));
        return looks;
    }

    /** The looks set away from their default: what a settings code carries. */
    public static Map<String, String> changed() {
        Map<String, String> looks = Setting.looks();
        for (Setting setting : Setting.values()) if (setting.look() && setting.value().equals(setting.initial())) looks.remove(setting.id());
        return looks;
    }

    /** Whether the looks in use are these, an id missing meaning its default. */
    public static boolean inUse(Map<String, String> looks) {
        for (Setting setting : Setting.values())
            if (setting.look() && !setting.value().equals(setting.normal(looks.get(setting.id())))) return false;
        return true;
    }

    /** How many looks these set away from their default. */
    public static int differences(Map<String, String> looks) {
        int n = 0;
        for (Setting setting : Setting.values()) if (setting.look() && !setting.normal(looks.get(setting.id())).equals(setting.initial())) n++;
        return n;
    }

    public static List<String> saved() {
        if (!Files.isDirectory(dir())) return List.of();
        try (Stream<Path> files = Files.list(dir())) {
            List<String> names = new ArrayList<>();
            files.map(f -> f.getFileName().toString()).filter(n -> n.endsWith(".properties"))
                    .map(n -> n.substring(0, n.length() - ".properties".length())).sorted(String.CASE_INSENSITIVE_ORDER).forEach(names::add);
            return names;
        } catch (IOException e) {
            Cuttlefish.LOGGER.warn("Could not list {}", dir(), e);
            return List.of();
        }
    }

    public static Map<String, String> load(String name) {
        Properties saved = new Properties();
        try (Reader in = Files.newBufferedReader(file(name))) {
            saved.load(in);
        } catch (IOException | IllegalArgumentException e) {
            Cuttlefish.LOGGER.warn("Could not read profile {}", name, e);
        }
        Map<String, String> looks = new LinkedHashMap<>();
        saved.stringPropertyNames().forEach(id -> looks.put(id, saved.getProperty(id)));
        return looks;
    }

    /** False when the name can't be a file name. */
    public static boolean save(String name, Map<String, String> looks) {
        if (!valid(name)) return false;
        Properties out = new Properties();
        out.putAll(looks);
        try {
            Files.createDirectories(dir());
            try (Writer writer = Files.newBufferedWriter(file(name))) {
                out.store(writer, null);
            }
            return true;
        } catch (IOException e) {
            Cuttlefish.LOGGER.warn("Could not save profile {}", name, e);
            return false;
        }
    }

    public static void delete(String name) {
        try {
            if (valid(name)) Files.deleteIfExists(file(name));
        } catch (IOException e) {
            Cuttlefish.LOGGER.warn("Could not delete profile {}", name, e);
        }
    }

    private static volatile String lender = "";

    /** A server's looks for this visit; the player's own come back when they leave. */
    public static void lend(String from, Map<String, String> looks) {
        lender = from;
        Setting.borrow(looks);
    }

    /** Who lent the looks in use, or empty. */
    public static String lender() { return Setting.borrowed() ? lender : ""; }

    /** {@code name} with what a file name can't hold dropped. */
    public static String fileName(String name) {
        String clean = name.replaceAll("[^A-Za-z0-9 ._-]", "").strip();
        while (clean.startsWith(".")) clean = clean.substring(1);
        clean = clean.length() > 32 ? clean.substring(0, 32) : clean;
        return clean.isEmpty() ? "server" : clean;
    }

    public static boolean valid(String name) { return name.matches("[A-Za-z0-9 ._-]{1,32}") && !name.isBlank() && !name.startsWith("."); }

    private static Path dir() { return FabricLoader.getInstance().getConfigDir().resolve(Cuttlefish.ID + "-profiles"); }

    private static Path file(String name) { return dir().resolve(name + ".properties"); }
}
