package io.github.term4.cuttlefish;

import io.github.term4.cuttlefish.link.Link;
import io.github.term4.cuttlefish.rule.Rule;

import org.jspecify.annotations.Nullable;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Properties;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/** The player's own choices, on every server. Looks, but for the first. */
public enum Setting {

    /** Off plays as vanilla, and a server may keep the player out of a game that needs its rules. */
    SERVER_RULES("true", "false"),
    /** Whether a server sets the looks left on "server": the answer for the server joined, asked on screen, off until then. */
    SERVER_LOOKS("false", "true"),
    /** A toast when a game switches the profile, and when it switches back. */
    SWITCH_TOASTS("true", "false"),
    /** Cuttlefish's own menus, or vanilla's buttons and lists. */
    MENU_STYLE("cuttlefish", "vanilla"),
    /** Presets, or any "#rrggbb". */
    ACCENT("teal", "blue", "purple", "pink", "orange", "green"),
    BACKGROUND("slate", "black", "navy", "plum", "forest"),
    /** A version's tags and tabs. Other: a custom game's, when its server sets none. */
    ERA_MODERN(Palette.ALL, "blue"),
    ERA_1_8(Palette.ALL, "orange"),
    ERA_1_7(Palette.ALL, "green"),
    ERA_OTHER(Palette.ALL, "purple"),
    SERVER_COLOR(Palette.ALL, "purple"),
    CORNERS(0, 10, 1, 5),
    /** Of the new style's panels; text stays solid. */
    OPACITY(0.3, 1, 0.05, 1),
    /** The world blurred behind Cuttlefish's menus. */
    GLASS("false", "true"),
    /** Off: Cuttlefish's menus slide, fade and glide when scrolled. */
    REDUCE_MOTION("false", "true"),
    FONT("smooth", "minecraft"),
    /** A particle's picture follows the frame, not the tick. */
    SMOOTH_PARTICLES("true", "false"),
    /** How the camera sneaks. The aim is the server's alone. */
    SNEAK_CAMERA("server", "modern", "1.8", "1.7"),
    /** Other bodies' heads, set at once instead of turned over 3 ticks. */
    HEAD_TURN("modern", "1.8"),
    /** The camera always tilts the same way when hurt. */
    HURT_TILT("modern", "1.8"),
    /** 1.7 tints a hurt body stronger, armor too. */
    HURT_TINT("modern", "1.7"),
    /** When the held item dips: 1.8 on any change to the stack, 1.7 on another item or slot. */
    ITEM_DIP("modern", "1.8", "1.7"),
    /** Off holds the item up while the attack recharges. 1.7 and 1.8 have no recharge to show. */
    COOLDOWN_DIP("true", "false"),
    /** No version did this: a look of its own, off in every era. */
    ALWAYS_SHARP("false", "true"),
    /** A body walking backward turns away from the walk, as far as 75 degrees from the head. */
    BODY_TURN("modern", "1.8"),
    /** 1.7 doesn't lower a sneaking body's top half. */
    SNEAK_POSE("modern", "1.7"),
    /** Modern lowers every sneaking body 2 pixels; 1.7 and 1.8 lowered everyone's but the player's own. */
    OWN_SNEAK("modern", "1.8"),
    /** 1.8 lets a sprinting hit crit and sparkles Sharpness on players. Only the particles: damage is the server's. */
    CRIT_PARTICLES("server", "modern", "1.8"),
    /** 1.8 breaks a snowball or egg on a block itself, without waiting for the server. */
    IMPACT_PARTICLES("server", "modern", "1.8"),
    /** 1.8 has none, whatever the video setting, so it can't flash at an item switch. */
    ATTACK_INDICATOR("server", "modern", "1.8"),
    /** A bobber hooked into you is not drawn in first person. No version did this. */
    HIDE_ROD_BOBBER("server", "false", "true"),
    /** 1.7 flashes the hearts while the player can't be hurt again. */
    HEARTS("modern", "1.7"),
    /** Where held items sit, in first and third person. */
    HELD_ITEM("modern", "1.8", "1.7"),
    /** 1.7 keeps a swing going on an item in use. */
    USE_SWING("modern", "1.7"),
    /** Holding use while digging shows the item in use, as 1.7 did. Only the look: nothing is used. */
    DIG_USE("modern", "1.7"),
    /** Where the fishing line starts, and how thick it is. */
    ROD_LINE("modern", "1.8", "1.7"),
    /** One pixel, whatever the look above. */
    THIN_ROD_LINE("false", "true"),
    /** 1.7 shows a cast rod as a stick in third person. */
    CAST_ROD("modern", "1.7"),
    /** Where it starts, how light and void darken it. */
    FOG("modern", "1.8", "1.7"),
    /** The fog and the overlay under water. */
    WATER("modern", "1.8", "1.7"),
    /** 1.7 matches 1.8 here. */
    SHADING("modern", "1.8"),
    /** How light levels turn into brightness. 1.7 matches 1.8 here. */
    LIGHTMAP("modern", "1.8"),
    OUTLINE("modern", "1.8", "1.7"),
    ROTATIONS("modern", "1.8", "1.7"),
    /** Mining cracks. 1.7 matches 1.8 here. */
    CRACKS("modern", "1.8"),
    /** 1.7 matches 1.8 here. */
    FLAMES("modern", "1.8"),
    FAST_GRASS("false", "true"),
    /** Modern blends each block pixel's edge, so it glides as the view turns. 1.7 matches 1.8 here. */
    BLOCK_TEXTURES("modern", "1.8"),
    /** 1.8 hears its own placing from the server; one that doesn't send it keeps the modern sound. 1.7 matches 1.8 here. */
    PLACE_SOUND("modern", "1.8"),
    /** 1.8 builds every block changed near the camera within the frame; modern follows the Chunk Builder option. */
    BLOCK_UPDATES("modern", "1.8"),
    /** Item name colors. 1.7 matches 1.8 here. */
    RARITY("modern", "1.8"),
    /** 1.7 matches 1.8 here. */
    DURABILITY("modern", "1.8"),
    /** A drawn bow or cast rod in the inventory. 1.7 matches 1.8 here. */
    USE_ICONS("modern", "1.8"),
    /** 1.7 matches 1.8 here. */
    DEATH_LIMBS("modern", "1.8"),
    DEATH_TOPPLE("true", "false"),
    /** 1.7 matches 1.8 here. */
    BOW_ARM("modern", "1.8"),
    ARM_ANGLE("modern", "1.8"),
    /** 1.7 matches 1.8 here. */
    HAND_BOB("modern", "1.8"),
    MINIMAL_BOB("false", "true"),
    /** 1.7 matches 1.8 here. */
    CAMERA("modern", "1.8"),
    /** 1.7 matches 1.8 here. */
    CROSSHAIR("modern", "1.8"),
    /** 1.7 matches 1.8 here. */
    NAME_TAGS("modern", "1.8"),
    /** 1.7 matches 1.8 here. */
    LOADING("modern", "1.8"),
    /** 1.7 matches 1.8 here. */
    TOASTS("modern", "1.8"),
    /** 1.7 matches 1.8 here. */
    TITLE("modern", "1.8"),
    /** 1.7 matches 1.8 here. */
    PANORAMA("modern", "1.8"),
    /** The title and pause screens without modern's icon buttons. 1.7 matches 1.8 here. */
    MENU_BUTTONS("modern", "1.8"),
    /** 1.8 leaves every menu at once; modern goes back a page. 1.7 matches 1.8 here. */
    ESCAPE("false", "true"),
    /** 1.7 matches 1.8 here. */
    CHAT("modern", "1.8"),
    /** 1.7 and 1.8 typed commands bare: no list, gray preview, usage line or colors; Tab completes in place. */
    COMMAND_HINTS("modern", "1.8"),
    /** 1.7 matches 1.8 here. */
    INVENTORY("modern", "1.8"),
    DEBUG_SCREEN("modern", "1.8", "1.7"),
    HITBOXES("modern", "1.8", "1.7"),
    /** 1.7 matches 1.8 here. */
    TOOLTIPS("modern", "1.8"),
    /** 1.7 matches 1.8 here. */
    SLOT_HOVER("modern", "1.8"),
    /** Buttons and lists. 1.7 also centers a short list. */
    WIDGETS("modern", "1.8", "1.7"),
    /** Strikethrough and obfuscated text. 1.7 matches 1.8 here. */
    TEXT("modern", "1.8"),
    /** 1.7 matches 1.8 here. */
    CAPE("modern", "1.8"),
    DROPPED_ITEMS("modern", "1.8"),
    /** 1.7 matches 1.8 here. */
    CLOUDS("modern", "1.8"),
    POTION_COLORS("modern", "1.8"),
    GLINT("modern", "1.8", "1.7"),
    /** 1.7 matches 1.8 here. */
    SKY("modern", "1.8"),
    /** The player's own swings, as a multiple of their usual speed. */
    SWING_SPEED(0.5, 3, 0.1, 1),
    /** The item in the first-person hand. */
    ITEM_SCALE(0.5, 2, 0.05, 1),
    /** Blocks the first-person item moves right, up and back. */
    ITEM_X(-1, 1, 0.05, 0),
    ITEM_Y(-1, 1, 0.05, 0),
    ITEM_Z(-1, 1, 0.05, 0);

