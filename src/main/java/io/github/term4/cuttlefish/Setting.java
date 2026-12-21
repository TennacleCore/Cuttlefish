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
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/** The player's own choices, on every server. Looks, but for the first. */
public enum Setting {

    /** Off plays as vanilla, and a server may keep the player out of a game that needs its rules. */
    SERVER_RULES("true", "false"),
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
    /** A body walking backward turns away from the walk, as far as 75 degrees from the head. */
    BODY_TURN("modern", "1.8"),
    /** 1.7 doesn't lower a sneaking body's top half. */
    SNEAK_POSE("modern", "1.7"),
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
    CAPE("modern", "1.8"),
    DROPPED_ITEMS("modern", "1.8"),
    /** 1.7 matches 1.8 here. */
    CLOUDS("modern", "1.8"),
    GLINT("modern", "1.8", "1.7"),
    /** 1.7 matches 1.8 here. */
    SKY("modern", "1.8");

    private static final List<Consumer<Setting>> watchers = new CopyOnWriteArrayList<>();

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
        for (Consumer<Setting> watcher : watchers) watcher.accept(this);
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
