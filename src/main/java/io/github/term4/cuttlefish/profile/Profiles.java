package io.github.term4.cuttlefish.profile;

import io.github.term4.cuttlefish.Cuttlefish;
import io.github.term4.cuttlefish.Setting;
import io.github.term4.cuttlefish.protocol.ServerProfiles;
import org.jspecify.annotations.Nullable;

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
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

/**
 * Named sets of looks: the three eras built in, and the player's own in config/cuttlefish-profiles. The looks in use
 * start from a {@link Base}; a look is modified where it differs from the base's.
 */
public final class Profiles {

    public static final List<String> ERAS = List.of("modern", "1.8", "1.7");

    private static volatile String lender = "";
    private static volatile Map<String, String> lent = Map.of();
    private static volatile List<ServerProfiles.Listed> listed = List.of();
    /** The game a binding picked the looks in use for. */
    private static volatile String boundFor = "";
    private static @Nullable Base cachedBase;
    private static String cachedText = "";
    private static Map<String, String> cachedLooks = Map.of();
    /** Profiles a first edit copied from a preset this run. */
    private static final Set<String> copies = ConcurrentHashMap.newKeySet();

    private Profiles() {}

    public static Map<String, String> era(String era) {
        Map<String, String> looks = new LinkedHashMap<>();
        for (Setting setting : Setting.values()) if (setting.look()) looks.put(setting.id(), setting.era(era));
        return looks;
    }

    /** A base's looks, an id missing meaning its default. */
    public static Map<String, String> looks(Base base) {
        return switch (base.kind()) {
            case ERA -> era(base.name());
            case SAVED -> load(base.name());
            case LENT -> lent;
            case SERVER -> listedLooks(base.name());
        };
    }

    /** Whether {@code base} can be used now. */
    public static boolean exists(Base base) {
        return switch (base.kind()) {
            case ERA -> ERAS.contains(base.name());
            case SAVED -> valid(base.name()) && Files.exists(file(base.name()));
            case LENT -> false;
            case SERVER -> listed(base.name()) != null;
        };
    }

    /** The profile the looks in use started from. A file from before names none: the one that matches, else the nearest era. */
    public static synchronized Base base() {
        String text = Setting.base();
        if (cachedBase != null && text.equals(cachedText)) return cachedBase;
        Base base = Base.decode(text);
        boolean gone = base == null
                || base.kind() == Base.Kind.SAVED && !Files.exists(file(base.name()))
                || base.kind() == Base.Kind.LENT && !Setting.borrowed()
                || base.kind() == Base.Kind.SERVER && (!Setting.borrowed() || listed(base.name()) == null);
        if (gone) {
            base = nearest();
            Setting.base(base.encode());
        }
        cachedLooks = looks(base);
        cachedBase = base;
        cachedText = Setting.base();
        return base;
    }

    private static synchronized void forget() { cachedBase = null; }

    private static Base nearest() {
        for (String era : ERAS) if (inUse(era(era))) return Base.era(era);
        for (String name : saved()) if (inUse(load(name))) return Base.saved(name);
        String nearest = ERAS.getFirst();
        int fewest = Integer.MAX_VALUE;
        for (String era : ERAS) {
            int apart = apart(era(era));
            if (apart < fewest) {
                fewest = apart;
                nearest = era;
            }
        }
        return Base.era(nearest);
    }

    private static int apart(Map<String, String> looks) {
        int n = 0;
        for (Setting setting : Setting.values()) if (setting.look() && !setting.value().equals(setting.normal(looks.get(setting.id())))) n++;
        return n;
    }

    /** What the base sets {@code setting} to. */
    public static synchronized String baseValue(Setting setting) {
        base();
        return setting.normal(cachedLooks.get(setting.id()));
    }

    public static boolean modified(Setting setting) { return setting.look() && !setting.value().equals(baseValue(setting)); }

    /** How many looks differ from the base. */
    public static int changes() {
        int n = 0;
        for (Setting setting : Setting.values()) if (modified(setting)) n++;
        return n;
    }

    /** The player's own edit, saved into their profile at once. A preset is copied to a profile of theirs first; a server's lent looks change for the visit only. */
    public static void edit(Setting setting, String value) { edit(Map.of(setting, value)); }

    public static void edit(Map<Setting, String> values) {
        values.forEach(Setting::set);
        keepEdits();
    }

    /** Folds what a file from before self-saving left unsaved into its profile. */
    public static void settle() {
        if (base().kind() == Base.Kind.SAVED) keepEdits();
    }

    private static void keepEdits() {
        Base base = base();
        if (base.kind() == Base.Kind.LENT || base.kind() == Base.Kind.SERVER) return;
        if (base.kind() == Base.Kind.SAVED) {
            save(base.name(), changed());
            return;
        }
        if (changes() == 0) return;
        String name = unused("Custom " + (base.name().equals("modern") ? "Modern" : base.name()));
        if (!save(name, changed())) return;
        copies.add(name);
        Base copy = Base.saved(name);
        if (Setting.borrowed()) Bindings.replace(base, copy);
        Setting.base(copy.encode());
    }