    /** A number setting's bounds. */
    public record Range(double min, double max, double step) {

        boolean holds(double value) { return value >= min && value <= max; }

        String snap(double value) {
            double snapped = min + Math.round((value - min) / step) * step;
            return BigDecimal.valueOf(Math.clamp(snapped, min, max)).setScale(4, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();
        }
    }

    private static final String FORMAT = "2";
    private static final List<Consumer<Setting>> watchers = new CopyOnWriteArrayList<>();
    /** The player's own values while a server's profile is borrowed; what the file keeps. */
    private static volatile @Nullable Map<Setting, String> kept;
    /** The profile the looks started from, as {@code Profiles.Base} writes it; empty in a file from before. */
    private static volatile String base = "";
    private static volatile String keptBase = "";
    // render thread only, for the length of one draw
    private static volatile @Nullable Map<Setting, String> preview;

    /** The first is the default. Empty for a number. */
    private final List<String> options;
    private final @Nullable Range range;
    private final String initial;
    private volatile String value;

    Setting(String... options) {
        this.options = List.of(options);
        this.range = null;
        this.initial = options[0];
        this.value = initial;
    }

    Setting(List<String> options, String initial) {
        this.options = options;
        this.range = null;
        this.initial = initial;
        this.value = initial;
    }

    // a constant's arguments can't read the enum's own statics
    private static final class Palette {
        static final List<String> ALL = List.of("teal", "blue", "purple", "pink", "orange", "green");
    }

