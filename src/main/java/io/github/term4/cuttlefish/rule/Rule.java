package io.github.term4.cuttlefish.rule;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/** What a server can turn on, by the id it uses. All off until asked. */
public enum Rule {
    /** 1.8 swings, then attacks; a Knockback sword slows its holder without a sprint. */
    LEGACY_ATTACK,
    LEGACY_SNEAK_HEIGHT,
    PICK_MARGIN,
    SPRINT_ITEM_USE,
    SPRINT_OFF,
    SPRINT_SNEAK,
    VELOCITY_SHORTS;

    private final String id = name().toLowerCase(java.util.Locale.ROOT);
    private volatile boolean on;

    public String id() { return id; }

    public boolean on() { return on; }

    public static List<String> ids() { return Arrays.stream(values()).map(Rule::id).toList(); }

    public static List<String> active() { return Arrays.stream(values()).filter(Rule::on).map(Rule::id).toList(); }

    /** Turns on exactly these, skipping ids this version does not know. Returns what changed. */
    public static Set<Rule> set(Set<String> ids) {
        Set<Rule> changed = EnumSet.noneOf(Rule.class);
        for (Rule rule : values()) {
            boolean want = ids.contains(rule.id);
            if (rule.on != want) changed.add(rule);
            rule.on = want;
        }
        return changed;
    }
}