    /** The looks and where they started at one moment: what Customize's Revert goes back to. */
    public record Mark(String base, Map<String, String> looks, List<String> saved) {

        public String value(Setting setting) { return setting.normal(looks.get(setting.id())); }

        public boolean changed(Setting setting) { return setting.look() && !setting.value().equals(value(setting)); }

        public int changes() {
            int n = 0;
            for (Setting setting : Setting.values()) if (changed(setting)) n++;
            return n;
        }

        /** False once another profile is in use; the copy a first edit made of a preset still counts as the same. */
        public boolean holds() { return Setting.base().equals(base) || madeSince(this) != null; }
    }

    public static Mark mark() { return new Mark(Setting.base(), Setting.looks(), saved()); }

    /** Back to the mark; a copy of a preset made since is deleted. */
    public static void undo(Mark mark) {
        String copy = madeSince(mark);
        if (copy != null) {
            copies.remove(copy);
            delete(copy);
            Base was = Base.decode(mark.base());
            if (was != null) Bindings.replace(Base.saved(copy), was);
        }
        Setting.base(mark.base());
        Setting.apply(mark.looks());
        keepEdits();
    }

    private static @Nullable String madeSince(Mark mark) {
        Base now = Base.decode(Setting.base());
        if (now == null || now.kind() != Base.Kind.SAVED || !copies.contains(now.name()) || mark.saved().contains(now.name())) return null;
        return now.name();
    }

    /** Every look back to its default, from modern. */
    public static void factoryReset() { use(Base.era("modern")); }

    /** Starts over from {@code base}, chosen by hand: no binding switches the looks until the player leaves. A server's profile lasts the visit. */
    public static void use(Base base) {
        if (base.kind() == Base.Kind.SERVER) {
            Bindings.pin();
            borrow(base, "");
            return;
        }
        if (Setting.borrowed()) {
            Setting.giveBack();
            Bindings.pin();
        }
        Map<String, String> looks = looks(base);
        Setting.base(base.encode());
        Setting.apply(looks);
    }

    /** The looks in use as a new profile, the base from now on. A taken name is overwritten. */
    public static boolean saveAs(String name) {
        if (!save(name, changed())) return false;
        Setting.base(Base.saved(name).encode());
        return true;
    }

    /** A new profile of the player's, a copy of {@code from}, in use from now on; false for a bad or taken name. */
    public static boolean create(String name, Base from) {
        if (!valid(name) || saved().stream().anyMatch(name::equalsIgnoreCase)) return false;
        if (!save(name, looks(from))) return false;
        use(Base.saved(name));
        return true;
    }

    /** Saves a code's looks under its name, or "Imported", made unique, and starts from them. Null when it isn't one. */
    public static @Nullable String importCode(String code) {
        ProfileCode.Shared shared = ProfileCode.decode(code);
        if (shared == null) return null;
        String name = unused(fileName(shared.name() == null ? "Imported" : shared.name()));
        if (!save(name, shared.looks())) return null;
        use(Base.saved(name));
        return name;
    }

    private static String unused(String wanted) {
        String name = wanted;
        for (int n = 2; saved().contains(name); n++) {
            String suffix = " " + n;
            name = wanted.substring(0, Math.min(wanted.length(), 32 - suffix.length())) + suffix;
        }
        return name;
    }

    /** The looks in use as a code, named for the base when it is a saved profile. */
    public static String code() {
        Base base = base();
        return ProfileCode.encode(base.kind() == Base.Kind.SAVED ? base.name() : null, changed());
    }

    /** The looks set away from their default: what a settings code carries. */
    public static Map<String, String> changed() {
        Map<String, String> looks = Setting.looks();
        for (Setting setting : Setting.values()) if (setting.look() && setting.value().equals(setting.initial())) looks.remove(setting.id());
        return looks;
    }