    Setting(double min, double max, double step, double initial) {
        this.options = List.of();
        this.range = new Range(min, max, step);
        this.initial = range.snap(initial);
        this.value = this.initial;
    }

    public String id() { return name().toLowerCase(Locale.ROOT); }

    /** The screen's category, in its rail's order. MECHANICS and INTERFACE hold the switches that aren't looks. */
    public enum Group {
        HANDS(HELD_ITEM, ITEM_DIP, COOLDOWN_DIP, USE_SWING, DIG_USE, ARM_ANGLE, HAND_BOB, GLINT, ROD_LINE, THIN_ROD_LINE, CAST_ROD,
                HIDE_ROD_BOBBER, ALWAYS_SHARP, SWING_SPEED, ITEM_SCALE, ITEM_X, ITEM_Y, ITEM_Z),
        CAMERA(SNEAK_CAMERA, HURT_TILT, Setting.CAMERA, CROSSHAIR, MINIMAL_BOB),
        PLAYERS(HEAD_TURN, BODY_TURN, SNEAK_POSE, OWN_SNEAK, HURT_TINT, BOW_ARM, DEATH_LIMBS, DEATH_TOPPLE, CRIT_PARTICLES, CAPE,
                NAME_TAGS, HITBOXES),
        WORLD(FOG, WATER, SKY, CLOUDS, LIGHTMAP, SHADING, BLOCK_TEXTURES, BLOCK_UPDATES, PLACE_SOUND, OUTLINE, CRACKS, FLAMES, DROPPED_ITEMS, POTION_COLORS, IMPACT_PARTICLES,
                ROTATIONS, FAST_GRASS, SMOOTH_PARTICLES),
        HUD(HEARTS, ATTACK_INDICATOR, INVENTORY, TOOLTIPS, SLOT_HOVER, RARITY, DURABILITY, USE_ICONS, CHAT, COMMAND_HINTS, TEXT, DEBUG_SCREEN, TOASTS),
        MENUS(TITLE, PANORAMA, MENU_BUTTONS, ESCAPE, LOADING, WIDGETS),
        MECHANICS(SERVER_RULES, SERVER_LOOKS),
        INTERFACE(MENU_STYLE, ACCENT, BACKGROUND, CORNERS, OPACITY, FONT, GLASS, REDUCE_MOTION, SWITCH_TOASTS, ERA_MODERN, ERA_1_8, ERA_1_7, ERA_OTHER, SERVER_COLOR);

