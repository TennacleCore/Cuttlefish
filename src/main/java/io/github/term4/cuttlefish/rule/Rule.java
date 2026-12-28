package io.github.term4.cuttlefish.rule;

import io.github.term4.cuttlefish.Setting;
import org.jspecify.annotations.Nullable;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/** What a server can turn on, by the id it uses, with the numbers it may send along. All off until asked. */
public enum Rule {
    /** Armor used from the hand only fills an empty slot. */
    ARMOR_SWAP_OFF,
    /** At the crosshair and the hotbar, whatever the player's option. */
    ATTACK_INDICATOR_OFF(Setting.ATTACK_INDICATOR),
    /** No crouching on its own where standing does not fit. */
    AUTO_SNEAK_OFF,
    BED_BOUNCE_OFF,
    BUBBLE_COLUMN_OFF,
    CRAWL_POSE_OFF,
    DROP_SWING_OFF,
    ENTITY_PUSH_OFF,
    /** A right click on one; lighting a creeper still swings. */
    ENTITY_USE_SWING_OFF,
    /** The push of an explosion as 1.8's floats on our own channel. */
    EXPLOSION_PUSH,
    /** What was held through a fullscreen toggle stays held until pressed again. */
    FULLSCREEN_HOLD,
    GLIDE_OFF,
    GLIDE_POSE_OFF,
    /** A bobber hooked into you is not drawn in first person. No version does this. */
    HIDE_ROD_BOBBER(Setting.HIDE_ROD_BOBBER),
    HONEY_OFF,
    /** Health, hunger, armor, air and experience; the hotbar stays. */
    HUD_BARS_OFF,
    /** Snowballs and eggs break on a block without the server's word. */
    IMPACT_PARTICLES(Setting.IMPACT_PARTICLES),
    /** Starts an item use while mining, as 1.7 does. */
    LEFT_CLICK_ITEM_USE,
    /** 1.8 swings, then attacks; a Knockback sword slows its holder without a sprint. */
    LEGACY_ATTACK,
    /** What you collide with and aim at, block by block. */
    LEGACY_BLOCKS,
    /** Only a wall you push into lifts you, not the jump key, and a trapdoor is no ladder. */
    LEGACY_CLIMBING,
    /** X before Z, a step up in two tries, boxes that meet exactly, cobwebs, and the push out of a wall. */
    LEGACY_COLLISION,
    /** A sprint is no bar to a crit, and Sharpness sparkles on a player you hit. */
    LEGACY_CRITS(Setting.CRIT_PARTICLES),
    /** A dropped item leaves the hand when the server says so. */
    LEGACY_DROP,
    /** Places no fire of its own; the server's comes back. */
    LEGACY_FIRE_CHARGE,
    LEGACY_FLIGHT,
    /** Also ends swimming. */
    LEGACY_FLUIDS(Map.of("current", 0.014)),
    /** Grip of the block right under the feet; the speed in the air follows a sprint a tick late. */
    LEGACY_FRICTION,
    /** Moves at once, bounces along walls and bobs by how deep it sits. */
    LEGACY_HOOK_PHYSICS,
    /** Keys add up instead of meeting on a circle; sneaking slows in flight too. */
    LEGACY_INPUT(Map.of("sneak", 0.3, "item_use", 0.2)),
    /** Each packet glides another body to its place in equal steps; one without a turn stops a turn. A 1.8 wire rounds to a grid of 32, 0 is exact. */
    LEGACY_INTERPOLATION(Map.of("steps", 3.0, "grid", 0.0)),
    /** Any rewrite of the stack in use ends the use, and the server's flag about it is ignored. */
    LEGACY_ITEM_USE,
    LEGACY_JUMP,
    /** Tools and blocks by 1.8's numbers; a tool that wears on the way does not start a dig over. */
    LEGACY_MINING,
    /** Drops what is left of a motion on each axis alone. */
    LEGACY_MOMENTUM(Map.of("cutoff", 0.005)),
    /** A packet every tick, with a position only past a distance. */
    LEGACY_MOVE_PACKETS(Map.of("distance", 0.03)),
    /** Checks for anyone in the way before sending, by its own boxes. */
    LEGACY_PLACEMENT,
    LEGACY_SLIME,
    /** {@code ease}: how much of the way up is left each tick. 1.8 snaps at 0, 1.7 glides at 0.4, and the aim with it. */
    LEGACY_SNEAK_HEIGHT(Map.of("eye", 1.54, "box", 1.8, "ease", 0.0)),
    /** Slows for every block of it you touch, at once. */
    LEGACY_SOUL_SAND,
    /** Any wall ends a sprint, water does not, and one lasts 30 seconds. */
    LEGACY_SPRINT,
    /** Mines on while an item is in use, as 1.7 does. */
    MINING_ITEM_USE,
    /** No wait after a swing at nothing, as in 1.7. */
    MISS_PENALTY,
    /** Right clicks 1.8 had no use for: stripping, paths, mud, carving, emptying a pot, turning redstone. */
    MODERN_USES_OFF,
    OFFHAND_OFF,
    PICK_MARGIN(Map.of("margin", 0.1)),
    /** Every player's standing box and eye; a 1.8 sneak keeps the width. */
    PLAYER_BOX(Map.of("width", 0.6, "height", 1.8, "eye", 1.62)),
    /** The server sends the placer its place sound. Offered, never set: {@link Setting#PLACE_SOUND} alone takes it. */
    SERVER_PLACE_SOUND(Setting.PLACE_SOUND),
    SNEAK_EDGE(Map.of("drop", 1.0)),
    SPRINT_ITEM_USE,
    SPRINT_OFF,
    SPRINT_SNEAK,
    SWIM_POSE_OFF,
    /** Nothing used in the air swings the arm but a fishing rod. */
    THROW_SWING_OFF,
    VELOCITY_SHORTS,
    /** No block holds water: a bucket pours beside it, and one placed in water displaces it. */
    WATERLOGGING_OFF,
    /** A stack the server marks shows 1.8's count, a red 0 too. */
    ZERO_COUNTS;