    /** Whether the looks in use are these, an id missing meaning its default. */
    public static boolean inUse(Map<String, String> looks) { return apart(looks) == 0; }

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
            files.map(f -> f.getFileName().toString()).filter(n -> n.endsWith(".properties") && !n.startsWith("."))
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
            forget();
            return true;
        } catch (IOException e) {
            Cuttlefish.LOGGER.warn("Could not save profile {}", name, e);
            return false;
        }
    }

    /** False when {@code to} can't be a file name or another profile has it. Bindings and the base follow. */
    public static boolean rename(String from, String to) {
        if (!valid(from) || !valid(to) || from.equals(to) || !Files.exists(file(from))) return false;
        if (!from.equalsIgnoreCase(to) && saved().stream().anyMatch(to::equalsIgnoreCase)) return false;
        try {
            // a case-only rename is the same file on Windows
            Path moving = dir().resolve(".renaming.properties");
            Files.move(file(from), moving);
            try {
                Files.move(moving, file(to));
            } catch (IOException e) {
                Files.move(moving, file(from));
                throw e;
            }
        } catch (IOException e) {
            Cuttlefish.LOGGER.warn("Could not rename profile {}", from, e);
            return false;
        }
        Bindings.replace(Base.saved(from), Base.saved(to));
        Setting.rebase(Base.saved(from).encode(), Base.saved(to).encode());
        forget();
        return true;
    }

    /** A deleted base leaves the looks as they are, from the nearest era. */
    public static void delete(String name) {
        try {
            if (valid(name)) Files.deleteIfExists(file(name));
        } catch (IOException e) {
            Cuttlefish.LOGGER.warn("Could not delete profile {}", name, e);
        }
        forget();
    }

    /** A server's looks for this visit; the player's own, and their base, come back when they leave. */
    public static void lend(String from, Map<String, String> looks) {
        lender = from;
        lent = Map.copyOf(looks);
        Bindings.pin();
        borrow(Base.lent(from), "");
    }

    /** Who lent the looks in use, or empty. */
    public static String lender() { return Setting.borrowed() && base().kind() == Base.Kind.LENT ? lender : ""; }

    /** The game a binding picked the looks in use for, or empty. */
    public static String boundFor() { return Setting.borrowed() ? boundFor : ""; }

    private static final List<java.util.function.Consumer<String>> switches = new java.util.concurrent.CopyOnWriteArrayList<>();

    /** Told when a game's binding switches the looks: the game, or empty when they switch back. Never for the player's own picks. */
    public static void onSwitch(java.util.function.Consumer<String> listener) { switches.add(listener); }

    /** Uses the profile bound to {@code game} for the visit; null brings the player's own back. Nothing changes while pinned. */
    public static void follow(@Nullable Base bound, String game) {
        if (Bindings.pinned()) return;
        if (bound == null) {
            boolean was = !boundFor().isEmpty();
            if (Setting.borrowed()) Setting.giveBack();
            boundFor = "";
            forget();
            if (was) switches.forEach(listener -> listener.accept(""));
            return;
        }
        boundFor = game;
        if (!Setting.borrowed() || !Setting.base().equals(bound.encode())) {
            borrow(bound, game);
            switches.forEach(listener -> listener.accept(game));
        }
    }

    private static void borrow(Base base, String game) {
        boundFor = game;
        Map<String, String> looks = looks(base);
        forget();
        Setting.borrow(base.encode(), looks);
    }

    /** Keeps the visit's looks, the player's edits included, as the player's own from now on; a server's are saved as a profile named for it. */
    public static void keep() {
        if (!Setting.borrowed()) return;
        Base base = base();
        Base own = base;
        if (base.kind() == Base.Kind.LENT || base.kind() == Base.Kind.SERVER) {
            String name = fileName(base.kind() == Base.Kind.LENT ? lender : base.name());
            save(name, looks(base));
            own = Base.saved(name);
        }
        Setting.keep(own.encode());
        Bindings.pin();
        keepEdits();
    }

    /** Back to the player's own looks for the rest of the visit. */
    public static void giveBack() {
        Bindings.pin();
        Setting.giveBack();
        forget();
    }

    /** What the server lists, for this connection. */
    public static void list(List<ServerProfiles.Listed> profiles) {
        listed = List.copyOf(profiles);
        forget();
    }

    public static List<ServerProfiles.Listed> listed() { return listed; }

    public static ServerProfiles.@Nullable Listed listed(String name) {
        for (ServerProfiles.Listed profile : listed) if (profile.name().equals(name)) return profile;
        return null;
    }

    private static Map<String, String> listedLooks(String name) {
        ServerProfiles.Listed profile = listed(name);
        if (profile == null) return Map.of();
        Map<String, String> looks = era(ERAS.contains(profile.era()) ? profile.era() : "modern");
        looks.putAll(profile.looks());
        return looks;
    }

    /** {@code name} with what a file name can't hold dropped. */
    public static String fileName(String name) {
        String clean = name.replaceAll("[^A-Za-z0-9 ._-]", "").strip();
        while (clean.startsWith(".")) clean = clean.substring(1);
        clean = clean.length() > 32 ? clean.substring(0, 32).strip() : clean;
        return clean.isEmpty() ? "server" : clean;
    }

    public static boolean valid(String name) { return name.matches("[A-Za-z0-9 ._-]{1,32}") && !name.isBlank() && !name.startsWith("."); }

    private static Path dir() { return Cuttlefish.config().resolve(Cuttlefish.ID + "-profiles"); }

    private static Path file(String name) { return dir().resolve(name + ".properties"); }
}
