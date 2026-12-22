package io.github.term4.cuttlefish.screen;

import io.github.term4.cuttlefish.Setting;
import io.github.term4.cuttlefish.profile.Base;
import io.github.term4.cuttlefish.profile.Profiles;
import io.github.term4.cuttlefish.protocol.ProfileOffer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import java.util.List;

/** A server's looks: for this visit, saved as a profile, or not at all. Done turns it down. */
public final class OfferScreen extends OptionsSubScreen {

    private final ProfileOffer offer;

    public OfferScreen(@Nullable Screen before, ProfileOffer offer) {
        super(before, Minecraft.getInstance().options, Texts.text("offer.tab"));
        this.offer = offer;
    }

    @Override
    protected void addOptions() {
        list.addHeader(Component.translatable(Texts.key("offer.text"), offer.name()));
        list.addSmall(List.<AbstractWidget>of(
                Button.builder(Texts.text("offer.borrow"), b -> {
                    Profiles.lend(offer.name(), offer.looks());
                    onClose();
                }).width(150).build(),
                Button.builder(Texts.text("offer.save"), b -> {
                    String name = Profiles.fileName(offer.name());
                    if (Profiles.save(name, offer.looks())) Profiles.use(Base.saved(name));
                    onClose();
                }).width(150).build()));
    }
}