        private static final Map<Setting, Group> OF = new EnumMap<>(Setting.class);

        static {
            for (Group group : values()) for (Setting setting : group.settings) OF.put(setting, group);
        }

        private final List<Setting> settings;

        Group(Setting... settings) { this.settings = List.of(settings); }

        public List<Setting> settings() { return settings; }

        public String id() { return name().toLowerCase(Locale.ROOT); }
    }

    public Group group() { return Group.OF.get(this); }

    /** Shown once the page's Advanced fold is open, or once changed. */
    public boolean advanced() {
        return switch (this) {
            case SWING_SPEED, ITEM_SCALE, ITEM_X, ITEM_Y, ITEM_Z, FAST_GRASS, ERA_MODERN, ERA_1_8, ERA_1_7, ERA_OTHER, SERVER_COLOR -> true;
            default -> false;
        };
    }

    /** The setting this one refines, drawn above it. */
    public @Nullable Setting parent() { return this == THIN_ROD_LINE ? ROD_LINE : null; }

    public List<String> options() { return options; }

    /** Null for a choice. */
    public @Nullable Range range() { return range; }

    public String initial() { return initial; }

    public double number() { return Double.parseDouble(value()); }

    public String value() {
        if (this == SERVER_LOOKS) return String.valueOf(Link.looksAllowed());
        Map<Setting, String> shown = preview;
        if (shown != null) {
            String v = shown.get(this);
            if (v != null) return v;
        }
        return value;
    }

    public boolean on() { return value().equals("true"); }

    public void set(String value) {
        if (!accepts(value)) throw new IllegalArgumentException(id() + " has no " + value);
        if (change(value)) save(file());
    }

    private boolean change(String value) {
        if (this == SERVER_LOOKS) {
            Link.allowLooks(value.equals("true"));
            return false;
        }
        if (range != null) value = range.snap(Double.parseDouble(value));
        if (value.equals(this.value)) return false;
        this.value = value;
        if (this == SERVER_RULES || Rule.lookedBy(this)) Link.refusalChanged();
        for (Consumer<Setting> watcher : watchers) watcher.accept(this);
        return true;
    }

    /** What {@code value} would be set as: the default when this version has no such value. */
    public String normal(@Nullable String value) {
        if (value == null || !accepts(value)) return initial;
        return range == null ? value : range.snap(Double.parseDouble(value));
    }

    /** Whether profiles carry it: every look, not the switches about the server. */
    public boolean look() {
        return switch (this) {
            case SERVER_RULES, SERVER_LOOKS, SWITCH_TOASTS, MENU_STYLE, ACCENT, BACKGROUND, CORNERS, OPACITY, GLASS, REDUCE_MOTION, FONT,
                 ERA_MODERN, ERA_1_8, ERA_1_7, ERA_OTHER, SERVER_COLOR -> false;
            // the title screen and the rest stay the player's own, whatever profile a game switches to
            default -> group() != Group.MENUS;
        };
    }

    /** This look as {@code era} had it: the era's own option, 1.8's for 1.7 where they match, else the default. */
    public String era(String era) {
        if (!look() || era.equals("modern")) return initial;
        if (options.contains(era)) return era;
        if (era.equals("1.7") && options.contains("1.8")) return "1.8";
        if (this == COOLDOWN_DIP) return "false";
        if (this == ESCAPE) return "true";
        return initial;
    }

    /** Every look by id. */
    public static Map<String, String> looks() {
        Map<String, String> out = new LinkedHashMap<>();
        for (Setting setting : values()) if (setting.look()) out.put(setting.id(), setting.value);
        return out;
    }

