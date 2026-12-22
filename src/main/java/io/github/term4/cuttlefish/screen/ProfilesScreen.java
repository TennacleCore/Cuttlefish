package io.github.term4.cuttlefish.screen;

import io.github.term4.cuttlefish.Setting;
import io.github.term4.cuttlefish.profile.ProfileCode;
import io.github.term4.cuttlefish.profile.Profiles;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** The eras, the player's saved profiles, a code to share, and a server's borrowed looks. */
public final class ProfilesScreen extends OptionsSubScreen {

    public ProfilesScreen(@Nullable Screen before) {
        super(before, Minecraft.getInstance().options, Texts.text("profiles.tab"));
    }

    @Override
    protected void addOptions() {
        String lender = Profiles.lender();
        if (!lender.isEmpty()) {
            list.addHeader(Component.translatable(Texts.key("profiles.borrowed"), lender));
            list.addSmall(List.of(
                    button(Texts.text("profiles.keep"), Setting::keep),
                    button(Texts.text("profiles.give_back"), Setting::giveBack)));
        }

        list.addHeader(Texts.text("profiles.eras"));
        List<AbstractWidget> eras = new ArrayList<>();
        for (String era : Profiles.ERAS) eras.add(button(Texts.text("profiles.era." + era), () -> Setting.apply(Profiles.era(era))));
        list.addSmall(eras);

        list.addHeader(Texts.text("profiles.saved"));
        List<AbstractWidget> saved = new ArrayList<>();
        for (String name : Profiles.saved()) {
            saved.add(button(Component.literal(name), () -> Setting.apply(Profiles.load(name))));
            saved.add(button(Component.translatable(Texts.key("profiles.delete"), name), () -> Profiles.delete(name)));
        }
        EditBox name = new EditBox(font, 150, 20, Texts.text("profiles.name"));
        name.setMaxLength(32);
        name.setHint(Texts.text("profiles.name"));
        saved.add(name);
        saved.add(button(Texts.text("profiles.save"), () -> {
            if (Profiles.valid(name.getValue().strip())) Profiles.save(name.getValue().strip(), Setting.looks());
        }));
        list.addSmall(saved);

        list.addHeader(Texts.text("profiles.share"));
        Button copy = Button.builder(Texts.text("profiles.copy"), b -> {
            Minecraft.getInstance().keyboardHandler.setClipboard(ProfileCode.encode(changed()));
            b.setMessage(Texts.text("profiles.copied"));
        }).width(150).build();
        Button paste = Button.builder(Texts.text("profiles.paste"), b -> {
            Map<String, String> looks = ProfileCode.decode(Minecraft.getInstance().keyboardHandler.getClipboard());
            if (looks == null) {
                b.setMessage(Texts.text("profiles.bad"));
                return;
            }
            Setting.apply(looks);
            b.setMessage(Texts.text("profiles.pasted"));
        }).width(150).build();
        list.addSmall(List.of(copy, paste));
    }

    // a code carries only what differs from the default
    private static Map<String, String> changed() {
        Map<String, String> looks = Setting.looks();
        for (Setting setting : Setting.values()) if (setting.look() && setting.value().equals(setting.initial())) looks.remove(setting.id());
        return looks;
    }

    private AbstractWidget button(Component label, Runnable action) {
        return Button.builder(label, b -> {
            action.run();
            SettingsScreen.open(new ProfilesScreen(lastScreen));
        }).width(150).build();
    }
}
