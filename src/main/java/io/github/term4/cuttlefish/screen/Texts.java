package io.github.term4.cuttlefish.screen;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.github.term4.cuttlefish.Cuttlefish;
import io.github.term4.cuttlefish.Setting;
import io.github.term4.cuttlefish.rule.Rule;
import io.github.term4.cuttlefish.rule.Picks;
import io.github.term4.cuttlefish.profile.Base;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;

/** The words every settings screen shows. */
public final class Texts {

    private static JsonObject english;

    private Texts() {}

    public static Component name(Setting setting) { return text(setting.id()); }

    public static Component hint(Setting setting) { return text(setting.id() + ".hint"); }

    /** What one choice looks like: its own words, the words every setting's choice of that name shares, or the setting's hint. */
    public static Component hint(Setting setting, String option) {
        String own = key(setting.id() + "." + option), shared = key("value." + option + ".hint");
        return Language.getInstance().has(own) ? Component.translatable(own)
                : Language.getInstance().has(shared) ? Component.translatable(shared) : hint(setting);
    }

    /** A rule's name, or one of its numbers'; a rule with no name of its own is named for the look it drives. */
    public static Component rule(String id, String key) {
        if (!key.equals(Picks.ON)) return text("rule." + id + "." + key);
        Rule rule = Rule.byId(id);
        return Language.getInstance().has(key("rule." + id)) || rule == null || rule.look() == null ? text("rule." + id) : name(rule.look());
    }

    public static Component group(Setting.Group group) { return text("group." + group.name().toLowerCase(java.util.Locale.ROOT)); }

    /** "1.8 & 1.7": one choice standing for both. */
    public static Component eras(String first, String second) { return value(first).copy().append(" & ").append(value(second)); }

    public static Component value(String value) {
        return switch (value) {
            case "true" -> CommonComponents.OPTION_ON;
            case "false" -> CommonComponents.OPTION_OFF;
            default -> Language.getInstance().has(key("value." + value)) ? text("value." + value) : Component.literal(value);
        };
    }

    public static Component base(Base base) {
        return switch (base.kind()) {
            case ERA -> value(base.name());
            case SAVED, LENT -> Component.literal(base.name());
            case SERVER -> Component.translatable(key("bindings.listed"), base.name());
        };
    }

    /** Where a profile comes from, colored the same on every screen. */
    public static Component source(Base.Kind kind) {
        return switch (kind) {
            case ERA -> text("profiles.source.built_in").copy().withStyle(ChatFormatting.GRAY);
            case SAVED -> text("profiles.source.yours").copy().withStyle(ChatFormatting.AQUA);
            case SERVER, LENT -> text("profiles.source.server").copy().withStyle(ChatFormatting.GOLD);
        };
    }

    /** A rule's ON or OFF; a {@code *_off} rule is named for the feature it turns off, so its state reads flipped. */
    public static Component ruleState(String id, boolean on) {
        return on != id.endsWith("_off") ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF;
    }

    public static Component text(String key) { return Component.translatable(key(key)); }

    public static String key(String key) { return Cuttlefish.ID + "." + key; }

    /** For OneConfig, which wants strings before the game's languages load. */
    public static synchronized String english(String key) {
        if (english == null) {
            try (Reader in = new InputStreamReader(Texts.class.getResourceAsStream("/assets/cuttlefish/lang/en_us.json"), StandardCharsets.UTF_8)) {
                english = JsonParser.parseReader(in).getAsJsonObject();
            } catch (Exception e) {
                Cuttlefish.LOGGER.warn("Could not read the English names", e);
                english = new JsonObject();
            }
        }
        String full = Cuttlefish.ID + "." + key;
        return english.has(full) ? english.get(full).getAsString() : key;
    }

    public static String englishValue(String value) {
        return switch (value) {
            case "true" -> "On";
            case "false" -> "Off";
            default -> english("value." + value).equals("value." + value) ? value : english("value." + value);
        };
    }
}