    private final String id = name().toLowerCase(Locale.ROOT);
    private final Map<String, Double> defaults;
    private final @Nullable Setting look;
    private volatile Map<String, Double> values;
    private volatile boolean on;

    Rule() { this(Map.of()); }

    Rule(Map<String, Double> defaults) { this(defaults, null); }

    Rule(Setting look) { this(Map.of(), look); }

    Rule(Map<String, Double> defaults, @Nullable Setting look) {
        this.defaults = defaults;
        this.look = look;
        this.values = defaults;
    }

    public String id() { return id; }

    public boolean on() { return on; }

    /** A look left on "server" follows the server's word; any other is the player's, whatever the server says. */
    public boolean shown() {
        if (look == null || look.value().equals("server")) return on;
        return !look.value().equals(look.options().get(1));
    }

    public @Nullable Setting look() { return look; }

    /** The player's alone: off the rules page and out of refusals, on wherever the server offers it and the look asks. */
    public boolean own() { return this == SERVER_PLACE_SOUND; }

    boolean taken() { return look != null && look.value().equals("1.8"); }

    public static boolean lookedBy(Setting setting) {
        for (Rule rule : values()) if (rule.look == setting) return true;
        return false;
    }

    /** The Customize page that shows {@code key}, still the server's to set; null leaves it on the rules page. */
    public Setting.@Nullable Group page(String key) {
        if (this == LEGACY_SNEAK_HEIGHT && key.equals("ease")) return Setting.Group.CAMERA;
        if (this == HUD_BARS_OFF && key.equals(Picks.ON)) return Setting.Group.HUD;
        return null;
    }

    /** Shown on its page only with Advanced on. */
    public boolean advanced(String key) { return this == LEGACY_SNEAK_HEIGHT && key.equals("ease"); }

    /** Its keys that {@code page} shows. */
    public List<String> keysOn(Setting.Group page) {
        List<String> keys = new java.util.ArrayList<>();
        if (page(Picks.ON) == page) keys.add(Picks.ON);
        for (String key : defaults.keySet()) if (page(key) == page) keys.add(key);
        return keys;
    }

    public enum Topic { COMBAT, MOVEMENT, ITEMS, NETWORK, VISUAL }

