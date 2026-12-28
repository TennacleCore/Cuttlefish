package io.github.term4.cuttlefish.screen.ui;

import io.github.term4.cuttlefish.Setting;
import io.github.term4.cuttlefish.profile.Base;
import io.github.term4.cuttlefish.profile.Profiles;
import io.github.term4.cuttlefish.screen.Texts;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** A page's looks set as one era had them. */
final class Eras {

    private Eras() {}

    static List<Setting> looks(Setting.Group group) { return group.settings().stream().filter(Setting::look).toList(); }

    /** 1.7 left out where every look on the page matches 1.8's. */
    static List<String> of(Setting.Group group) {
        List<String> eras = new ArrayList<>(Profiles.ERAS);
        if (looks(group).stream().allMatch(s -> s.era("1.7").equals(s.era("1.8")))) eras.remove("1.7");
        return eras;
    }

    static Component name(Setting.Group group, String era) {
        return era.equals("1.8") && !of(group).contains("1.7") ? Texts.eras("1.8", "1.7") : Texts.value(era);
    }

    static int apart(Setting.Group group, String era) {
        return (int) looks(group).stream().filter(s -> !s.value().equals(s.era(era))).count();
    }

    /** The era every look on the page matches, the profile's own first; null when mixed. */
    static @Nullable String current(Setting.Group group) {
        List<String> eras = of(group);
        Base base = Profiles.base();
        if (base.kind() == Base.Kind.ERA && eras.contains(base.name()) && apart(group, base.name()) == 0) return base.name();
        for (String era : eras) if (apart(group, era) == 0) return era;
        return null;
    }

    static Component state(Setting.Group group) {
        String era = current(group);
        if (era != null) return Component.translatable(Texts.key("ui.era.all"), name(group, era));
        String nearest = of(group).stream().min(Comparator.comparingInt(e -> apart(group, e))).orElse("modern");
        return Component.translatable(Texts.key("ui.era.mixed"), name(group, nearest));
    }

    static void use(Setting.Group group, String era) {
        Map<Setting, String> values = new LinkedHashMap<>();
        for (Setting setting : looks(group)) values.put(setting, setting.era(era));
        Profiles.edit(values);
    }
}