    /** Sets every look given, the rest back to default; ids and values this version lacks are skipped. */
    public static void apply(Map<String, String> looks) {
        boolean any = false;
        for (Setting setting : values()) {
            if (!setting.look()) continue;
            String value = looks.getOrDefault(setting.id(), setting.initial);
            any |= setting.change(setting.accepts(value) ? value : setting.initial);
        }
        if (any) save(file());
    }

    /** A server's looks for this visit: the file keeps the player's own, and their base. */
    public static synchronized void borrow(String lentBase, Map<String, String> looks) {
        if (kept == null) {
            Map<Setting, String> own = new EnumMap<>(Setting.class);
            for (Setting setting : values()) own.put(setting, setting.value);
            kept = own;
            keptBase = base;
        }
        base = lentBase;
        apply(looks);
    }

    public static String base() { return base; }

    public static void base(String base) {
        if (base.equals(Setting.base)) return;
        Setting.base = base;
        if (kept == null) save(file());
    }

    /** A renamed profile stays the base, borrowed or not. */
    public static synchronized void rebase(String from, String to) {
        boolean own = kept == null ? base.equals(from) : keptBase.equals(from);
        if (base.equals(from)) base = to;
        if (keptBase.equals(from)) keptBase = to;
        if (own) save(file());
    }

    /** Draws with these looks in place of the player's; nothing is set, saved or told. A missing id is its default. */
    public static void preview(Map<String, String> looks, Runnable draw) {
        Map<Setting, String> shown = new EnumMap<>(Setting.class);
        for (Setting setting : values()) if (setting.look()) shown.put(setting, setting.normal(looks.get(setting.id())));
        Map<Setting, String> was = preview;
        preview = shown;
        try {
            draw.run();
        } finally {
            preview = was;
        }
    }

    public static boolean borrowed() { return kept != null; }

    /** Back to the player's own looks. */
    public static synchronized void giveBack() {
        Map<Setting, String> own = kept;
        if (own == null) return;
        kept = null;
        base = keptBase;
        own.forEach((setting, value) -> {
            if (setting.look()) setting.change(value);
        });
    }

    /** Keeps the borrowed looks as the player's own, now from {@code base}. */
    public static synchronized void keep(String base) {
        if (kept == null) return;
        kept = null;
        keptBase = "";
        Setting.base = base;
        save(file());
    }

    /** Takes any color as well as its presets. */
    public boolean colors() { return this == ACCENT || this == BACKGROUND || this == ERA_MODERN || this == ERA_1_8 || this == ERA_1_7 || this == ERA_OTHER || this == SERVER_COLOR; }

    private boolean accepts(String value) {
        if (range == null) return options.contains(value) || colors() && value.matches("#[0-9a-f]{6}");
        try {
            return range.holds(Double.parseDouble(value));
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /** Told of every change, from any screen or command. */
    public static void watch(Consumer<Setting> watcher) { watchers.add(watcher); }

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
        base = saved.getProperty("base", "");
        // before format 2 a visual rule's look had no "server": its default then followed the server
        boolean beforeServerChoice = !FORMAT.equals(saved.getProperty("format"));
        // a look the file predates starts as its base era had it
        String era = base.startsWith("era:") ? base.substring("era:".length()) : null;
        for (Setting setting : values()) {
            if (era != null && setting.look() && saved.getProperty(setting.id()) == null) {
                setting.value = setting.era(era);
                continue;
            }
            String was = saved.getProperty(setting.id(), "");
            setting.value = !setting.accepts(was) ? setting.initial : setting.range == null ? was : setting.range.snap(Double.parseDouble(was));
            if (beforeServerChoice && Rule.lookedBy(setting) && was.equals(setting.options.get(1))) setting.value = setting.initial;
        }
    }

    static void save(Path file) {
        Properties all = new Properties();
        Map<Setting, String> own = kept;
        for (Setting setting : values()) all.setProperty(setting.id(), own != null && setting.look() ? own.get(setting) : setting.value);
        String from = own != null ? keptBase : base;
        if (!from.isEmpty()) all.setProperty("base", from);
        all.setProperty("format", FORMAT);
        try (Writer out = Files.newBufferedWriter(file)) {
            all.store(out, null);
        } catch (IOException e) {
            Cuttlefish.LOGGER.warn("Could not save {}", file, e);
        }
    }

    private static Path file() { return Cuttlefish.config().resolve(Cuttlefish.ID + ".properties"); }
}