    // no default: a new rule must say where it belongs
    public Topic topic() {
        return switch (this) {
            case ATTACK_INDICATOR_OFF, HUD_BARS_OFF, HIDE_ROD_BOBBER, IMPACT_PARTICLES, LEGACY_CRITS -> Topic.VISUAL;
            case LEGACY_ATTACK, MISS_PENALTY, EXPLOSION_PUSH, VELOCITY_SHORTS, PICK_MARGIN, PLAYER_BOX, LEGACY_HOOK_PHYSICS, ENTITY_PUSH_OFF -> Topic.COMBAT;
            case LEGACY_INTERPOLATION, LEGACY_MOVE_PACKETS -> Topic.NETWORK;
            case ARMOR_SWAP_OFF, DROP_SWING_OFF, ENTITY_USE_SWING_OFF, LEFT_CLICK_ITEM_USE, LEGACY_BLOCKS, LEGACY_DROP, LEGACY_FIRE_CHARGE,
                 LEGACY_ITEM_USE, LEGACY_MINING, LEGACY_PLACEMENT, MINING_ITEM_USE, MODERN_USES_OFF, OFFHAND_OFF, SERVER_PLACE_SOUND, SPRINT_ITEM_USE,
                 THROW_SWING_OFF, WATERLOGGING_OFF, ZERO_COUNTS -> Topic.ITEMS;
            case AUTO_SNEAK_OFF, BED_BOUNCE_OFF, BUBBLE_COLUMN_OFF, CRAWL_POSE_OFF, GLIDE_OFF, GLIDE_POSE_OFF, HONEY_OFF, LEGACY_CLIMBING,
                 FULLSCREEN_HOLD, LEGACY_COLLISION, LEGACY_FLIGHT, LEGACY_FLUIDS, LEGACY_FRICTION, LEGACY_INPUT, LEGACY_JUMP, LEGACY_MOMENTUM, LEGACY_SLIME,
                 LEGACY_SNEAK_HEIGHT, LEGACY_SOUL_SAND, LEGACY_SPRINT, SNEAK_EDGE, SPRINT_OFF, SPRINT_SNEAK, SWIM_POSE_OFF -> Topic.MOVEMENT;
        };
    }

    /** Changes only what the player sees, so {@link Setting#SERVER_LOOKS} decides it; the rest change how the game plays. */
    public boolean visual() { return topic() == Topic.VISUAL; }

    /** The server's number, or 1.8's. */
    public double get(String key) { return values.get(key); }

    public Map<String, Double> defaults() { return defaults; }

    public Map<String, Double> numbers() { return values; }

    public static @Nullable Rule byId(String id) {
        for (Rule rule : values()) if (rule.id.equals(id)) return rule;
        return null;
    }

    public static List<String> ids() { return Arrays.stream(values()).map(Rule::id).toList(); }

    public static List<String> active() { return Arrays.stream(values()).filter(Rule::on).map(Rule::id).toList(); }

    /** {@code rules} with each own rule kept only where offered and taken. */
    public static Map<String, Map<String, Double>> taking(Map<String, Map<String, Double>> rules, Map<String, Map<String, Double>> offered) {
        Map<String, Map<String, Double>> out = new java.util.LinkedHashMap<>(rules);
        for (Rule rule : values()) {
            if (!rule.own()) continue;
            Map<String, Double> values = offered.get(rule.id);
            if (values != null && rule.taken()) out.put(rule.id, values);
            else out.remove(rule.id);
        }
        return out;
    }

    /** Turns on exactly these, skipping ids and keys this version does not know. Returns what changed. */
    public static Set<Rule> set(Map<String, Map<String, Double>> wanted) {
        Set<Rule> changed = EnumSet.noneOf(Rule.class);
        for (Rule rule : values()) {
            Map<String, Double> sent = wanted.get(rule.id);
            Map<String, Double> values = new TreeMap<>(rule.defaults);
            if (sent != null) values.replaceAll((key, value) -> Double.isFinite(sent.getOrDefault(key, value)) ? sent.getOrDefault(key, value) : value);
            if (rule.on != (sent != null) || !rule.values.equals(values)) changed.add(rule);
            rule.values = values;
            rule.on = sent != null;
        }
        return changed;
    }
}
